package com.hoshino.cti.Blocks.BlockEntity.tinker.caster;

import com.hoshino.cti.Screen.menu.BatchedCasterMenu;
import com.hoshino.cti.netwrok.packet.PBatchedCasterSyncS2C;
import com.hoshino.cti.recipe.ctiRecipes;
import com.hoshino.cti.register.CtiBlock;
import com.hoshino.cti.register.CtiBlockEntityType;
import com.hoshino.cti.util.MultiblockServantRepair;
import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.recipe.FluidValues;
import slimeknights.tconstruct.library.recipe.TinkerRecipeTypes;
import slimeknights.tconstruct.library.recipe.casting.ICastingContainer;
import slimeknights.tconstruct.library.recipe.casting.ICastingRecipe;
import slimeknights.tconstruct.smeltery.block.controller.ControllerBlock;
import slimeknights.tconstruct.smeltery.block.entity.controller.HeatingStructureBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.module.MeltingModuleInventory;
import slimeknights.tconstruct.smeltery.block.entity.multiblock.HeatingStructureMultiblock;
import slimeknights.tconstruct.smeltery.block.entity.multiblock.HeatingStructureMultiblock.StructureData;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 铸造炉控制器
 * 既不执行熔炼配方也不执行合金配方,而是批量处理匠魂的浇筑配方,4tick为一个工作周期:
 * <ol start="0">
 *     <li>遍历炉内流体,为存有物品的槽位查找浇筑配方,流体量足够时设定配方并向槽内转移配方所需的流体</li>
 *     <li>若有槽位在执行配方,尝试消耗冷却剂进入冷却状态</li>
 *     <li>冷却状态下增加配方进度,进度已满时把产物输出到硅碳物品端口,成功后消耗流体与(可能的)槽内物品</li>
 *     <li>消耗冷却持续时间并更新控制器的工作状态</li>
 * </ol>
 */
public class BatchedCasterControllerBlockEntity extends HeatingStructureBlockEntity {
    private static final Component NAME = Component.translatable("gui.cti.batched_caster");
    /** 每格的流体容量(与精炼炉一致) */
    private static final int CAPACITY_PER_BLOCK = FluidValues.INGOT * 64;
    /** 冷却剂消耗速率按炉壁方块数缩放,与冶炼炉的燃料一致:每15个炉壁方块消耗速率+1 */
    private static final int BLOCKS_PER_COOLANT = 15;
    /** 冷却速度倍率的初始值 */
    private static final float BASE_COOLING_MULTIPLIER = 1.0f;
    /** 每个黑色科林斯青铜冷却单元提供的倍率(除以内部空间体积) */
    private static final float HEPATIZON_UNIT_BONUS = 3.0f;
    /** 每个锆合金冷却单元提供的倍率(除以内部空间体积) */
    private static final float ZIRCONIUM_UNIT_BONUS = 16.0f;
    /** 速度倍率1.0时每个工作周期(4tick)增加的进度,进度单位为tick*10 */
    private static final int PROGRESS_PER_CYCLE = 4 * 10;
    private static final String TAG_COOLING_MULTIPLIER = "cooling_multiplier";

    /** 冷却剂模块 */
    @Getter
    private final BatchedCasterCoolantModule coolantModule = new BatchedCasterCoolantModule(this);
    /** 冷却速度倍率,在结构成型时决定 */
    @Getter
    private float coolingMultiplier = BASE_COOLING_MULTIPLIER;
    /** 冷却剂消耗速率,在结构成型时决定 */
    private int coolantRate = 1;

    /** 浇筑配方匹配用的容器 */
    private final CasterCastingContainer castingContainer = new CasterCastingContainer();
    /** 无NBT的(物品,流体)组合 -> 匹配到的浇筑配方 */
    private final Map<RecipeKey, ICastingRecipe> recipeCache = new HashMap<>();
    /** 无NBT的(物品,流体)组合中确定没有浇筑配方的组合 */
    private final Set<RecipeKey> noRecipeCache = new HashSet<>();
    private long lastRecipeReloadVersion = -1L;

    /** 结构内硅碳物品端口的坐标缓存 */
    private List<BlockPos> cachedOutputPorts = List.of();
    private boolean outputPortsDirty = true;

    /** 需要同步到客户端的槽位 */
    private final Set<Integer> dirtySlots = new TreeSet<>();

    public BatchedCasterControllerBlockEntity(BlockPos pos, BlockState state) {
        this(CtiBlockEntityType.BATCHED_CASTER.get(), pos, state);
    }

    protected BatchedCasterControllerBlockEntity(BlockEntityType<? extends HeatingStructureBlockEntity> type, BlockPos pos, BlockState state) {
        super(type, pos, state, NAME);
    }

    @Override
    protected HeatingStructureMultiblock<?> createMultiblock() {
        return new BatchedCasterMultiblock(this);
    }

    @Override
    protected MeltingModuleInventory createMeltingInventory() {
        return new BatchedCasterMeltingModuleInventory(this, tank);
    }

    /** 铸造炉的槽位库存 */
    public BatchedCasterMeltingModuleInventory getCasterInventory() {
        return (BatchedCasterMeltingModuleInventory) getMeltingInventory();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new BatchedCasterMenu(id, inv, this);
    }

    @Override
    protected boolean isDebugItem(ItemStack stack) {
        return false;
    }

    /* 工作流程 */

    @Override
    protected void heat() {
        if (structure == null || level == null || level.isClientSide) {
            return;
        }
        // 每5秒一次结构维护:修复与控制器解绑的从属方块。成型后的控制器不会轮询结构,
        // 而原位替换方块(如把砖换成端口)不会触发结构重检,解绑只能由控制器主动补偿
        if (level.getGameTime() % MultiblockServantRepair.MAINTENANCE_INTERVAL == 0) {
            maintainStructure();
        }
        switch (tick % 4) {
            // tick0: 为存有物品的槽位设定配方并转移流体
            case 0 -> assignRecipes();
            // tick1: 有槽位在执行配方时尝试消耗冷却剂进入冷却状态;顺带检查内部新放置的冷却单元
            case 1 -> {
                if (!coolantModule.isCooling() && structure.hasTanks() && getCasterInventory().hasCoolingRecipe()) {
                    coolantModule.tryConsume(structure.getTanks());
                }
                checkInnerCoolingUnit();
            }
            // tick2: 冷却状态下增加配方进度,进度已满时输出产物
            case 2 -> progressRecipes();
            // tick3: 消耗冷却持续时间并更新工作状态
            case 3 -> {
                boolean cooling = coolantModule.isCooling();
                BlockState state = getBlockState();
                if (state.hasProperty(ControllerBlock.ACTIVE) && state.getValue(ControllerBlock.ACTIVE) != cooling) {
                    level.setBlockAndUpdate(worldPosition, state.setValue(ControllerBlock.ACTIVE, cooling));
                }
                coolantModule.decrease(coolantRate);
            }
        }
        flushSlotSync();
    }

    /**
     * tick0:遍历储罐内的流体,对每种流体遍历所有槽位查找匹配的浇筑配方,
     * 流体量足够时设定该槽位的配方并转移流体;流体耗尽则处理下一种流体,
     * 所有存有物品的槽位都设定了配方时停止遍历
     */
    private void assignRecipes() {
        assert level != null;
        BatchedCasterMeltingModuleInventory inventory = getCasterInventory();
        List<BatchedCasterMeltingModule> pending = new ArrayList<>();
        for (int i = 0; i < inventory.getSlots(); i++) {
            BatchedCasterMeltingModule module = inventory.getModuleIfPresent(i);
            if (module != null && !module.getStack().isEmpty() && !module.isWorking()) {
                pending.add(module);
            }
        }
        if (pending.isEmpty() || tank.getContained() <= 0) {
            return;
        }
        checkRecipeCache();
        // 复制一份流体列表,抽取流体时会修改原列表
        for (FluidStack tankFluid : List.copyOf(tank.getFluids())) {
            if (pending.isEmpty()) {
                break;
            }
            FluidStack fluid = tankFluid.copy();
            for (Iterator<BatchedCasterMeltingModule> it = pending.iterator(); it.hasNext() && !fluid.isEmpty(); ) {
                BatchedCasterMeltingModule module = it.next();
                ItemStack stack = module.getStack();
                ICastingRecipe recipe = findCastingRecipe(stack, fluid);
                if (recipe == null) {
                    continue;
                }
                int amount = recipe.getFluidAmount(castingContainer);
                if (amount <= 0 || amount > fluid.getAmount()) {
                    continue;
                }
                // 结果在转移流体之前计算,此时容器仍对应本槽位与本流体
                ItemStack output = recipe.assemble(castingContainer);
                if (output.isEmpty()) {
                    continue;
                }
                int coolingTime = recipe.getCoolingTime(castingContainer);
                boolean consumed = recipe.isConsumed() && !castingContainer.getStack().isEmpty();
                FluidStack drained = tank.drain(new FluidStack(fluid, amount), FluidAction.EXECUTE);
                if (drained.getAmount() != amount) {
                    // 理论上不会发生,安全起见把抽出的流体还回去
                    if (!drained.isEmpty()) {
                        tank.fill(drained, FluidAction.EXECUTE);
                    }
                    break;
                }
                module.startRecipe(recipe, drained, coolingTime, output, consumed);
                fluid.shrink(amount);
                it.remove();
            }
        }
    }

    /**
     * tick2:冷却状态下增加所有执行中槽位的进度;进度已满且结构内有硅碳物品端口时尝试输出产物,
     * 成功输出则消耗流体,并在配方 isConsumed() 为true时消耗槽内物品。
     * 产物阻塞的槽位无需冷却剂也会重试输出
     */
    private void progressRecipes() {
        assert level != null;
        BatchedCasterMeltingModuleInventory inventory = getCasterInventory();
        boolean cooling = coolantModule.isCooling();
        int progress = Math.max(1, Math.round(PROGRESS_PER_CYCLE * getTotalSpeed()));
        List<SilicatedItemOutputBlockEntity> ports = null;
        for (int i = 0; i < inventory.getSlots(); i++) {
            BatchedCasterMeltingModule module = inventory.getModuleIfPresent(i);
            if (module == null || !module.isWorking()) {
                continue;
            }
            if (cooling && module.needsCooling()) {
                module.addProgress(progress);
            }
            if (module.isFinished()) {
                if (ports == null) {
                    ports = getOutputPorts();
                }
                if (!ports.isEmpty() && tryOutput(module.getOutput(), ports)) {
                    module.finishRecipe();
                } else {
                    module.markBlocked();
                }
            }
        }
    }

    /** 当前总冷却速度倍率:结构倍率 × 冷却剂倍率,未处于冷却状态时为0 */
    public float getTotalSpeed() {
        return coolantModule.isCooling() ? coolingMultiplier * coolantModule.getSpeed() : 0f;
    }

    /**
     * 尝试把产物完整地输出到硅碳物品端口
     * @return  是否全部输出
     */
    private boolean tryOutput(ItemStack output, List<SilicatedItemOutputBlockEntity> ports) {
        if (output.isEmpty()) {
            return true;
        }
        // 先模拟分配,确保能全部输出
        ItemStack remaining = output.copy();
        int[] amounts = new int[ports.size()];
        for (int i = 0; i < ports.size() && !remaining.isEmpty(); i++) {
            ItemStack left = ports.get(i).insert(remaining, true);
            amounts[i] = remaining.getCount() - left.getCount();
            remaining = left;
        }
        if (!remaining.isEmpty()) {
            return false;
        }
        for (int i = 0; i < ports.size(); i++) {
            if (amounts[i] > 0) {
                ports.get(i).insert(copyWithCount(output, amounts[i]), false);
            }
        }
        return true;
    }

    private static ItemStack copyWithCount(ItemStack stack, int count) {
        ItemStack copy = stack.copy();
        copy.setCount(count);
        return copy;
    }

    /** 结构内的硅碳物品端口 */
    private List<SilicatedItemOutputBlockEntity> getOutputPorts() {
        List<SilicatedItemOutputBlockEntity> ports = new ArrayList<>();
        if (structure == null || level == null) {
            return ports;
        }
        if (outputPortsDirty) {
            maintainStructure();
        }
        for (BlockPos pos : cachedOutputPorts) {
            if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof SilicatedItemOutputBlockEntity port) {
                ports.add(port);
            } else {
                outputPortsDirty = true;
            }
        }
        return ports;
    }

    /**
     * 结构维护:遍历结构内所有位置,修复与控制器解绑的从属方块并重建硅碳物品端口坐标缓存。
     * 成型结构内的位置被原位替换成另一个合法结构方块(如把砖换成端口)时,新方块实体不会触发结构重检,
     * 也不会被 assignMaster 绑定,由此解绑的接口方块在这里定期补偿
     */
    private void maintainStructure() {
        if (structure == null || level == null || level.isClientSide) {
            return;
        }
        List<BlockPos> positions = new ArrayList<>();
        AtomicBoolean allLoaded = new AtomicBoolean(true);
        structure.forEachContained(pos -> {
            if (!level.isLoaded(pos)) {
                allLoaded.set(false);
                return;
            }
            MultiblockServantRepair.repairBinding(level, pos, this);
            if (level.getBlockEntity(pos) instanceof SilicatedItemOutputBlockEntity) {
                positions.add(pos.immutable());
            }
        });
        cachedOutputPorts = positions;
        outputPortsDirty = !allLoaded.get();
    }

    /**
     * 冷却单元放置在不与炉壁相邻的内部位置时不会通知控制器,
     * 这里借用结构的内部巡检位置检查是否出现了未计入结构的冷却单元
     */
    private void checkInnerCoolingUnit() {
        if (structure == null || level == null) {
            return;
        }
        BlockPos pos = structure.getNextInsideCheck();
        if (!level.isLoaded(pos)) {
            return;
        }
        boolean isUnit = BatchedCasterMultiblock.isCoolingUnit(level.getBlockState(pos));
        if (isUnit != structure.contains(pos)) {
            updateStructure();
        }
    }

    /* 浇筑配方检索 */

    private void checkRecipeCache() {
        long version = ctiRecipes.getReloadVersion();
        if (lastRecipeReloadVersion != version) {
            lastRecipeReloadVersion = version;
            recipeCache.clear();
            noRecipeCache.clear();
        }
    }

    /**
     * 查找物品与流体对应的浇筑配方(浇筑台与浇筑盆),找到后 {@link #castingContainer} 保持为该配方对应的状态
     */
    @Nullable
    private ICastingRecipe findCastingRecipe(ItemStack stack, FluidStack fluid) {
        if (level == null) {
            return null;
        }
        RecipeKey key = !stack.hasTag() && !fluid.hasTag() ? new RecipeKey(stack.getItem(), fluid.getFluid()) : null;
        if (key != null) {
            if (noRecipeCache.contains(key)) {
                return null;
            }
            ICastingRecipe cached = recipeCache.get(key);
            if (cached != null) {
                castingContainer.set(cached.getType() == TinkerRecipeTypes.CASTING_BASIN.get() ? TinkerTags.Items.BASIN_EMPTY_CASTS : TinkerTags.Items.TABLE_EMPTY_CASTS, stack, fluid);
                if (cached.matches(castingContainer, level)) {
                    return cached;
                }
                recipeCache.remove(key);
            }
        }
        ICastingRecipe found = lookup(TinkerRecipeTypes.CASTING_TABLE.get(), TinkerTags.Items.TABLE_EMPTY_CASTS, stack, fluid);
        if (found == null) {
            found = lookup(TinkerRecipeTypes.CASTING_BASIN.get(), TinkerTags.Items.BASIN_EMPTY_CASTS, stack, fluid);
        }
        if (key != null) {
            if (found != null) {
                recipeCache.put(key, found);
            } else if (noRecipeCache.size() < 4096) {
                noRecipeCache.add(key);
            }
        }
        return found;
    }

    @Nullable
    private ICastingRecipe lookup(RecipeType<ICastingRecipe> type, TagKey<Item> emptyCasts, ItemStack stack, FluidStack fluid) {
        assert level != null;
        castingContainer.set(emptyCasts, stack, fluid);
        return level.getRecipeManager().getRecipeFor(type, castingContainer, level).orElse(null);
    }

    private record RecipeKey(Item item, Fluid fluid) {}

    /** 浇筑配方容器:槽内物品 + 流体,物品属于空铸模标签时视为无铸模 */
    private static class CasterCastingContainer implements ICastingContainer {
        private ItemStack stack = ItemStack.EMPTY;
        private FluidStack fluid = FluidStack.EMPTY;

        private void set(TagKey<Item> emptyCasts, ItemStack stack, FluidStack fluid) {
            this.stack = stack.is(emptyCasts) ? ItemStack.EMPTY : stack;
            this.fluid = fluid;
        }

        @Override
        public ItemStack getStack() {
            return stack;
        }

        @Override
        public Fluid getFluid() {
            return fluid.getFluid();
        }

        @Nullable
        @Override
        public CompoundTag getFluidTag() {
            return fluid.getTag();
        }
    }

    /* 客户端同步 */

    /** 标记槽位的配方状态需要同步到客户端 */
    public void markSlotDirty(int slot) {
        if (level != null && !level.isClientSide) {
            dirtySlots.add(slot);
        }
    }

    private void flushSlotSync() {
        if (dirtySlots.isEmpty() || level == null || level.isClientSide) {
            return;
        }
        BatchedCasterMeltingModuleInventory inventory = getCasterInventory();
        Map<Integer, CompoundTag> data = new HashMap<>();
        for (int slot : dirtySlots) {
            if (inventory.validSlot(slot)) {
                data.put(slot, inventory.getModule(slot).writeSyncTag());
            }
        }
        dirtySlots.clear();
        if (!data.isEmpty()) {
            PBatchedCasterSyncS2C.send(this, data);
        }
    }

    /** 客户端:接收槽位的配方状态 */
    public void handleSlotSync(Map<Integer, CompoundTag> data) {
        BatchedCasterMeltingModuleInventory inventory = getCasterInventory();
        data.forEach((slot, tag) -> {
            if (inventory.validSlot(slot)) {
                inventory.getModule(slot).readSyncTag(tag);
            }
        });
    }

    /* 结构 */

    @Override
    protected void setStructure(@Nullable StructureData structure) {
        super.setStructure(structure);
        this.cachedOutputPorts = List.of();
        this.outputPortsDirty = true;
        coolantModule.clearTankCache();
        if (structure != null) {
            int dx = structure.getInnerX(), dy = structure.getInnerY(), dz = structure.getInnerZ();
            // 流体容量包含炉壁与地板
            tank.setCapacity(CAPACITY_PER_BLOCK * (dx + 2) * (dy + 1) * (dz + 2));
            // 槽位数量为内部空间大小
            meltingInventory.resize(dx * dy * dz, dropItem);
            // 冷却剂消耗速率:与冶炼炉相同的方式根据炉壁(含地板与顶盖)方块数缩放
            coolantRate = 1 + (2 * (dx * dy) + 2 * (dy * dz) + 2 * (dx * dz)) / BLOCKS_PER_COOLANT;
            // 冷却速度倍率在结构成型时决定(仅服务端计算,客户端使用同步值)
            if (level != null && !level.isClientSide) {
                coolingMultiplier = computeCoolingMultiplier(structure);
                setChangedFast();
            }
        } else if (level != null && !level.isClientSide) {
            coolingMultiplier = BASE_COOLING_MULTIPLIER;
        }
    }

    /**
     * 统计内部空间中的冷却单元:每个黑色科林斯青铜冷却单元增加 3.0/内部体积,每个锆合金冷却单元增加 16.0/内部体积
     */
    private float computeCoolingMultiplier(StructureData structure) {
        assert level != null;
        BlockPos min = structure.getMinInside();
        BlockPos max = structure.getMaxInside();
        int volume = structure.getInnerX() * structure.getInnerY() * structure.getInnerZ();
        if (volume <= 0) {
            return BASE_COOLING_MULTIPLIER;
        }
        Block hepatizon = CtiBlock.HEPATIZON_COOLING_UNIT.get();
        Block zirconium = CtiBlock.ZIRCONIUM_COOLING_UNIT.get();
        int hepatizonCount = 0;
        int zirconiumCount = 0;
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            BlockState state = level.getBlockState(pos);
            if (state.is(hepatizon)) {
                hepatizonCount++;
            } else if (state.is(zirconium)) {
                zirconiumCount++;
            }
        }
        return BASE_COOLING_MULTIPLIER + (hepatizonCount * HEPATIZON_UNIT_BONUS + zirconiumCount * ZIRCONIUM_UNIT_BONUS) / volume;
    }

    /* NBT */

    @Override
    public void load(CompoundTag nbt) {
        super.load(nbt);
        if (nbt.contains(TAG_COOLING_MULTIPLIER, Tag.TAG_ANY_NUMERIC)) {
            coolingMultiplier = nbt.getFloat(TAG_COOLING_MULTIPLIER);
        }
        coolantModule.readFromTag(nbt);
    }

    @Override
    public void saveAdditional(CompoundTag compound) {
        super.saveAdditional(compound);
        coolantModule.writeToTag(compound);
    }

    @Override
    public void saveSynced(CompoundTag compound) {
        super.saveSynced(compound);
        compound.putFloat(TAG_COOLING_MULTIPLIER, coolingMultiplier);
    }
}

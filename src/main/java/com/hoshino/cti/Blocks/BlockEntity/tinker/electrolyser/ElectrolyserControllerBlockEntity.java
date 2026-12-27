package com.hoshino.cti.Blocks.BlockEntity.tinker.electrolyser;

import com.hoshino.cti.Capabilitiess.IElectronAcceptor;
import com.hoshino.cti.Capabilitiess.ctiCapabilities;
import com.hoshino.cti.Screen.menu.ElectrolyserMenu;
import com.hoshino.cti.register.CtiBlockEntityType;
import com.hoshino.cti.register.CtiRecipeTypes;
import com.hoshino.cti.recipe.ElectrodeSide;
import com.hoshino.cti.recipe.ElectrodeWearRecipe;
import com.hoshino.cti.recipe.ElectrolyserRecipe;
import com.hoshino.cti.recipe.ElectroplatingRecipe;
import com.hoshino.cti.recipe.ctiRecipes;
import com.hoshino.cti.util.MultiblockServantRepair;
import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;
import slimeknights.tconstruct.library.recipe.FluidValues;
import slimeknights.tconstruct.smeltery.block.component.OrientableSmelteryBlock;
import slimeknights.tconstruct.smeltery.block.controller.ControllerBlock;
import slimeknights.tconstruct.smeltery.block.entity.controller.HeatingStructureBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.module.MeltingModuleInventory;
import slimeknights.tconstruct.smeltery.block.entity.multiblock.HeatingStructureMultiblock;
import slimeknights.tconstruct.smeltery.block.entity.multiblock.HeatingStructureMultiblock.StructureData;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;

/**
 * 电解炉控制器(阴极/阳极)
 * 阴极炉在ServerTick中主动运行:检测电极与流体,按配方产生的电子数量向外部的电子接受者(经由硅碳电子传导孔)发送电子,
 * 若电子能全部发送则执行配方;阳极炉不主动运行,在接受到电子时按需执行配方
 */
public class ElectrolyserControllerBlockEntity extends HeatingStructureBlockEntity {
    /**
     * 流体容量为精炼炉的1/32
     */
    private static final int CAPACITY_PER_BLOCK = FluidValues.INGOT * 64 / 32;
    /** 阴极炉尝试电解的间隔(tick) */
    private static final int CYCLE_INTERVAL = 4;
    /** 执行一次电解后控制器的点亮时长(tick) */
    private static final int ACTIVE_TICKS = 10;
    private static final Component NAME_CATHODE = Component.translatable("gui.cti.electrolyser_cathode");
    private static final Component NAME_ANODE = Component.translatable("gui.cti.electrolyser_anode");

    @Getter
    private final ElectrodeSide side;
    /** 仅阳极炉暴露电子接受能力 */
    private final LazyOptional<IElectronAcceptor> electronAcceptor;

    /** 近期使用的工作配方缓存(5个) */
    private final RecentCache<ElectrolyserRecipe> workCache = new RecentCache<>(5);
    /** 近期使用的电极损耗配方缓存(5个) */
    private final RecentCache<ElectrodeWearRecipe> wearCache = new RecentCache<>(5);
    /** 近期使用的电镀配方缓存(2个) */
    private final RecentCache<ElectroplatingRecipe> platingCache = new RecentCache<>(2);

    protected final RecentCache<Item> electrodeBlacklist = new RecentCache<>(5);
    /** 上次同步配方缓存时的全局重载版本号 */
    private long lastRecipeReloadVersion = -1L;

    /** 执行电解后的点亮倒计时 */
    private int activeTicks = 0;

    /** 结构内电子传导孔坐标缓存（结构更新或首次加载时惰性构建，避免每4tick全三维立方体遍历） */
    private List<BlockPos> cachedElectronPorts = List.of();
    private boolean electronPortsDirty = true;

    private int electronsAccepted = 0;
    private int electronsNeeded = 0;
    //1-电荷无法传递；2-无可用电极；3-无可用配方；4-输入流体不足；5-没有输出空间；6-能量不足
    private int failReason = 0;
    public final ContainerData DATA;

    /** 阳极炉同tick内 simulate -> execute 周期缓存，避免同一tick重复 prepareCycle */
    @Nullable
    private ElectrolysisCycle cachedAnodeCycle = null;
    private long cachedAnodeTick = -1L;

    public ElectrolyserControllerBlockEntity(BlockPos pos, BlockState state, ElectrodeSide side) {
        this(side.isCathode() ? CtiBlockEntityType.ELECTROLYSER_CATHODE.get() : CtiBlockEntityType.ELECTROLYSER_ANODE.get(), pos, state, side);
    }

    public ElectrolyserControllerBlockEntity(BlockEntityType<? extends HeatingStructureBlockEntity> type, BlockPos pos, BlockState state, ElectrodeSide side) {
        super(type, pos, state, side.isCathode() ? NAME_CATHODE : NAME_ANODE);
        this.side = side;
        if (side.isAnode()) {
            this.electronAcceptor = LazyOptional.of(() -> this::acceptElectrons);
        } else {
            this.electronAcceptor = LazyOptional.empty();
        }
        DATA = new ContainerData() {
            @Override
            public int get(int pIndex) {
                return switch (pIndex){
                    case 0-> ElectrolyserControllerBlockEntity.this.failReason;
                    case 1-> ElectrolyserControllerBlockEntity.this.electronsAccepted;
                    case 2-> ElectrolyserControllerBlockEntity.this.electronsNeeded;
                    default -> 0;
                };
            }
            @Override
            public void set(int pIndex, int pValue) {
            }
            @Override
            public int getCount() {
                return 3;
            }
        };
    }

    /** 供硅碳电子传导孔代理使用 */
    public LazyOptional<IElectronAcceptor> getElectronAcceptorCapability() {
        return electronAcceptor;
    }

    public ElectrolyserMeltingInventory getElectrodeInventory() {
        return (ElectrolyserMeltingInventory) getMeltingInventory();
    }

    @Override
    protected HeatingStructureMultiblock<?> createMultiblock() {
        return new ElectrolyserMultiblock(this);
    }

    @Override
    protected MeltingModuleInventory createMeltingInventory() {
        return new ElectrolyserMeltingInventory(this, tank);
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new ElectrolyserMenu(id, inv, this,this.DATA);
    }

    @Override
    protected boolean isDebugItem(ItemStack stack) {
        return false;
    }

    /* 工作流程 */

    /**
     * 电解炉的工作流程:阴极炉由ServerTick驱动,阳极炉由电子接受事件驱动
     */
    @Override
    protected void heat() {
        // 每5秒一次结构维护:修复与控制器解绑的从属方块(阴极靠传导孔发送电子,阳极靠传导孔代理接受电子,
        // 两侧的传导孔都依赖主从绑定,而原位替换方块不会触发结构重检,解绑只能由控制器主动补偿)
        if (level != null && !level.isClientSide && level.getGameTime() % MultiblockServantRepair.MAINTENANCE_INTERVAL == 0) {
            maintainStructure();
        }
        if (side != ElectrodeSide.CATHODE) {
            return;
        }
        if (tick % CYCLE_INTERVAL != 0) {
            return;
        }
        runCathodeCycle();
    }

    @Override
    protected void serverTick(Level level, BlockPos pos, BlockState state) {
        super.serverTick(level, pos, state);
        if (!level.isClientSide && activeTicks > 0) {
            activeTicks--;
        }
        boolean active = activeTicks > 0;
        if (!level.isClientSide && state.hasProperty(ControllerBlock.ACTIVE) && state.getValue(ControllerBlock.ACTIVE) != active) {
            level.setBlockAndUpdate(pos, state.setValue(ControllerBlock.ACTIVE, active));
        }
    }

    /**
     * 阴极炉的一次电解:检测配方,尝试向结构内硅碳电子传导孔相邻的结构外方块发送电子,
     * 若电子能全部发送(多一个少一个都不行)则真正发送电子并执行配方
     */
    private void runCathodeCycle() {
        if (level == null || level.isClientSide || structure == null) {
            return;
        }
        ElectrolysisCycle cycle = prepareCycle();
        if (cycle == null) {
            return;
        }
        // 收集结构内所有硅碳电子传导孔外侧的电子接受者
        List<ElectronTarget> targets = collectElectronTargets();
        if (targets.isEmpty()) {
            return;
        }
        // 先模拟分发,必须能全部发送(同一接收者实例按引用去重,避免多传导孔指向同一阳极时重复simulate)
        int remaining = cycle.electrons();
        this.electronsNeeded = remaining;
        int totalAccepted = 0;
        Map<IElectronAcceptor, Integer> acceptedMap = new IdentityHashMap<>();
        for (ElectronTarget target : targets) {
            IElectronAcceptor acceptor = target.acceptor();
            if (acceptor == null || acceptedMap.containsKey(acceptor)) {
                continue;
            }
            int accepted = acceptor.acceptElectrons(remaining, true);
            totalAccepted+=accepted;
            acceptedMap.put(acceptor, accepted);
            remaining -= accepted;
            if (remaining == 0) {
                break;
            }
        }
        this.electronsAccepted = totalAccepted;
        if (remaining != 0) {
            this.failReason = 1;
            return;
        }
        // 电子能全部发送,真正发送并执行配方
        for (Map.Entry<IElectronAcceptor, Integer> entry : acceptedMap.entrySet()) {
            int accepted = entry.getValue();
            if (accepted > 0) {
                entry.getKey().acceptElectrons(accepted, false);
            }
        }
        executeCycle(cycle);
    }

    /**
     * 阳极炉接受电子:simulate时按当前需求返回需要的电子数量,真正接受电子时执行配方
     */
    public int acceptElectrons(int count, boolean simulate) {
        if (side != ElectrodeSide.ANODE || level == null || level.isClientSide || structure == null || count <= 0) {
            return 0;
        }
        long now = level.getGameTime();
        ElectrolysisCycle cycle;
        if (!simulate && cachedAnodeCycle != null && cachedAnodeTick == now) {
            cycle = cachedAnodeCycle;
            cachedAnodeCycle = null;
            cachedAnodeTick = -1L;
        } else {
            cycle = prepareCycle();
        }
        if (cycle == null || cycle.electrons() > count) {
            return 0;
        }
        if (simulate) {
            cachedAnodeCycle = cycle;
            cachedAnodeTick = now;
        } else {
            executeCycle(cycle);
        }
        return cycle.electrons();
    }

    private List<BlockPos> getElectronPortPositions() {
        if (structure == null || level == null) {
            return List.of();
        }
        if (electronPortsDirty) {
            maintainStructure();
        }
        return cachedElectronPorts;
    }

    /**
     * 结构维护:遍历结构内所有位置,修复与控制器解绑的从属方块并重建电荷传导孔坐标缓存。
     * 成型结构内的位置被原位替换成另一个合法结构方块(如把砖换成传导孔)时,新方块实体不会触发结构重检,
     * 也不会被 assignMaster 绑定,由此解绑的传导孔在这里定期补偿
     */
    private void maintainStructure() {
        if (structure == null || level == null || level.isClientSide) {
            return;
        }
        List<BlockPos> ports = new ArrayList<>();
        AtomicBoolean allLoaded = new AtomicBoolean(true);
        structure.forEachContained(pos -> {
            if (!level.isLoaded(pos)) {
                allLoaded.set(false);
                return;
            }
            MultiblockServantRepair.repairBinding(level, pos, this);
            if (level.getBlockEntity(pos) instanceof ElectronPortBlockEntity) {
                ports.add(pos.immutable());
            }
        });
        cachedElectronPorts = ports;
        electronPortsDirty = !allLoaded.get();
    }

    /**
     * 收集结构内所有硅碳电子传导孔,并从其朝向的结构外相邻方块实体获取IElectronAcceptor
     */
    private List<ElectronTarget> collectElectronTargets() {
        List<ElectronTarget> targets = new ArrayList<>();
        assert structure != null && level != null;
        for (BlockPos pos : getElectronPortPositions()) {
            if (!level.isLoaded(pos) || !(level.getBlockEntity(pos) instanceof ElectronPortBlockEntity)) {
                electronPortsDirty = true;
                continue;
            }
            BlockState portState = level.getBlockState(pos);
            if (!portState.hasProperty(OrientableSmelteryBlock.FACING)) {
                continue;
            }
            Direction facing = portState.getValue(OrientableSmelteryBlock.FACING);
            BlockPos neighborPos = pos.relative(facing);
            if (!level.isLoaded(neighborPos)) {
                continue;
            }
            var neighbor = level.getBlockEntity(neighborPos);
            if (neighbor != null) {
                var capability = neighbor.getCapability(ctiCapabilities.ELECTRON_ACCEPTOR, facing.getOpposite());
                if (capability.isPresent()) {
                    targets.add(new ElectronTarget(capability.orElse(null)));
                }
            }
        }
        return targets;
    }

    /** 电子传导孔外侧的电子接受者 */
    private record ElectronTarget(IElectronAcceptor acceptor) {}

    /**
     * 一次电解的数据
     * @param recipe        命中的工作配方
     * @param multiplier    电极数量(配方翻倍倍数)
     * @param electrodeSlots 参与电解的电极槽位
     */
    private record ElectrolysisCycle(ElectrolyserRecipe recipe, int multiplier, List<Integer> electrodeSlots) {
        private int electrons() {
            return recipe.getElectrons() * multiplier;
        }
    }

    /**
     * 检测炉内电极与流体,判定一次电解是否可以进行(不做任何副作用)
     * @return 可以进行的一次电解数据,不满足条件时返回null
     */
    @Nullable
    private ElectrolysisCycle prepareCycle() {
        if (level == null || structure == null) {
            return null;
        }
        ElectrolyserMeltingInventory inventory = getElectrodeInventory();
        // 参与电解的电极槽:未标记已损耗,且电极有损耗配方与寿命
        List<Integer> electrodeSlots = new ArrayList<>();
        for (int i = 0; i < inventory.getSlots(); i++) {
            ElectrolyserMeltingModule module = inventory.getModule(i);
            ItemStack stack = module.getStack();
            if (stack.isEmpty() || module.isSpent()) {
                continue;
            }
            ElectrodeWearRecipe wearRecipe = findWearRecipe(stack);
            if (wearRecipe != null && wearRecipe.getLifetime(side) > 0) {
                electrodeSlots.add(i);
            }
        }
        if (electrodeSlots.isEmpty()) {
            failReason=2;
            return null;
        }
        int multiplier = electrodeSlots.size();
        // 按炉内流体层读取工作配方
        ElectrolyserRecipe recipe = null;
        for (FluidStack fluid : tank.getFluids()) {
            if (!fluid.isEmpty()) {
                recipe = findWorkRecipe(fluid);
                if (recipe != null) {
                    break;
                }
            }
        }
        if (recipe == null) {
            failReason = 3;
            return null;
        }
        int inputAmount = recipe.getInput().getAmount() * multiplier;
        // 输入流体需求
        boolean hasInput = false;
        for (FluidStack fluid : tank.getFluids()) {
            if (fluid.isFluidEqual(recipe.getInput()) && fluid.getAmount() >= inputAmount) {
                hasInput = true;
                break;
            }
        }
        if (!hasInput) {
            failReason = 4;
            return null;
        }
        // 输出流体空间:累加全部输出体积并计入即将消耗的输入体积,防止满罐死锁与多产物溢出吞流体
        long totalOutput = 0L;
        for (FluidStack output : recipe.getOutputs()) {
            long amount = (long) output.getAmount() * multiplier;
            if (amount < 0 || amount > Integer.MAX_VALUE) {
                return null;
            }
            totalOutput += amount;
        }
        if ((long) tank.getRemainingSpace() + inputAmount < totalOutput) {
            failReason = 5;
            return null;
        }
        // 能量需求(由硅碳电池提供)
        long energyCost = (long) recipe.getEnergy() * multiplier;
        if (getStoredEnergyLong() < energyCost) {
            failReason = 6;
            return null;
        }
        int electrons = recipe.getElectrons() * multiplier;
        if (electrons <= 0) {
            return null;
        }
        return new ElectrolysisCycle(recipe, multiplier, electrodeSlots);
    }

    /**
     * 执行一次电解:处理流体、损耗电极、消耗能量
     */
    private void executeCycle(ElectrolysisCycle cycle) {
        this.failReason = 0;
        if (level == null) {
            return;
        }
        ElectrolyserRecipe recipe = cycle.recipe();
        int multiplier = cycle.multiplier();
        // 处理流体:消耗输入
        FluidStack input = new FluidStack(recipe.getInput(), recipe.getInput().getAmount() * multiplier);
        tank.drain(input, FluidAction.EXECUTE);
        // 处理流体:产出输出
        for (FluidStack output : recipe.getOutputs()) {
            tank.fill(new FluidStack(output, output.getAmount() * multiplier), FluidAction.EXECUTE);
        }
        // 消耗能量(硅碳电池)
        consumeEnergy((long) recipe.getEnergy() * multiplier);
        // 损耗电极
        FluidStack platingFluid = recipe.getInput().copy();
        for (int slot : cycle.electrodeSlots()) {
            applyElectrodeConsumption(slot, platingFluid);
        }
        activeTicks = ACTIVE_TICKS;
    }

    /**
     * 单个电极槽的电解消耗:先检测电镀配方,合适则将电极替换为电镀产物并标记已损耗;
     * 否则积累损耗值,达到使用寿命时执行损耗配方并标记已损耗
     */
    private void applyElectrodeConsumption(int slotIndex, FluidStack fluid) {
        if (level == null) {
            return;
        }
        ElectrolyserMeltingInventory inventory = getElectrodeInventory();
        ElectrolyserMeltingModule module = inventory.getModule(slotIndex);
        ItemStack stack = module.getStack();
        if (stack.isEmpty()) {
            return;
        }

        // 正常损耗
        module.addWear();
        ElectrodeWearRecipe wearRecipe = findWearRecipe(stack);
        if (wearRecipe == null) {
            return;
        }
        // 电镀判定
        if (module.getWear() >= wearRecipe.getLifetime(side)/16) {
            ElectroplatingRecipe plating = null;
            for (FluidStack stack1 : tank.getFluids()) {
                var recipe = findPlatingRecipe(stack1, stack);
                if (recipe != null) plating = recipe;
            }
            if (plating != null) {
                var consume = plating.getFluid().copy();
                if (tank.drain(consume, FluidAction.SIMULATE).getAmount() == consume.getAmount()) {
                    tank.drain(consume, FluidAction.EXECUTE);
                    inventory.setStackInSlot(slotIndex, plating.getOutput().copy());
                    module.markSpent();
                    return;
                }
            }
        }
        if (module.getWear() >= wearRecipe.getLifetime(side)) {
            ElectrodeWearRecipe.WearProduct product = wearRecipe.getProduct(side);
            ItemStack replacement = ItemStack.EMPTY;
            // 概率检定,未通过则只移除电极不给产物
            if (!product.stack().isEmpty() && level.random.nextFloat() < product.chance()) {
                replacement = product.stack().copy();
            }
            inventory.setStackInSlot(slotIndex, replacement);
            module.markSpent();
        }
    }

    /* 能量(硅碳电池,绑定方式同燃料储罐:结构中的电池位置列表) */

    /**
     * 结构内硅碳电池中储存的总能量(64位防溢出)
     */
    public long getStoredEnergyLong() {
        if (level == null || structure == null) {
            return 0L;
        }
        long total = 0L;
        for (BlockPos pos : structure.getTanks()) {
            if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof SilicatedEnergyStorageBlockEntity battery) {
                total += battery.getEnergyStored();
            }
        }
        return total;
    }

    public int getStoredEnergy() {
        return (int) Math.min(Integer.MAX_VALUE, getStoredEnergyLong());
    }

    /**
     * 结构内硅碳电池的总容量(64位防溢出)
     */
    public long getEnergyCapacityLong() {
        if (level == null || structure == null) {
            return 0L;
        }
        long total = 0L;
        for (BlockPos pos : structure.getTanks()) {
            if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof SilicatedEnergyStorageBlockEntity battery) {
                total += battery.getMaxEnergyStored();
            }
        }
        return total;
    }

    public int getEnergyCapacity() {
        return (int) Math.min(Integer.MAX_VALUE, getEnergyCapacityLong());
    }

    /**
     * 从硅碳电池中消耗能量
     */
    private void consumeEnergy(long amount) {
        if (level == null || structure == null || amount <= 0) {
            return;
        }
        long remaining = amount;
        for (BlockPos pos : structure.getTanks()) {
            if (remaining <= 0) {
                break;
            }
            if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof SilicatedEnergyStorageBlockEntity battery) {
                int toDrain = (int) Math.min(Integer.MAX_VALUE, remaining);
                remaining -= battery.drainEnergy(toDrain, false);
            }
        }
    }

    /* 配方检索:优先从近期缓存的几个配方中搜索 */

    private void checkRecipeCache() {
        long currentVersion = ctiRecipes.getReloadVersion();
        if (this.lastRecipeReloadVersion != currentVersion) {
            boolean hadPrevious = this.lastRecipeReloadVersion != -1L;
            this.lastRecipeReloadVersion = currentVersion;
            this.workCache.clear();
            this.wearCache.clear();
            this.platingCache.clear();
            this.electrodeBlacklist.clear();
            this.cachedAnodeCycle = null;
            if (hadPrevious && this.level != null && !this.level.isClientSide && this.structure != null) {
                ElectrolyserMeltingInventory inventory = getElectrodeInventory();
                for (int i = 0; i < inventory.getSlots(); i++) {
                    ElectrolyserMeltingModule module = inventory.getModule(i);
                    ItemStack slotStack = module.getStack();
                    if (!slotStack.isEmpty() && !module.isSpent()) {
                        ElectrodeWearRecipe wear = findWearRecipe(slotStack);
                        module.set(1, wear != null ? wear.getLifetime(side) : 0);
                    }
                }
            }
        }
    }

    @Nullable
    public ElectrodeWearRecipe findWearRecipe(ItemStack stack) {
        if (level == null) {
            return null;
        }
        checkRecipeCache();
        ElectrodeWearRecipe cached = wearCache.find(recipe -> recipe.matches(stack));
        if (cached != null) {
            return cached;
        }
        if (electrodeBlacklist.find(stack::is)!=null)
            return null;
        for (ElectrodeWearRecipe recipe : level.getRecipeManager().getAllRecipesFor(CtiRecipeTypes.ELECTRODE_WEAR.get())) {
            if (recipe.matches(stack)) {
                wearCache.add(recipe);
                return recipe;
            }
        }
        electrodeBlacklist.add(stack.getItem());
        return null;
    }

    @Nullable
    private ElectrolyserRecipe findWorkRecipe(FluidStack fluid) {
        if (level == null) {
            return null;
        }
        checkRecipeCache();
        var type = side.isCathode() ? CtiRecipeTypes.ELECTROLYSER_CATHODE.get() : CtiRecipeTypes.ELECTROLYSER_ANODE.get();
        ElectrolyserRecipe cached = workCache.find(recipe -> recipe.matchesFluid(fluid));
        if (cached != null) {
            return cached;
        }
        for (ElectrolyserRecipe recipe : level.getRecipeManager().getAllRecipesFor(type)) {
            if (recipe.matchesFluid(fluid)) {
                workCache.add(recipe);
                return recipe;
            }
        }
        return null;
    }

    @Nullable
    private ElectroplatingRecipe findPlatingRecipe(FluidStack fluid, ItemStack stack) {
        if (level == null) {
            return null;
        }
        checkRecipeCache();
        ElectroplatingRecipe cached = platingCache.find(recipe -> recipe.matches(fluid, stack, side));
        if (cached != null) {
            return cached;
        }
        for (ElectroplatingRecipe recipe : level.getRecipeManager().getAllRecipesFor(CtiRecipeTypes.ELECTROPLATING.get())) {
            if (recipe.matches(fluid, stack, side)) {
                platingCache.add(recipe);
                return recipe;
            }
        }
        return null;
    }

    /** 近期使用配方的小型缓存,先进先出并提升最近使用的条目,不参与存档 */
    private static final class RecentCache<R> {
        private final int capacity;
        private final ArrayDeque<R> entries = new ArrayDeque<>();

        private RecentCache(int capacity) {
            this.capacity = capacity;
        }

        @Nullable
        private R find(Predicate<R> matcher) {
            for (Iterator<R> it = entries.iterator(); it.hasNext(); ) {
                R entry = it.next();
                if (matcher.test(entry)) {
                    it.remove();
                    entries.addFirst(entry);
                    return entry;
                }
            }
            return null;
        }

        private void add(R recipe) {
            entries.removeIf(entry -> entry == recipe);
            if (entries.size() >= capacity) {
                entries.removeLast();
            }
            entries.addFirst(recipe);
        }

        private void clear() {
            entries.clear();
        }
    }

    /* 结构 */

    @Override
    protected void setStructure(@Nullable StructureData structure) {
        super.setStructure(structure);
        this.cachedElectronPorts = List.of();
        this.electronPortsDirty = true;
        this.cachedAnodeCycle = null;
        if (structure != null) {
            int dx = structure.getInnerX(), dy = structure.getInnerY(), dz = structure.getInnerZ();
            // 流体容量为精炼炉的1/32
            tank.setCapacity(CAPACITY_PER_BLOCK * (dx + 2) * (dy + 1) * (dz + 2));
            // 电极槽位数量:等同与炉子高度
            int slots = Math.max(1, dy);
            getElectrodeInventory().resize(slots, dropItem);
        }
    }

    /**
     * 破坏控制器时掉落槽内物品:带有损耗值的槽内电极直接销毁,不参与掉落
     */
    public void dropInventoryContents() {
        ElectrolyserMeltingInventory inventory = getElectrodeInventory();
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (stack.isEmpty()) {
                continue;
            }
            inventory.setStackInSlot(i, ItemStack.EMPTY);
            if (!inventory.getModule(i).isSpent() && inventory.getModule(i).getWear() > 0) {
                continue;
            }
            dropItem.accept(stack);
        }
    }

    /* 同步与能力 */

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> capability, @org.jetbrains.annotations.Nullable Direction facing) {
        if (capability == ctiCapabilities.ELECTRON_ACCEPTOR && side.isAnode()) {
            return electronAcceptor.cast();
        }
        return super.getCapability(capability, facing);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        electronAcceptor.invalidate();
    }
}

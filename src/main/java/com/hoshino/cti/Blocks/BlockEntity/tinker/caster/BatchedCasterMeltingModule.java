package com.hoshino.cti.Blocks.BlockEntity.tinker.caster;

import lombok.Getter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.items.ItemHandlerHelper;
import slimeknights.tconstruct.common.network.InventorySlotSyncPacket;
import slimeknights.tconstruct.common.network.TinkerNetwork;
import slimeknights.tconstruct.library.recipe.casting.ICastingRecipe;
import slimeknights.tconstruct.smeltery.block.entity.module.MeltingModule;

import javax.annotation.Nullable;

/**
 * 铸造炉的槽位模块
 * 与普通 {@link MeltingModule} 不同,存储的配方为浇筑配方 {@link ICastingRecipe},
 * 并额外存储一份已转移进本槽位、等待冷却的流体 {@link #inputFluid}。
 * 基类的进度字段均为private,本类使用自己的字段并重写全部访问方法。
 * <p>
 * 进度单位为 tick*10,与浇筑台在速度倍率1.0时的冷却速度一致。
 */
public class BatchedCasterMeltingModule extends MeltingModule {
    private static final String TAG_CURRENT_TIME = "time";
    private static final String TAG_REQUIRED_TIME = "required";
    private static final String TAG_INPUT_FLUID = "input_fluid";
    private static final String TAG_OUTPUT = "output";
    private static final String TAG_CONSUMED = "consumed";
    private static final String TAG_RECIPE = "recipe";
    /** GUI同步时进度条的归一化精度,保证数值落在DataSlot的short范围内 */
    private static final int SYNC_SCALE = 1000;

    private final BatchedCasterControllerBlockEntity owner;
    private final int slotIndex;

    @Getter
    private ItemStack stack = ItemStack.EMPTY;
    /** 当前冷却进度,{@link #NO_SPACE} 表示冷却完成但产物无法输出 */
    private int currentTime = 0;
    /** 完成冷却所需进度,大于0表示该槽位正在执行配方 */
    private int requiredTime = 0;
    /** 已转移进本槽位的流体 */
    @Getter
    private FluidStack inputFluid = FluidStack.EMPTY;
    /** 冷却产出,在设定配方时计算 */
    @Getter
    private ItemStack output = ItemStack.EMPTY;
    /** 配方完成时是否消耗槽内物品 */
    @Getter
    private boolean consumed = false;
    /** 当前配方,读档后按ID惰性解析 */
    @Nullable
    private ICastingRecipe recipe;
    @Nullable
    private ResourceLocation recipeId;

    public BatchedCasterMeltingModule(BatchedCasterControllerBlockEntity owner, int slotIndex) {
        // 浇筑由控制器统一处理,基类的输出回调与矿石倍率都不会被使用
        super(owner, recipe -> false, (rate, amount) -> amount, slotIndex);
        this.owner = owner;
        this.slotIndex = slotIndex;
    }

    /* 状态 */

    /** 是否正在执行配方(已设定配方并填充流体) */
    public boolean isWorking() {
        return requiredTime > 0;
    }

    /** 是否仍需要冷却(正在执行配方且进度未满) */
    public boolean needsCooling() {
        return requiredTime > 0 && currentTime != NO_SPACE && currentTime < requiredTime;
    }

    /** 冷却是否已完成(进度已满或在等待输出) */
    public boolean isFinished() {
        return requiredTime > 0 && (currentTime == NO_SPACE || currentTime >= requiredTime);
    }

    /** 产物是否因无法输出而阻塞 */
    public boolean isBlocked() {
        return requiredTime > 0 && currentTime == NO_SPACE;
    }

    /** 当前配方,读档后首次访问时从配方管理器解析 */
    @Nullable
    public ICastingRecipe getRecipe() {
        if (recipe == null && recipeId != null) {
            Level level = owner.getLevel();
            if (level != null) {
                Recipe<?> found = level.getRecipeManager().byKey(recipeId).orElse(null);
                if (found instanceof ICastingRecipe casting) {
                    recipe = casting;
                }
                recipeId = null;
            }
        }
        return recipe;
    }

    /* 配方流程 */

    /**
     * 设定配方并转移流体,由控制器在tick0调用
     * @param recipe       浇筑配方
     * @param fluid        已从炉内抽出并转移到本槽位的流体
     * @param coolingTime  配方冷却时间(tick)
     * @param output       冷却产出
     * @param consumed     完成时是否消耗槽内物品
     */
    public void startRecipe(ICastingRecipe recipe, FluidStack fluid, int coolingTime, ItemStack output, boolean consumed) {
        this.recipe = recipe;
        this.recipeId = null;
        this.inputFluid = fluid.copy();
        this.output = output.copy();
        this.consumed = consumed;
        this.currentTime = 0;
        this.requiredTime = Math.max(1, coolingTime) * 10;
        owner.setChangedFast();
        owner.markSlotDirty(slotIndex);
    }

    /** 增加冷却进度 */
    public void addProgress(int amount) {
        if (needsCooling()) {
            currentTime = Math.min(requiredTime, currentTime + amount);
            owner.setChangedFast();
        }
    }

    /** 标记产物无法输出 */
    public void markBlocked() {
        if (currentTime != NO_SPACE) {
            currentTime = NO_SPACE;
            owner.setChangedFast();
            owner.markSlotDirty(slotIndex);
        }
    }

    /**
     * 产物已输出:消耗流体并清除配方,在 {@link #consumed} 为true时消耗槽内物品
     */
    public void finishRecipe() {
        boolean consumeItem = consumed;
        clearRecipe();
        owner.setChangedFast();
        owner.markSlotDirty(slotIndex);
        if (consumeItem) {
            setStack(ItemStack.EMPTY);
        }
    }

    /**
     * 中止配方并取出槽内流体(槽位被移除等场合,用于把流体还给炉子)
     * @return  槽内流体
     */
    public FluidStack abortRecipe() {
        FluidStack fluid = inputFluid;
        clearRecipe();
        owner.setChangedFast();
        owner.markSlotDirty(slotIndex);
        return fluid;
    }

    private void clearRecipe() {
        recipe = null;
        recipeId = null;
        inputFluid = FluidStack.EMPTY;
        output = ItemStack.EMPTY;
        consumed = false;
        currentTime = 0;
        requiredTime = 0;
    }

    /* 物品 */

    @Override
    public void setStack(ItemStack newStack) {
        Level level = owner.getLevel();
        // 物品变化时同步到客户端,用于TESR显示
        if (slotIndex != -1 && level != null && !level.isClientSide && !ItemStack.matches(stack, newStack)) {
            TinkerNetwork.getInstance().sendToClientsAround(new InventorySlotSyncPacket(newStack, slotIndex, owner.getBlockPos()), level, owner.getBlockPos());
        }
        // 物品被替换时,之前的配方失效
        if (newStack.isEmpty() || stack.isEmpty() || !ItemHandlerHelper.canItemStacksStack(stack, newStack)) {
            if (requiredTime > 0 || !inputFluid.isEmpty()) {
                clearRecipe();
                if (level != null && !level.isClientSide) {
                    owner.markSlotDirty(slotIndex);
                }
            }
        }
        this.stack = newStack;
        owner.setChangedFast();
    }

    /* 基类熔炼逻辑在铸造炉中不使用 */

    @Override
    public boolean canHeatItem(int temperature) {
        return false;
    }

    @Override
    public void heatItem(int temperature) {}

    @Override
    public void coolItem() {}

    /* 进度访问,GUI的进度条同样通过这些方法读取 */

    @Override
    public int getCurrentTime() {
        return currentTime;
    }

    @Override
    public int getRequiredTime() {
        return requiredTime;
    }

    /**
     * 复用"所需温度"表示是否需要冷却剂:正在冷却的槽位返回1,
     * GUI以冷却状态(0或1)作为温度,缺少冷却剂时显示对应的进度条
     */
    @Override
    public int getRequiredTemp() {
        return needsCooling() ? 1 : 0;
    }

    /* NBT */

    @Override
    public CompoundTag writeToTag() {
        CompoundTag nbt = new CompoundTag();
        if (!stack.isEmpty()) {
            stack.save(nbt);
            writeRecipeData(nbt);
            ICastingRecipe current = getRecipe();
            if (current != null) {
                nbt.putString(TAG_RECIPE, current.getId().toString());
            } else if (recipeId != null) {
                nbt.putString(TAG_RECIPE, recipeId.toString());
            }
        }
        return nbt;
    }

    @Override
    public void readFromTag(CompoundTag nbt) {
        stack = ItemStack.of(nbt);
        readRecipeData(nbt);
        recipe = null;
        recipeId = null;
        if (!stack.isEmpty() && requiredTime > 0 && nbt.contains(TAG_RECIPE, Tag.TAG_STRING)) {
            recipeId = ResourceLocation.tryParse(nbt.getString(TAG_RECIPE));
        }
        Level level = owner.getLevel();
        if (level != null && level.isClientSide) {
            normalizeProgress();
        }
    }

    /**
     * 客户端只需要进度比例:统一换算为 {@link #SYNC_SCALE} 制,与GUI同步的数值保持一致,
     * 避免存档数值与DataSlot的归一化数值混用导致进度条比例错误
     */
    private void normalizeProgress() {
        if (requiredTime > 0 && requiredTime != SYNC_SCALE) {
            if (currentTime != NO_SPACE) {
                currentTime = (int) Math.min(SYNC_SCALE, Math.max(0L, (long) currentTime * SYNC_SCALE / requiredTime));
            }
            requiredTime = SYNC_SCALE;
        }
    }

    /** 配方状态数据,同时用于存档与客户端同步 */
    private void writeRecipeData(CompoundTag nbt) {
        nbt.putInt(TAG_CURRENT_TIME, currentTime);
        nbt.putInt(TAG_REQUIRED_TIME, requiredTime);
        if (!inputFluid.isEmpty()) {
            nbt.put(TAG_INPUT_FLUID, inputFluid.writeToNBT(new CompoundTag()));
        }
        if (!output.isEmpty()) {
            nbt.put(TAG_OUTPUT, output.save(new CompoundTag()));
        }
        if (consumed) {
            nbt.putBoolean(TAG_CONSUMED, true);
        }
    }

    private void readRecipeData(CompoundTag nbt) {
        currentTime = nbt.getInt(TAG_CURRENT_TIME);
        requiredTime = nbt.getInt(TAG_REQUIRED_TIME);
        inputFluid = nbt.contains(TAG_INPUT_FLUID, Tag.TAG_COMPOUND) ? FluidStack.loadFluidStackFromNBT(nbt.getCompound(TAG_INPUT_FLUID)) : FluidStack.EMPTY;
        output = nbt.contains(TAG_OUTPUT, Tag.TAG_COMPOUND) ? ItemStack.of(nbt.getCompound(TAG_OUTPUT)) : ItemStack.EMPTY;
        consumed = nbt.getBoolean(TAG_CONSUMED);
    }

    /** 客户端同步数据(不含物品,物品由 {@link InventorySlotSyncPacket} 同步) */
    public CompoundTag writeSyncTag() {
        CompoundTag nbt = new CompoundTag();
        writeRecipeData(nbt);
        return nbt;
    }

    /** 客户端读取同步数据 */
    public void readSyncTag(CompoundTag nbt) {
        readRecipeData(nbt);
        recipe = null;
        recipeId = null;
        normalizeProgress();
    }

    /* GUI同步:进度按比例归一化,避免超出DataSlot的short范围 */

    @Override
    public int getCount() {
        return 3;
    }

    @Override
    public int get(int index) {
        return switch (index) {
            case 0 -> {
                if (currentTime == NO_SPACE) {
                    yield NO_SPACE;
                }
                yield requiredTime > 0 ? (int) Math.min(SYNC_SCALE, (long) currentTime * SYNC_SCALE / requiredTime) : 0;
            }
            case 1 -> requiredTime > 0 ? SYNC_SCALE : 0;
            case 2 -> getRequiredTemp();
            default -> 0;
        };
    }

    /** 仅在客户端由GUI同步调用,数值均为归一化后的比例 */
    @Override
    public void set(int index, int value) {
        switch (index) {
            case 0 -> {
                normalizeProgress();
                currentTime = value;
            }
            case 1 -> {
                normalizeProgress();
                requiredTime = value;
            }
            default -> {}
        }
    }
}

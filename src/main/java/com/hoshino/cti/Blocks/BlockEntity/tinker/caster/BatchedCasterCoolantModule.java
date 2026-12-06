package com.hoshino.cti.Blocks.BlockEntity.tinker.caster;

import com.hoshino.cti.recipe.CasterCoolantRecipe;
import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 铸造炉的冷却剂模块,替代熔炉的燃料模块
 * 冷却剂存放在结构内的硅碳储罐中,由 {@link CasterCoolantRecipe} 定义冷却速度倍率、消耗量与持续时间
 */
public class BatchedCasterCoolantModule implements ContainerData {
    private static final String TAG_COOLANT = "coolant";
    private static final String TAG_QUALITY = "coolant_quality";
    private static final String TAG_SPEED = "coolant_speed";
    private static final String TAG_LAST_TANK = "coolant_tank";
    /** GUI同步时剩余冷却时间的归一化精度 */
    private static final int SYNC_SCALE = 1000;

    private final BatchedCasterControllerBlockEntity parent;

    /** 剩余冷却持续时间 */
    @Getter
    private int coolant = 0;
    /** 上一次消耗冷却剂提供的持续时间,用于显示剩余比例 */
    @Getter
    private int coolantQuality = 0;
    /** 当前冷却剂的冷却速度倍率 */
    @Getter
    private float speed = 0f;
    /** 上一次提供冷却剂的储罐(相对控制器的偏移),null表示尚未消耗过 */
    @Nullable
    private BlockPos lastTank = null;

    /* 仅客户端:GUI同步得到的显示数据 */
    private int clientCoolantRatio = 0;
    private int clientCoolingMultiplier = 100;

    public BatchedCasterCoolantModule(BatchedCasterControllerBlockEntity parent) {
        this.parent = parent;
    }

    /** 是否处于冷却状态 */
    public boolean isCooling() {
        return coolant > 0;
    }

    /** 消耗冷却持续时间 */
    public void decrease(int amount) {
        if (coolant > 0) {
            coolant = Math.max(0, coolant - amount);
            if (coolant == 0) {
                speed = 0f;
            }
            parent.setChangedFast();
        }
    }

    /** 结构变化时清除储罐缓存 */
    public void clearTankCache() {
        lastTank = null;
    }

    /**
     * 尝试从结构内的储罐中消耗一份冷却剂,进入冷却状态
     * @param tanks  结构内储罐的位置
     * @return  是否成功消耗
     */
    public boolean tryConsume(List<BlockPos> tanks) {
        Level level = parent.getLevel();
        if (level == null || tanks.isEmpty()) {
            return false;
        }
        // 优先尝试上次使用的储罐
        if (lastTank != null) {
            BlockPos pos = parent.getBlockPos().offset(lastTank);
            if (tanks.contains(pos) && tryConsume(level, pos)) {
                return true;
            }
        }
        for (BlockPos pos : tanks) {
            if (tryConsume(level, pos)) {
                lastTank = pos.subtract(parent.getBlockPos());
                return true;
            }
        }
        return false;
    }

    private boolean tryConsume(Level level, BlockPos pos) {
        if (!level.isLoaded(pos)) {
            return false;
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null) {
            return false;
        }
        return be.getCapability(ForgeCapabilities.FLUID_HANDLER).map(handler -> tryConsume(level, handler)).orElse(false);
    }

    private boolean tryConsume(Level level, IFluidHandler handler) {
        FluidStack fluid = handler.getFluidInTank(0);
        if (fluid.isEmpty()) {
            return false;
        }
        CasterCoolantRecipe recipe = CasterCoolantRecipe.find(level, fluid.getFluid());
        if (recipe == null) {
            return false;
        }
        int amount = recipe.getAmount(fluid.getFluid());
        if (amount <= 0 || fluid.getAmount() < amount) {
            return false;
        }
        FluidStack drained = handler.drain(new FluidStack(fluid, amount), FluidAction.SIMULATE);
        if (drained.getAmount() != amount) {
            return false;
        }
        handler.drain(new FluidStack(fluid, amount), FluidAction.EXECUTE);
        coolant += recipe.getDuration();
        coolantQuality = recipe.getDuration();
        speed = recipe.getSpeed();
        parent.setChangedFast();
        return true;
    }

    /** 上次提供冷却剂的储罐世界坐标,未消耗过时返回null */
    @Nullable
    public BlockPos getLastTankPos() {
        return lastTank == null ? null : parent.getBlockPos().offset(lastTank);
    }

    /* NBT */

    public void writeToTag(CompoundTag nbt) {
        nbt.putInt(TAG_COOLANT, coolant);
        nbt.putInt(TAG_QUALITY, coolantQuality);
        nbt.putFloat(TAG_SPEED, speed);
        if (lastTank != null) {
            nbt.put(TAG_LAST_TANK, NbtUtils.writeBlockPos(lastTank));
        }
    }

    public void readFromTag(CompoundTag nbt) {
        // 客户端的更新包不包含冷却剂数据(由GUI同步),此时保留现有数据
        if (!nbt.contains(TAG_COOLANT, Tag.TAG_ANY_NUMERIC)) {
            return;
        }
        coolant = nbt.getInt(TAG_COOLANT);
        coolantQuality = nbt.getInt(TAG_QUALITY);
        speed = nbt.getFloat(TAG_SPEED);
        lastTank = nbt.contains(TAG_LAST_TANK, Tag.TAG_COMPOUND) ? NbtUtils.readBlockPos(nbt.getCompound(TAG_LAST_TANK)) : null;
    }

    /* GUI同步 */
    private static final int COOLANT_RATIO = 0;
    private static final int SPEED = 1;
    private static final int MULTIPLIER = 2;
    private static final int HAS_TANK = 3;
    private static final int TANK_X = 4;
    private static final int TANK_Y = 5;
    private static final int TANK_Z = 6;

    @Override
    public int getCount() {
        return 7;
    }

    @Override
    public int get(int index) {
        return switch (index) {
            case COOLANT_RATIO -> coolant <= 0 ? 0 : (coolantQuality <= 0 ? SYNC_SCALE : (int) Math.min(SYNC_SCALE, Math.max(1L, (long) coolant * SYNC_SCALE / coolantQuality)));
            case SPEED -> Math.round(speed * 100f);
            case MULTIPLIER -> Math.round(parent.getCoolingMultiplier() * 100f);
            case HAS_TANK -> lastTank != null ? 1 : 0;
            case TANK_X -> lastTank != null ? lastTank.getX() : 0;
            case TANK_Y -> lastTank != null ? lastTank.getY() : 0;
            case TANK_Z -> lastTank != null ? lastTank.getZ() : 0;
            default -> 0;
        };
    }

    @Override
    public void set(int index, int value) {
        switch (index) {
            case COOLANT_RATIO -> {
                clientCoolantRatio = value;
                // 客户端只关心是否处于冷却状态
                coolant = value;
                coolantQuality = SYNC_SCALE;
            }
            case SPEED -> speed = value / 100f;
            case MULTIPLIER -> clientCoolingMultiplier = value;
            case HAS_TANK -> {
                if (value == 0) {
                    lastTank = null;
                } else if (lastTank == null) {
                    lastTank = BlockPos.ZERO;
                }
            }
            case TANK_X -> { if (lastTank != null) lastTank = new BlockPos(value, lastTank.getY(), lastTank.getZ()); }
            case TANK_Y -> { if (lastTank != null) lastTank = new BlockPos(lastTank.getX(), value, lastTank.getZ()); }
            case TANK_Z -> { if (lastTank != null) lastTank = new BlockPos(lastTank.getX(), lastTank.getY(), value); }
            default -> {}
        }
    }

    /** 客户端:剩余冷却时间比例(0~1) */
    public float getClientCoolantRatio() {
        return clientCoolantRatio / (float) SYNC_SCALE;
    }

    /** 客户端:GUI同步的结构冷却速度倍率 */
    public float getClientCoolingMultiplier() {
        return clientCoolingMultiplier / 100f;
    }
}

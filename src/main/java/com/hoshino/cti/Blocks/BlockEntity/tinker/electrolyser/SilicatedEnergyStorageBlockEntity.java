package com.hoshino.cti.Blocks.BlockEntity.tinker.electrolyser;

import com.hoshino.cti.register.CtiBlockEntityType;
import com.hoshino.cti.util.ctiEnergyStore;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import org.jetbrains.annotations.NotNull;
import slimeknights.tconstruct.smeltery.block.entity.component.SmelteryComponentBlockEntity;

import javax.annotation.Nullable;

/**
 * 硅碳电池:存储ForgeEnergy(容量1M FE),作为电解炉结构的组成部分为控制器供能
 * (控制器通过结构位置列表绑定电池,绑定方式同普通匠魂炉的燃料储罐)
 */
public class SilicatedEnergyStorageBlockEntity extends SmelteryComponentBlockEntity {
    /** 容量1M FE */
    public static final int CAPACITY = 1_000_000;

    private final ctiEnergyStore energyStorage;
    private final LazyOptional<IEnergyStorage> holder;

    public SilicatedEnergyStorageBlockEntity(BlockPos pos, BlockState state) {
        this(CtiBlockEntityType.SILICATED_ENERGY_STORAGE.get(), pos, state, CAPACITY);
    }

    protected SilicatedEnergyStorageBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int capacity) {
        super(type, pos, state);
        this.energyStorage = new ctiEnergyStore(capacity, capacity, 0) {
            @Override
            public void onEnergyChange() {
                setChangedFast();
            }
        };
        this.holder = LazyOptional.of(() -> energyStorage);
    }

    public int getEnergyStored() {
        return energyStorage.getEnergy();
    }

    public int getMaxEnergyStored() {
        return energyStorage.getMaxEnergyStored();
    }

    /**
     * 由控制器内部调用:从电池中抽取能量(不经过外部传输限制)
     */
    public int drainEnergy(int amount, boolean simulate) {
        int drained = Math.min(amount, energyStorage.getEnergy());
        if (!simulate && drained > 0) {
            energyStorage.setEnergy(energyStorage.getEnergy() - drained);
            setChangedFast();
        }
        return drained;
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction facing) {
        if (capability == ForgeCapabilities.ENERGY) {
            return holder.cast();
        }
        return super.getCapability(capability, facing);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        holder.invalidate();
    }

    @Override
    public void load(CompoundTag nbt) {
        super.load(nbt);
        energyStorage.readFromNbt(nbt);
    }

    @Override
    public void saveAdditional(CompoundTag nbt) {
        super.saveAdditional(nbt);
        energyStorage.writeToNbt(nbt);
    }
}

package com.hoshino.cti.Blocks.BlockEntity;

import com.hoshino.cti.register.CtiBlock;
import com.hoshino.cti.register.CtiBlockEntityType;
import com.hoshino.cti.util.ctiEnergyStore;
import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * 钴酸锂电池:自带100kFE的FE存储,每tick当FE存储不满时尝试将其填满
 * (以1kFE为单位产生,没有1kFE可用空间就不产生),每产生1kFE积累1点损耗,
 * 损耗达到{@link #getMaxWear()}后由方块转变为用尽的钴酸锂电池
 */
public class LiCoBatteryBlockEntity extends BlockEntity {
    /** FE存储容量 100kFE */
    public static final int CAPACITY = 250000;
    /** 损耗上限,达到后转变为用尽的钴酸锂电池 */
    @Getter
    public int maxWear = 600000;
    /** 每积累1损耗所需的发电量 1kFE */
    @Getter
    public int fePerWear = 1000;
    /** 损耗数据在物品NBT与方块实体NBT中的键 */
    public static final String TAG_WEAR = "wear";

    private final ctiEnergyStore energyStorage;
    private final LazyOptional<IEnergyStorage> holder;
    @Getter
    private int wear;
    public LiCoBatteryBlockEntity(BlockEntityType<?> type,BlockPos pos, BlockState state,int capacity){
        super(type,pos,state);
        this.energyStorage = new ctiEnergyStore(capacity, 0, capacity) {
            @Override
            public void onEnergyChange() {
                setChanged();
            }

            @Override
            public boolean canReceive() {
                return false;
            }
        };
        this.holder = LazyOptional.of(() -> energyStorage);
    }

    public LiCoBatteryBlockEntity(BlockPos pos, BlockState state) {
        this(CtiBlockEntityType.LI_CO_BATTERY.get(), pos, state,CAPACITY);
    }

    public void setWear(int wear) {
        this.wear = Math.min(wear, getMaxWear());
        setChanged();
    }

    public int getEnergyStored() {
        return energyStorage.getEnergy();
    }

    public BlockState getUsedState(){
        return CtiBlock.LI_CO_BATTERY_USED.get().defaultBlockState();
    }

    public static void tick(Level level, BlockPos pos, BlockState state, LiCoBatteryBlockEntity entity) {
        if (level.isClientSide) {
            return;
        }
        int space = CAPACITY - entity.energyStorage.getEnergy();
        // 没有1kFE可用空间就不产生也不损耗
        if (space >= entity.getFePerWear()) {
            int generated = space / entity.getFePerWear() * entity.getFePerWear();
            entity.energyStorage.setEnergy(entity.energyStorage.getEnergy() + generated);
            entity.wear += generated / entity.getFePerWear();
            if (entity.wear >= entity.getMaxWear()) {
                entity.wear = entity.getMaxWear();
                // 损耗积累满后转变为用尽的钴酸锂电池(无方块实体)
                level.setBlock(pos, entity.getUsedState(), Block.UPDATE_ALL);
                return;
            }
            entity.setChanged();
        }
        // 自动向周围持有FE能力的设备输出能量
        entity.pushEnergy(level);
    }

    private void pushEnergy(Level level) {
        for (Direction direction : Direction.values()) {
            int energy = energyStorage.getEnergy();
            if (energy <= 0) {
                break;
            }
            BlockEntity neighbor = level.getBlockEntity(getBlockPos().relative(direction));
            if (neighbor == null) {
                continue;
            }
            neighbor.getCapability(ForgeCapabilities.ENERGY, direction.getOpposite()).ifPresent(storage -> {
                int amount = Math.min(storage.receiveEnergy(energy, true), energyStorage.extractEnergy(energy, true));
                if (amount > 0) {
                    storage.receiveEnergy(amount, false);
                    energyStorage.extractEnergy(amount, false);
                }
            });
        }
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
        this.wear = Math.min(nbt.getInt(TAG_WEAR), getMaxWear());
    }

    @Override
    public void saveAdditional(CompoundTag nbt) {
        super.saveAdditional(nbt);
        energyStorage.writeToNbt(nbt);
        nbt.putInt(TAG_WEAR, this.wear);
    }
}

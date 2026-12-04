package com.hoshino.cti.Blocks.BlockEntity.tinker;

import com.hoshino.cti.register.CtiBlockEntityType;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import slimeknights.tconstruct.smeltery.block.entity.component.DrainBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.tank.ISmelteryTankHandler;
import slimeknights.tconstruct.smeltery.block.entity.tank.SmelteryTank;

import javax.annotation.Nonnull;

/**
 * 约束硅碳排液孔的方块实体。
 * 在普通排液孔的流体代理基础上额外存储一个阈值(threshold,单位mB),
 * 对外暴露的流体容量为 min(阈值, 炉子最大容量), 从而限制通过该孔存入炉内的流体总量。
 */
public class ConstrainedDrainBlockEntity extends DrainBlockEntity {
    private static final String TAG_THRESHOLD = "threshold";
    /** 默认不限制(等价于普通排液孔) */
    public static final int DEFAULT_THRESHOLD = Integer.MAX_VALUE;

    private int threshold = DEFAULT_THRESHOLD;

    public ConstrainedDrainBlockEntity(BlockPos pos, BlockState state) {
        this(CtiBlockEntityType.CONSTRAINED_SILICATED_DRAIN.get(), pos, state);
    }

    protected ConstrainedDrainBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public int getThreshold() {
        return threshold;
    }

    /**
     * 设置阈值并同步到客户端
     */
    public void setThreshold(int threshold) {
        if (this.threshold == threshold) {
            return;
        }
        this.threshold = threshold;
        setChangedFast();
        if (level != null && !level.isClientSide()) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, net.minecraft.world.level.block.Block.UPDATE_CLIENTS | net.minecraft.world.level.block.Block.UPDATE_KNOWN_SHAPE | net.minecraft.world.level.block.Block.UPDATE_SUPPRESS_DROPS);
        }
    }

    @Override
    protected LazyOptional<IFluidHandler> getCapability(BlockEntity parent) {
        // 与父类相同,但不直接透传控制器的流体能力,而是包上一层容量约束
        if (parent instanceof ISmelteryTankHandler handler) {
            LazyOptional<IFluidHandler> capability = handler.getFluidCapability();
            if (capability.isPresent()) {
                capability.addListener(listener);
                return LazyOptional.of(() -> new ConstrainedFluidHandler(capability.orElse(emptyInstance)));
            }
        }
        return LazyOptional.empty();
    }

    @Override
    protected void saveSynced(CompoundTag tags) {
        super.saveSynced(tags);
        tags.putInt(TAG_THRESHOLD, threshold);
    }

    @Override
    public void load(CompoundTag tags) {
        super.load(tags);
        if (tags.contains(TAG_THRESHOLD)) {
            threshold = tags.getInt(TAG_THRESHOLD);
        }
    }

    /**
     * 流体能力包装:容量读取与注入均被约束为 min(阈值, 炉子真实容量), 抽取不受影响
     */
    private class ConstrainedFluidHandler implements IFluidHandler {
        private final IFluidHandler delegate;

        private ConstrainedFluidHandler(IFluidHandler delegate) {
            this.delegate = delegate;
        }

        /** 炉内当前流体总量 */
        private int contained() {
            if (delegate instanceof SmelteryTank<?> tank)
                return tank.getContained();
            int total = 0;
            int tanks = delegate.getTanks();
            for (int i = 0; i < tanks; i++) {
                total += delegate.getFluidInTank(i).getAmount();
            }
            return total;
        }

        /** 炉子真实剩余空间 */
        private int remaining() {
            if (delegate instanceof SmelteryTank<?> tank)
                return tank.getRemainingSpace();
            int tanks = delegate.getTanks();
            if (tanks <= 0) {
                return 0;
            }
            int last = tanks - 1;
            int capacity = delegate.getTankCapacity(last);
            if (capacity <= 0) {
                return 0;
            }
            return Math.max(0, capacity - delegate.getFluidInTank(last).getAmount());
        }

        /** 约束后的剩余空间: min(阈值, 炉子最大容量) - 当前流体量 */
        private int effectiveRemaining() {
            int limit = Math.min(getThreshold(), remaining());
            return Math.max(0, limit);
        }

        @Override
        public int getTanks() {
            return delegate.getTanks();
        }

        @Nonnull
        @Override
        public FluidStack getFluidInTank(int tank) {
            return delegate.getFluidInTank(tank);
        }

        @Override
        public int getTankCapacity(int tank) {
            return delegate.getTankCapacity(tank);
        }

        @Override
        public boolean isFluidValid(int tank, @Nonnull FluidStack stack) {
            return delegate.isFluidValid(tank, stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (resource.isEmpty()) {
                return 0;
            }
            int usable = Math.min(resource.getAmount(), effectiveRemaining());
            for (int i=0;i<delegate.getTanks();i++){
                var fluid = delegate.getFluidInTank(i);
                if (fluid.isFluidEqual(resource)){
                    usable = Math.min(usable,getThreshold()-fluid.getAmount());
                    break;
                }
            }

            if (usable <= 0) {
                return 0;
            }
            return delegate.fill(new FluidStack(resource, usable), action);
        }

        @Nonnull
        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return delegate.drain(maxDrain, action);
        }

        @Nonnull
        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return delegate.drain(resource, action);
        }
    }
}

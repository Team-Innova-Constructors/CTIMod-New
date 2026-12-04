package com.hoshino.cti.Blocks.BlockEntity;

import com.hoshino.cti.netwrok.CtiPacketHandler;
import com.hoshino.cti.netwrok.packet.PMachineEnergySync;
import com.hoshino.cti.netwrok.packet.PMachineFluidSync;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.items.ItemStackHandler;

public abstract class GeneralMachineEntity extends BlockEntity {

    public GeneralMachineEntity(BlockEntityType<?> p_155228_, BlockPos p_155229_, BlockState p_155230_) {
        super(p_155228_, p_155229_, p_155230_);
    }

    public abstract ItemStackHandler getItemHandler();

    private int CurrentEnergy = 0;
    private FluidStack Fluidstack = FluidStack.EMPTY;
    private int lastSyncedEnergy = Integer.MIN_VALUE;
    private FluidStack lastSyncedFluid = FluidStack.EMPTY;
    private long lastEnergySyncTick = -100L;
    private long lastFluidSyncTick = -100L;


    public void setEnergy(int Amount) {
        this.CurrentEnergy = Amount;
    }

    public int getCurrentEnergy() {
        return this.CurrentEnergy;
    }

    public void setFluidDis(FluidStack stack1) {
        this.Fluidstack = stack1;
    }

    public FluidStack getFluidDis() {
        return this.Fluidstack;
    }

    public void syncEnergyIfNeeded(ServerLevel serverLevel, int energy) {
        long now = serverLevel.getGameTime();
        if (energy != this.lastSyncedEnergy && (now - this.lastEnergySyncTick >= 5 || energy == 0)) {
            this.lastSyncedEnergy = energy;
            this.lastEnergySyncTick = now;
            CtiPacketHandler.sendToChunk(new PMachineEnergySync(energy, this.worldPosition, serverLevel.dimension()), serverLevel.getChunkAt(this.worldPosition));
        }
    }

    public void syncFluidIfNeeded(ServerLevel serverLevel, FluidStack fluid) {
        long now = serverLevel.getGameTime();
        if (!fluid.isFluidStackIdentical(this.lastSyncedFluid) && (now - this.lastFluidSyncTick >= 5 || fluid.isEmpty())) {
            this.lastSyncedFluid = fluid.copy();
            this.lastFluidSyncTick = now;
            CtiPacketHandler.sendToChunk(new PMachineFluidSync(this.lastSyncedFluid, this.worldPosition, serverLevel.dimension()), serverLevel.getChunkAt(this.worldPosition));
        }
    }
}

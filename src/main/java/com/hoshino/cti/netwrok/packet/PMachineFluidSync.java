package com.hoshino.cti.netwrok.packet;

import com.hoshino.cti.client.ClientPacketHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class PMachineFluidSync {
    private final FluidStack stack;
    private final BlockPos blockPos;
    @Nullable
    private final ResourceKey<Level> dimension;

    public PMachineFluidSync(FluidStack stack, BlockPos blockPos) {
        this(stack, blockPos, null);
    }

    public PMachineFluidSync(FluidStack stack, BlockPos blockPos, @Nullable ResourceKey<Level> dimension) {
        this.stack = stack;
        this.blockPos = blockPos;
        this.dimension = dimension;
    }

    public PMachineFluidSync(FriendlyByteBuf buf) {
        this.stack = buf.readFluidStack();
        this.blockPos = buf.readBlockPos();
        this.dimension = buf.readBoolean() ? buf.readResourceKey(Registry.DIMENSION_REGISTRY) : null;
    }

    public void toByte(FriendlyByteBuf buf) {
        buf.writeFluidStack(this.stack);
        buf.writeBlockPos(this.blockPos);
        buf.writeBoolean(this.dimension != null);
        if (this.dimension != null) {
            buf.writeResourceKey(this.dimension);
        }
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandler.handleMachineFluid(stack, blockPos, dimension)));
        return true;
    }
}

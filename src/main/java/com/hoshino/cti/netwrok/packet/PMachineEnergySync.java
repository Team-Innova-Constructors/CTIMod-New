package com.hoshino.cti.netwrok.packet;

import com.hoshino.cti.client.ClientPacketHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class PMachineEnergySync {
    private final int energyStorage;
    private final BlockPos blockPos;
    @Nullable
    private final ResourceKey<Level> dimension;

    public PMachineEnergySync(int amount, BlockPos blockPos) {
        this(amount, blockPos, null);
    }

    public PMachineEnergySync(int amount, BlockPos blockPos, @Nullable ResourceKey<Level> dimension) {
        this.energyStorage = amount;
        this.blockPos = blockPos;
        this.dimension = dimension;
    }

    public PMachineEnergySync(FriendlyByteBuf buf) {
        this.energyStorage = buf.readInt();
        this.blockPos = buf.readBlockPos();
        this.dimension = buf.readBoolean() ? buf.readResourceKey(Registry.DIMENSION_REGISTRY) : null;
    }

    public void toByte(FriendlyByteBuf buf) {
        buf.writeInt(this.energyStorage);
        buf.writeBlockPos(this.blockPos);
        buf.writeBoolean(this.dimension != null);
        if (this.dimension != null) {
            buf.writeResourceKey(this.dimension);
        }
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandler.handleMachineEnergy(energyStorage, blockPos, dimension)));
        return true;
    }
}

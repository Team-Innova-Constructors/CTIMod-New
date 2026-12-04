package com.hoshino.cti.netwrok.packet;

import com.hoshino.cti.api.interfaces.IMachineAirHandlerProvider;
import com.hoshino.cti.client.ClientPacketHandler;
import com.hoshino.cti.netwrok.CtiPacketHandler;
import me.desht.pneumaticcraft.api.tileentity.IAirHandlerMachine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.function.Supplier;

public class PAirHandlerSyncS2C {
    public final CompoundTag airHandlerNbt;
    public final BlockPos blockPos;
    public final ResourceKey<Level> dimension;

    public PAirHandlerSyncS2C(IAirHandlerMachine airHandler, BlockPos blockPos, ResourceKey<Level> dimension) {
        this.airHandlerNbt = airHandler.serializeNBT();
        this.blockPos = blockPos;
        this.dimension = dimension;
    }

    public PAirHandlerSyncS2C(FriendlyByteBuf buf) {
        this.airHandlerNbt = buf.readNbt();
        this.blockPos = buf.readBlockPos();
        this.dimension = buf.readResourceKey(Registry.DIMENSION_REGISTRY);
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeNbt(airHandlerNbt);
        buf.writeBlockPos(blockPos);
        buf.writeResourceKey(dimension);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context ctx = supplier.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                ClientPacketHandler.handleAirHandlerSync(this.airHandlerNbt, this.blockPos, this.dimension)));
        ctx.setPacketHandled(true);
    }

    public static void syncAirToClient(BlockEntity blockEntity) {
        if (blockEntity instanceof IMachineAirHandlerProvider provider && blockEntity.getLevel() instanceof ServerLevel serverLevel) {
            LevelChunk chunk = serverLevel.getChunkAt(blockEntity.getBlockPos());
            CtiPacketHandler.INSTANCE.send(PacketDistributor.TRACKING_CHUNK.with(() -> chunk),
                    new PAirHandlerSyncS2C(provider.getAirHandler(), blockEntity.getBlockPos(), serverLevel.dimension()));
        }
    }
}

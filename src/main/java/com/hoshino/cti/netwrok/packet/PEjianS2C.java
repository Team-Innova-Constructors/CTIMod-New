package com.hoshino.cti.netwrok.packet;

import com.hoshino.cti.client.ClientPacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;


public class PEjianS2C {

    private final UUID playerId;
    private final boolean active;
    private final int duration;

    public PEjianS2C(UUID playerId, boolean active, int duration) {
        this.playerId = playerId;
        this.active = active;
        this.duration = duration;
    }

    public PEjianS2C(FriendlyByteBuf buf) {
        this(buf.readUUID(), buf.readBoolean(), buf.readVarInt());
    }

    public void toByte(FriendlyByteBuf buf) {
        buf.writeUUID(this.playerId);
        buf.writeBoolean(this.active);
        buf.writeVarInt(this.duration);
    }

    public boolean handle(Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                ClientPacketHandler.handleEjian(this.playerId, this.active, this.duration)));
        ctx.setPacketHandled(true);
        return true;
    }
}

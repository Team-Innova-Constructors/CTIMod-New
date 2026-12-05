package com.hoshino.cti.netwrok.packet;

import com.hoshino.cti.client.ClientPacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;


public class PHealthSyncS2C {

    private final UUID playerId;
    private final float health;

    public PHealthSyncS2C(UUID playerId, float health) {
        this.playerId = playerId;
        this.health = health;
    }

    public PHealthSyncS2C(FriendlyByteBuf buf) {
        this(buf.readUUID(), buf.readFloat());
    }

    public void toByte(FriendlyByteBuf buf) {
        buf.writeUUID(this.playerId);
        buf.writeFloat(this.health);
    }

    public boolean handle(Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                ClientPacketHandler.handleHealthSync(this.playerId, this.health)));
        ctx.setPacketHandled(true);
        return true;
    }
}

package com.hoshino.cti.netwrok.Sync;

import com.hoshino.cti.netwrok.CtiPacketHandler;
import com.hoshino.cti.netwrok.packet.PHealthSyncS2C;
import net.minecraft.server.level.ServerPlayer;

public final class HealthSync {

    private HealthSync() {
    }

    public static void setHealth(ServerPlayer player, float health) {
        player.setHealth(health);
        sync(player);
    }

    public static void sync(ServerPlayer player) {
        CtiPacketHandler.sendToPlayer(new PHealthSyncS2C(player.getUUID(), player.getHealth()), player);
    }
}

package com.hoshino.cti.client.cache;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;


public final class PlayerHealthClient {

    private PlayerHealthClient() {
    }


    public static void setHealth(UUID playerId, float health) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        Player player = mc.level.getPlayerByUUID(playerId);
        if (player == null) {
            return;
        }
        player.setHealth(health);
    }
}

package com.hoshino.cti.content.environmentSystem;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class EnvironmentalHooks {
    private EnvironmentalHooks() {}

    public static void beforeTick(LivingEntity entity) {
        if (entity.level.isClientSide || (entity.level.getGameTime() + entity.getId()) % 10 != 0) return;
        if (entity instanceof Player player && (player.isCreative() || player.isSpectator())) return;
        EnvironmentalHandler.livingTick(entity);
    }

    public static void afterTick(LivingEntity entity) {
        if (!entity.level.isClientSide && entity instanceof Player && EnvironmentalHandler.getFrozenResistance(entity) > 0.5f) {
            entity.setIsInPowderSnow(false);
            if (entity.getTicksFrozen() > 0) entity.setTicksFrozen(0);
        }
    }
}

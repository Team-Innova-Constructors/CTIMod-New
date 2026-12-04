package com.hoshino.cti.content.entityTicker.tickers;

import com.hoshino.cti.content.entityTicker.EntityTicker;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;

public class Oracle extends EntityTicker {
    public Oracle(){
        super(MobEffectCategory.HARMFUL);
    }
    @Override
    public boolean tick(int duration, int level, Entity entity) {
        if (entity instanceof LivingEntity living && !living.level.isClientSide) {
            for (MobEffect effect : List.copyOf(living.getActiveEffectsMap().keySet())) {
                if (effect.getCategory() == MobEffectCategory.BENEFICIAL) {
                    living.removeEffect(effect);
                }
            }
        }
        return true;
    }
}

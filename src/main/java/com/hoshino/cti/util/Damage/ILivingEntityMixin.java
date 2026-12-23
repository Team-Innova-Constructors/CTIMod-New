package com.hoshino.cti.util.Damage;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/** 仅保留旧的死亡处理入口。 */
public interface ILivingEntityMixin {
    default void cti$strictDie(DamageSource source, boolean bypassRespawn) {
        StrictDeathHandler.die((LivingEntity) this, source, bypassRespawn);
    }
}

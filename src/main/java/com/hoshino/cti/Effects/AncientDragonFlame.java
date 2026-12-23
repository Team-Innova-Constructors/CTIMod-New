package com.hoshino.cti.Effects;

import com.hoshino.cti.util.Damage.DamageSourceUtil;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class AncientDragonFlame extends StaticMobEffect {
    public AncientDragonFlame() {
        super(MobEffectCategory.BENEFICIAL, 0xff6f08);
    }

    @Override
    public void applyEffectTick(LivingEntity living, int amplifier) {
        if (!living.level.isClientSide && living.tickCount % 20 == 0) {
            DamageSourceUtil.hurtWithDamageLevel(living, DamageSource.indirectMobAttack(living, living), living.getMaxHealth() * 0.03f, 5);
        }
    }
}

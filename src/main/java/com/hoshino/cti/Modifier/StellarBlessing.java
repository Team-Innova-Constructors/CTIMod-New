package com.hoshino.cti.Modifier;

import cofh.core.init.CoreMobEffects;
import com.c2h6s.etshtinker.Modifiers.modifiers.EtSTBaseModifier;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import static com.c2h6s.etshtinker.etshtinker.EtSHrnd;

public class StellarBlessing extends EtSTBaseModifier {
    private static final ThreadLocal<Float> CACHED_DAMAGE = ThreadLocal.withInitial(() -> 0f);

    // EtSTBaseModifier#failedMeleeHit 默认转调 postMeleeHit：主攻击因无敌帧失败时本词条仍会清零无敌帧追加两段伤害，
    // 狂点即可绕过无敌帧。这里只清理缓存，不触发追加伤害
    @Override
    public void failedMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageAttempted) {
        CACHED_DAMAGE.remove();
    }

    @Override
    public void postMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damage) {
        try {
            if (context.getAttacker().level.isClientSide) return;
            if (CACHED_DAMAGE.get() > 0 && damage > 0) {
                Entity entity = context.getTarget();
                LivingEntity attacker = context.getAttacker();
                if (entity instanceof LivingEntity living) {
                    if (living.isOnFire()) {
                        living.invulnerableTime = 0;
                        living.hurt(DamageSource.explosion(attacker), damage);
                        living.invulnerableTime = 0;
                        living.hurt(DamageSource.FREEZE, damage);
                        living.setSecondsOnFire(0);
                        living.forceAddEffect(new MobEffectInstance(CoreMobEffects.CHILLED.get(), 255, 255, false, false), attacker);
                    } else if (living.hasEffect(CoreMobEffects.CHILLED.get()) || living.isInPowderSnow) {
                        living.invulnerableTime = 0;
                        living.hurt(DamageSource.explosion(attacker), damage);
                        living.invulnerableTime = 0;
                        living.hurt(DamageSource.LAVA, damage);
                        living.setIsInPowderSnow(false);
                        living.setSecondsOnFire(255);
                    } else switch (EtSHrnd().nextInt(2)) {
                        case 0 -> {
                            living.invulnerableTime = 0;
                            living.hurt(DamageSource.explosion(attacker), damage);
                            living.invulnerableTime = 0;
                            living.hurt(DamageSource.FREEZE, damage);
                            living.setSecondsOnFire(0);
                            living.forceAddEffect(new MobEffectInstance(CoreMobEffects.CHILLED.get(), 255, 255, false, false), attacker);
                        }
                        case 1 -> {
                            living.invulnerableTime = 0;
                            living.hurt(DamageSource.explosion(attacker), damage);
                            living.invulnerableTime = 0;
                            living.hurt(DamageSource.LAVA, damage);
                            living.setIsInPowderSnow(false);
                            living.setSecondsOnFire(255);
                        }
                    }
                }
            }
        } finally {
            CACHED_DAMAGE.remove();
        }
    }

    @Override
    public float beforeMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damage, float baseKnockback, float knockback) {
        if (!context.getAttacker().level.isClientSide) {
            CACHED_DAMAGE.set(damage);
        }
        return knockback;
    }
}

package com.hoshino.cti.Modifier;

import com.c2h6s.etshtinker.Modifiers.modifiers.EtSTBaseModifier;
import com.hoshino.cti.client.CtiParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.modules.combat.MeleeAttributeModule;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class IonApocalypse extends EtSTBaseModifier {
    @Override
    public int getPriority() {
        return Integer.MIN_VALUE;
    }

    @Override
    public boolean isNoLevels() {
        return true;
    }

    private static final ThreadLocal<Boolean> IN_AOE = ThreadLocal.withInitial(() -> false);

    @Override
    public float beforeMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damage, float baseKnockback, float knockback) {
        return knockback;
    }

    // EtSTBaseModifier#failedMeleeHit 默认转调 postMeleeHit，攻击失败时不应触发命中后效果
    @Override
    public void failedMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageAttempted) {
    }

    @Override
    public void postMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damage) {
        if (context.getTarget().level instanceof ServerLevel serverLevel && context.isFullyCharged()) {
            if (!IN_AOE.get()) {
                IN_AOE.set(true);
                try {
                    context.getTarget().level.getEntitiesOfClass(LivingEntity.class, new AABB(context.getTarget().blockPosition()).inflate(6), living -> living != context.getAttacker() && living.distanceTo(context.getTarget()) <= 4).forEach(living -> {
                        ToolAttackContext attackContext = new ToolAttackContext(context.getAttacker(), context.getPlayerAttacker(), context.getHand(), context.getSlotType(), living, living, context.isCritical(), context.getCooldown(), true);
                        tool.getModifierList().forEach(modifierEntry -> {
                            // 每个词条按 before -> 伤害 -> after 的顺序结算一次，并传入该词条自己的条目
                            // (此前传的是本词条的 modifier，其他词条拿到错误的等级与ID；且 afterMeleeHit 被多调用一次)
                            MeleeHitModifierHook hook = modifierEntry.getHook(ModifierHooks.MELEE_HIT);
                            hook.beforeMeleeHit(tool, modifierEntry, attackContext, damage, 0, 0);
                            living.invulnerableTime = 0;
                            living.hurt(DamageSource.mobAttack(context.getAttacker()), 0.1f * damage);
                            living.invulnerableTime = 0;
                            hook.afterMeleeHit(tool, modifierEntry, attackContext, damage);
                        });
                    });
                    serverLevel.sendParticles(CtiParticleType.ION.get(),
                            context.getTarget().getX(),
                            context.getTarget().getY() + context.getTarget().getBbHeight() / 2,
                            context.getTarget().getZ(),
                            30, 0, 0, 0, 0.75d);
                    serverLevel.sendParticles(CtiParticleType.IONIC_EXPLOSION.get(),
                            context.getTarget().getX(),
                            context.getTarget().getY() + context.getTarget().getBbHeight() / 2,
                            context.getTarget().getZ(),
                            1, 0, 0, 0, 0);
                } finally {
                    IN_AOE.remove();
                }
            }
        }
    }
}

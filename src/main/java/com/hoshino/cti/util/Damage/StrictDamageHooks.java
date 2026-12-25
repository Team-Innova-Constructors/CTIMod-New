package com.hoshino.cti.util.Damage;

import com.hoshino.cti.content.piercingDamage.IPiercingSource;
import com.hoshino.cti.mixin.LivingEntityAccessor;
import com.hoshino.cti.util.StrictDamageProcess;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.EntityDamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraftforge.common.ForgeHooks;


/** 6、7 级穿刺伤害共用的受伤流程。常规 Forge 增减伤事件只接收通知。 */
public final class StrictDamageHooks {
    private StrictDamageHooks() {}

    private static void applyDamage(LivingEntity living, DamageSource pDamageSource, float pDamageAmount, boolean unmitigated) {
        if (!unmitigated) {
            pDamageAmount = StrictDamageProcess.getStrictDamageForEntity(living, pDamageAmount, pDamageSource);
        }
        ForgeHooks.onLivingHurt(living, pDamageSource, pDamageAmount);
        ForgeHooks.onLivingDamage(living, pDamageSource, pDamageAmount);
        float f1 = living.getHealth();
        living.getCombatTracker().recordDamage(pDamageSource, f1, pDamageAmount);
        living.setHealth(f1 - pDamageAmount);
        living.gameEvent(GameEvent.ENTITY_DAMAGE);
    }

    public static boolean hurtPrepared(LivingEntity living, DamageSource pSource, float pAmount, boolean bypassRespawn) {
        LivingEntityAccessor accessor = (LivingEntityAccessor) living;
        boolean unmitigated = DamageSourceUtil.isUnmitigatedDamage(pSource);
        if (!unmitigated && pSource instanceof IPiercingSource piercing && DamageSourceUtil.isPiercingDamage(pSource)) {
            pAmount = piercing.adjustPiercingAmount(living, pAmount);
        }
        ForgeHooks.onLivingAttack(living, pSource, pAmount);

        if (living.level.isClientSide) {
            return false;
        } else if (living.isDeadOrDying()) {
            return false;
        } else {
            if (living.isSleeping() && !living.level.isClientSide) {
                living.stopSleeping();
            }

            accessor.setNoActionTime(0);
            float f = pAmount;
            boolean flag = false;
            living.animationSpeed = 1.5F;
            boolean flag1 = true;
            if (!unmitigated && living.invulnerableTime > 10) {
                if (pAmount <= accessor.getLastHurt()) {
                    return false;
                }

                applyDamage(living, pSource, pAmount - accessor.getLastHurt(), false);
                accessor.setLastHurt(pAmount);
                flag1 = false;
            } else {
                accessor.setLastHurt(pAmount);
                living.invulnerableTime = 20;
                applyDamage(living, pSource, pAmount, unmitigated);
                living.hurtDuration = 10;
                living.hurtTime = living.hurtDuration;
            }

            if (pSource.isDamageHelmet() && !living.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
                accessor.hurtHelmet(pSource, pAmount);
                if (!unmitigated) pAmount *= 0.75F;
            }

            living.hurtDir = 0.0F;
            Entity entity1 = pSource.getEntity();
            if (entity1 != null) {
                if (entity1 instanceof LivingEntity && !pSource.isNoAggro()) {
                    living.setLastHurtByMob((LivingEntity)entity1);
                }
                if (entity1 instanceof Player) {
                    accessor.setLastHurtByPlayerTime(100);
                    living.setLastHurtByPlayer((Player)entity1);
                } else if (entity1 instanceof TamableAnimal tamableEntity) {
                    if (tamableEntity.isTame()) {
                        accessor.setLastHurtByPlayerTime(100);
                        LivingEntity livingentity = tamableEntity.getOwner();
                        if (livingentity != null && livingentity.getType() == EntityType.PLAYER) {
                            living.setLastHurtByPlayer((Player)livingentity);
                        } else {
                            living.setLastHurtByPlayer(null);
                        }
                    }
                }
            }

            if (flag1) {
                if (pSource instanceof EntityDamageSource && ((EntityDamageSource)pSource).isThorns()) {
                    living.level.broadcastEntityEvent(living, (byte)33);
                } else {
                    byte b0;
                    if (pSource == DamageSource.DROWN) {
                        b0 = 36;
                    } else if (pSource.isFire()) {
                        b0 = 37;
                    } else if (pSource == DamageSource.SWEET_BERRY_BUSH) {
                        b0 = 44;
                    } else if (pSource == DamageSource.FREEZE) {
                        b0 = 57;
                    } else {
                        b0 = 2;
                    }

                    living.level.broadcastEntityEvent(living, b0);
                }

                if (pSource != DamageSource.DROWN) {
                    accessor.markHurt();
                }

                if (entity1 != null) {
                    double d1 = entity1.getX() - living.getX();

                    double d0;
                    for(d0 = entity1.getZ() - living.getZ(); d1 * d1 + d0 * d0 < 1.0E-4D; d0 = (Math.random() - Math.random()) * 0.01D) {
                        d1 = (Math.random() - Math.random()) * 0.01D;
                    }

                    living.hurtDir = (float)(Mth.atan2(d0, d1) * (double)(180F / (float)Math.PI) - (double)living.getYRot());
                    living.knockback(0.4F, d1, d0);
                } else {
                    living.hurtDir = (float)((int)(Math.random() * 2.0D) * 180);
                }
            }

            if (living.isDeadOrDying()) {
                SoundEvent soundevent = accessor.getDeathSound();
                if (flag1 && soundevent != null) {
                    living.playSound(soundevent, accessor.getSoundVolume(), living.getVoicePitch());
                }
                StrictDeathHandler.die(living, pSource, unmitigated || bypassRespawn);
            } else if (flag1) {
                accessor.playHurtSound(pSource);
            }

            accessor.setLastDamageSource(pSource);
            accessor.setLastDamageStamp(living.level.getGameTime());

            if (living instanceof ServerPlayer) {
                CriteriaTriggers.ENTITY_HURT_PLAYER.trigger((ServerPlayer)living, pSource, f, pAmount, flag);
            }

            if (entity1 instanceof ServerPlayer) {
                CriteriaTriggers.PLAYER_HURT_ENTITY.trigger((ServerPlayer)entity1, living, pSource, f, pAmount, flag);
            }

            return true;
        }
    }
}

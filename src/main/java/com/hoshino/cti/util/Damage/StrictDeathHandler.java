package com.hoshino.cti.util.Damage;

import com.hoshino.cti.mixin.LivingEntityAccessor;
import com.hoshino.cti.mixin.TIMixin.ServerPlayerAccessor;
import com.mojang.logging.LogUtils;
import java.util.Optional;
import net.mehvahdjukaar.dummmmmmy.common.TargetDummyEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatKillPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.scores.Score;
import net.minecraft.world.scores.Team;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.util.FakePlayer;
import org.slf4j.Logger;

/** 严格伤害的死亡结算，保留玩家网络同步、掉落与统计。 */
public final class StrictDeathHandler {
    private static final Logger LOGGER = LogUtils.getLogger();

    private StrictDeathHandler() {}

    public static void die(LivingEntity living, DamageSource pDamageSource, boolean bypassRespawn) {
        if (DamageImmunity.isAbsolute(living) || living instanceof TargetDummyEntity) return;
        LivingEntityAccessor accessor = (LivingEntityAccessor) living;
        if (living.isRemoved() || accessor.getDead()) {
            return;
        }
        bypassRespawn |= DamageSourceUtil.isUnmitigatedDamage(pDamageSource);
        DamageSource eventSource = DamageSourceUtil.forDeathEvent(pDamageSource, bypassRespawn);
        // These bosses build their chest in die() and disable normal loot. Their
        // super.die() posts LivingDeathEvent, so delegate before posting it here.
        if (living instanceof TwilightBossDeath
                && DamageSourceUtil.getDamageLevel(pDamageSource) == DamageSourceUtil.PIERCING_LEVEL) {
            living.die(eventSource);
            return;
        }
        if (ForgeHooks.onLivingDeath(living, eventSource) && !bypassRespawn) {
            return;
        }
        finishDeath(living, pDamageSource, bypassRespawn);
    }

    /** Only used after Forge has already dispatched the death event. */
    public static void finishDeath(LivingEntity living, DamageSource pDamageSource, boolean bypassRespawn) {
        LivingEntityAccessor accessor = (LivingEntityAccessor) living;
        if (living.isRemoved() || accessor.getDead()) return;
        // 绕过免死时，清除死亡监听器恢复的生命值，再继续死亡流程。
        if (bypassRespawn && living.getHealth() > 0) {
            living.setHealth(0);
        }
        if (living instanceof ServerPlayer player){
            accessor.setDead(true);
            ServerPlayerAccessor playerAccessor = (ServerPlayerAccessor) player;
            living.gameEvent(GameEvent.ENTITY_DIE);
            if (!(player instanceof FakePlayer)) {
                boolean flag = player.level.getGameRules().getBoolean(GameRules.RULE_SHOWDEATHMESSAGES);
                if (flag) {
                    Component component = player.getCombatTracker().getDeathMessage();
                    player.connection.send(new ClientboundPlayerCombatKillPacket(player.getCombatTracker(), component), PacketSendListener.exceptionallySend(() -> {
                        int i = 256;
                        String s = component.getString(256);
                        Component component1 = Component.translatable("death.attack.message_too_long", Component.literal(s).withStyle(ChatFormatting.YELLOW));
                        Component component2 = Component.translatable("death.attack.even_more_magic", player.getDisplayName()).withStyle((p_143420_) -> p_143420_.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, component1)));
                        return new ClientboundPlayerCombatKillPacket(player.getCombatTracker(), component2);
                    }));
                    Team team = player.getTeam();
                    if (team != null && team.getDeathMessageVisibility() != Team.Visibility.ALWAYS) {
                        if (team.getDeathMessageVisibility() == Team.Visibility.HIDE_FOR_OTHER_TEAMS) {
                            player.server.getPlayerList().broadcastSystemToTeam(player, component);
                        } else if (team.getDeathMessageVisibility() == Team.Visibility.HIDE_FOR_OWN_TEAM) {
                            player.server.getPlayerList().broadcastSystemToAllExceptTeam(player, component);
                        }
                    } else {
                        player.server.getPlayerList().broadcastSystemMessage(component, false);
                    }
                } else {
                    player.connection.send(new ClientboundPlayerCombatKillPacket(player.getCombatTracker(), CommonComponents.EMPTY));
                }
            }

            playerAccessor.removeEntitiesOnShoulder();
            if (player.level.getGameRules().getBoolean(GameRules.RULE_FORGIVE_DEAD_PLAYERS)) {
                playerAccessor.tellNeutralMobsThatIDied();
            }

            if (!player.isSpectator()) {
                accessor.dropAllDeathLoot(pDamageSource);
            }

            player.getScoreboard().forAllObjectives(ObjectiveCriteria.DEATH_COUNT, player.getScoreboardName(), Score::increment);
            LivingEntity livingentity = player.getKillCredit();
            if (livingentity != null) {
                player.awardStat(Stats.ENTITY_KILLED_BY.get(livingentity.getType()));
                livingentity.awardKillScore(player, accessor.getDeathScore(), pDamageSource);
                accessor.createWitherRose(livingentity);
            }

            player.level.broadcastEntityEvent(player, (byte)3);
            player.awardStat(Stats.DEATHS);
            player.resetStat(Stats.CUSTOM.get(Stats.TIME_SINCE_DEATH));
            player.resetStat(Stats.CUSTOM.get(Stats.TIME_SINCE_REST));
            player.clearFire();
            player.setTicksFrozen(0);
            player.setSharedFlagOnFire(false);
            player.getCombatTracker().recheckStatus();
            player.setLastDeathLocation(Optional.of(GlobalPos.of(player.level.dimension(), player.blockPosition())));
        }else {
            if (!bypassRespawn) living.setHealth(0);
            if (!living.isRemoved() && !accessor.getDead()) {
                Entity entity = pDamageSource.getEntity();
                LivingEntity livingentity = living.getKillCredit();
                if (accessor.getDeathScore() >= 0 && livingentity != null) {
                    livingentity.awardKillScore(living, accessor.getDeathScore(), pDamageSource);
                }

                if (living.isSleeping()) {
                    living.stopSleeping();
                }

                if (!living.level.isClientSide && living.hasCustomName()) {
                    LOGGER.info("Named entity {} died: {}", living, living.getCombatTracker().getDeathMessage().getString());
                }

                accessor.setDead(true);
                living.getCombatTracker().recheckStatus();
                if (living.level instanceof ServerLevel) {
                    if (entity == null || entity.wasKilled((ServerLevel) living.level, living)) {
                        living.gameEvent(GameEvent.ENTITY_DIE);
                        accessor.dropAllDeathLoot(pDamageSource);
                        accessor.createWitherRose(livingentity);
                    }

                    living.level.broadcastEntityEvent(living, (byte) 3);
                }

                living.setPose(Pose.DYING);
            }
            if (living instanceof Player player) {
                accessor.reapplyPosition();
                if (!player.isSpectator()) {
                    accessor.dropAllDeathLoot(pDamageSource);
                }

                if (pDamageSource != null) {
                    player.setDeltaMovement((double) (-Mth.cos((player.hurtDir + player.getYRot()) * ((float) Math.PI / 180F)) * 0.1F), (double) 0.1F, (double) (-Mth.sin((player.hurtDir + player.getYRot()) * ((float) Math.PI / 180F)) * 0.1F));
                } else {
                    player.setDeltaMovement(0.0D, 0.1D, 0.0D);
                }

                player.awardStat(Stats.DEATHS);
                player.resetStat(Stats.CUSTOM.get(Stats.TIME_SINCE_DEATH));
                player.resetStat(Stats.CUSTOM.get(Stats.TIME_SINCE_REST));
                player.clearFire();
                player.setSharedFlagOnFire(false);
                player.setLastDeathLocation(Optional.of(GlobalPos.of(player.level.dimension(), player.blockPosition())));
            }
        }
    }
}

package com.hoshino.cti.Event;

import com.hoshino.cti.Event.ModEvents.DamageSourcePrepareEvent;
import com.hoshino.cti.content.elementalSystem.ElementalDamageSource;
import com.hoshino.cti.content.elementalSystem.ElementalHandler;
import com.hoshino.cti.content.entityTicker.EntityTickerManager;
import com.hoshino.cti.library.modifier.OxygenS;
import com.hoshino.cti.mixin.EntityAccessor;
import com.hoshino.cti.register.CtiEffects;
import com.hoshino.cti.register.CtiEntityTickers;
import com.hoshino.cti.register.CtiModifiers;
import com.hoshino.cti.util.Damage.DamageSourceUtil;
import com.hoshino.cti.util.method.GetModifierLevel;
import earth.terrarium.ad_astra.common.util.OxygenUtils;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.EntityDamageSource;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import twilightforest.entity.boss.Hydra;

import java.util.List;

import static com.hoshino.cti.Cti.MOD_ID;

@Mod.EventBusSubscriber(modid = MOD_ID)
public class CommonLivingHurt {
    @SubscribeEvent(priority = EventPriority.NORMAL)
    public static void LivingEntityEffectHurt(LivingHurtEvent event) {
        var entity = event.getEntity();
        if (DamageSourceUtil.isPiercingDamage(event.getSource())) return;
        if (entity.getTags().contains("wick")) event.setAmount(event.getAmount() * 3.88F);
        if (event.getSource().getEntity() instanceof ServerPlayer player && player.hasEffect(CtiEffects.numerical_perception.get())) {
            event.setAmount(event.getAmount() * 2);
        }
        var rawData = ((EntityAccessor) entity).cti$getRawPersistentData();
        if (rawData != null && rawData.getBoolean("star_extra_hurt")) {
            event.setAmount(event.getAmount() * 9f);
        }
        if (event.getSource() instanceof EntityDamageSource source && ElementalHandler.triggerFiery(source)) {
            if (EntityTickerManager.getInstance(entity).getTicker(CtiEntityTickers.CRITICAL_BOOST_BURNT.get()) != null) {
                event.setAmount(event.getAmount() * 1.4f);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.NORMAL)
    public static void PreventExplosionEvent(ExplosionEvent.Start event) {
        if (event.getExplosion().getSourceMob() instanceof Creeper creeper) {
            List<Player> playerlist = creeper.level.getEntitiesOfClass(Player.class, new AABB(creeper.getX() + 10, creeper.getY() + 10, creeper.getZ() + 10, creeper.getX() - 10, creeper.getY() - 10, creeper.getZ() - 10));
            for (Player player : playerlist) {
                if (GetModifierLevel.equipHasModifierLevel(player, CtiModifiers.ExplosionPrevent.getId())) {
                    if (creeper.level instanceof ServerLevel level) {
                        level.playSound(null, player.getOnPos(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1, 1);
                        level.sendParticles(ParticleTypes.EXPLOSION, creeper.getX(), creeper.getY() + 0.5 * creeper.getBbHeight(), creeper.getZ(), 1, 0, 0, 0, 0);
                        event.setCanceled(true);
                    }
                }
            }
        }
    }
    @SubscribeEvent(priority = EventPriority.NORMAL)
    public static void playerHurtHydra(DamageSourcePrepareEvent event) {
        if (DamageSourceUtil.isPiercingDamage(event.getSource())) return;
        if (event.getAttacker() instanceof Player && event.getEntity() instanceof Hydra) {
            event.setMinDamageLevel(2);
        }
    }

    @SubscribeEvent
    public static void playerCauseDamage(LivingDamageEvent event) {
        var source = event.getSource();
        if (source.getEntity() instanceof ServerPlayer player) {
            if(GetModifierLevel.equipHasModifierLevel(player,CtiModifiers.ETHEREAL_STATIC_MODIFIER.getId())){
                if(source.isMagic()||source.isExplosion()){
                    event.setAmount(event.getAmount() * 0.5f);
                }
            }
        }
    }
    @SubscribeEvent
    public static void OxygenBackEvent(LivingEvent.LivingTickEvent event){
        if (event.getEntity().tickCount % 10 == 0 && event.getEntity() instanceof ServerPlayer serverPlayer) {
            if (OxygenUtils.levelHasOxygen(serverPlayer.getLevel())) {
                OxygenS.checkAndRecoverOxygen(serverPlayer);
            }
        }
    }
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void livingAttackLowest(LivingAttackEvent event){
        if (event.getSource() instanceof ElementalDamageSource damageSource&&damageSource.isChaotic()){
            event.setCanceled(false);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void prepareWickDamage(DamageSourcePrepareEvent event) {
        if (DamageSourceUtil.isPiercingDamage(event.getSource())) return;
        if (event.getEntity().getTags().contains("wick")) event.setMinDamageLevel(3);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void livingAttackHighest(LivingAttackEvent event){
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            if (event.getSource().msgId.equals(DamageSource.IN_WALL.getMsgId()) || event.getSource().msgId.equals(DamageSource.DROWN.msgId)) {
                if (EntityTickerManager.getInstance(serverPlayer).hasTicker(CtiEntityTickers.WARP_ENGINE.get()))
                    event.setCanceled(true);
            }
        }
    }
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void livingHurtLowest(LivingHurtEvent event){
        if (event.getSource() instanceof ElementalDamageSource damageSource&&damageSource.isChaotic()){
            event.setCanceled(false);
            if (event.getAmount()< damageSource.getChaoticMinDamage())
                event.setAmount(damageSource.getChaoticMinDamage());
        }
    }
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void livingDamageLow(LivingDamageEvent event){
        if (event.getSource() instanceof ElementalDamageSource damageSource&&damageSource.isChaotic()){
            event.setCanceled(false);
            if (event.getAmount()< damageSource.getChaoticMinDamage())
                event.setAmount(damageSource.getChaoticMinDamage());
        }
    }
}

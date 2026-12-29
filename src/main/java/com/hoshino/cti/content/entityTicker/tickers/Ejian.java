package com.hoshino.cti.content.entityTicker.tickers;

import com.aetherteam.aether.entity.AetherBossMob;
import com.hoshino.cti.Cti;
import com.hoshino.cti.content.entityTicker.EntityTicker;
import com.hoshino.cti.content.entityTicker.EntityTickerInstance;
import com.hoshino.cti.content.entityTicker.EntityTickerManager;
import com.hoshino.cti.netwrok.CtiPacketHandler;
import com.hoshino.cti.netwrok.packet.PEjianS2C;
import com.hoshino.cti.register.CtiEntityTickers;
import com.hoshino.cti.register.CtiHostilityTrait;
import dev.xkmc.l2hostility.content.capability.mob.MobTraitCap;
import dev.xkmc.l2hostility.content.traits.base.MobTrait;
import net.minecraft.core.Registry;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.eventbus.api.EventPriority;


public class Ejian extends EntityTicker {

    private static final TagKey<EntityType<?>> BOSSES = TagKey.create(Registry.ENTITY_TYPE_REGISTRY, Cti.getResource("ejian_bosses"));
    private static final int EXPIRY_IMMUNITY = 5 * 20;

    public static final int DURATION = 1200;

    public static final float DAMAGE_MULTIPLIER = 0.05F;

    public static final float HEAL_MULTIPLIER = 0.5F;

    public static final float BREAK_HEALTH_RATIO = 0.95F;

    public static final int DAWN_EXTRA_DAMAGE_DURATION = 15 * 20;

    private static final int SYNC_INTERVAL = 40;

    public Ejian() {
        super(MobEffectCategory.HARMFUL);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST,this::onLivingDamage);
        MinecraftForge.EVENT_BUS.addListener(this::onLivingHeal);
        MinecraftForge.EVENT_BUS.addListener(this::onLivingDeath);
    }

    @Override
    public void onTickerStart(int duration, int level, Entity entity) {
        if (entity instanceof ServerPlayer player) {
            sync(player, duration);
        }
    }

    @Override
    public void onTickerEnd(int level, Entity entity) {
        if (!(entity instanceof ServerPlayer player)) {
            return;
        }
        CtiPacketHandler.sendToTrackingAndPlayer(new PEjianS2C(player.getUUID(), false, 0), player);
    }

    @Override
    public boolean tick(int duration, int level, Entity entity) {
        if (!(entity instanceof ServerPlayer player)) {
            return true;
        }
        if (!player.isAlive() || player.isDeadOrDying()) return true;
        boolean recovered = player.getHealth() >= player.getMaxHealth() * BREAK_HEALTH_RATIO;
        if (recovered || duration <= 0) {
            var manager = EntityTickerManager.getInstance(player);
            if (recovered) {
                manager.addTickerSimple(new EntityTickerInstance(CtiEntityTickers.DAWN_EXTRA_DAMAGE.get(),
                        Math.max(1, level), DAWN_EXTRA_DAMAGE_DURATION));
            }
            manager.addTickerSimple(new EntityTickerInstance(CtiEntityTickers.EJIAN_IMMUNITY.get(),
                    1, recovered ? DAWN_EXTRA_DAMAGE_DURATION : EXPIRY_IMMUNITY));
            // Direct removal on kill or death skips both rewards.
            manager.removeTicker(this);
        } else if (duration % SYNC_INTERVAL == 0) {
            sync(player, duration);
        }
        return true;
    }

    public static void syncOnLogin(ServerPlayer player) {
        var instance = EntityTickerManager.getInstance(player).getTicker(CtiEntityTickers.EJIAN.get());
        if (instance != null) sync(player, instance.duration);
    }

    private static void sync(ServerPlayer player, int duration) {
        CtiPacketHandler.sendToTrackingAndPlayer(new PEjianS2C(player.getUUID(), true, duration), player);
    }

    public static boolean hasEjian(Player player) {
        return EntityTickerManager.getInstance(player).hasTicker(CtiEntityTickers.EJIAN.get());
    }

    private void onLivingDamage(LivingDamageEvent event) {
        var entity=event.getEntity();
        if (event.getSource().getEntity() instanceof Player player && hasEjian(player)) {
            var finalDamage=event.getAmount() * DAMAGE_MULTIPLIER;
            if (entity instanceof AetherBossMob<?> || entity.getType().is(BOSSES)) {
                event.setAmount(Math.min(50,finalDamage));
            }else event.setAmount(finalDamage);
        }
    }

    private void onLivingHeal(LivingHealEvent event) {
        if (event.getEntity() instanceof Player player && hasEjian(player)) {
            event.setAmount(event.getAmount() * HEAL_MULTIPLIER);
        }
    }

    private void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && hasEjian(player)) {
            EntityTickerManager.getInstance(player).removeTicker(this);
        }
        if (!(event.getEntity() instanceof Mob mob)) return;
        LazyOptional<MobTraitCap> optional = mob.getCapability(MobTraitCap.CAPABILITY);
        if (optional.resolve().isEmpty()) return;
        MobTraitCap cap = optional.resolve().get();
        MobTrait trait = CtiHostilityTrait.EJIAN.get();
        if(cap.hasTrait(trait)&&event.getSource().getEntity() instanceof Player player&&hasEjian(player)){
            EntityTickerManager.getInstance(player).removeTicker(this);
        }
    }
}

package com.hoshino.cti.L2;

import com.aetherteam.aether.entity.AetherBossMob;
import com.aetherteam.nitrogen.entity.BossMob;
import com.hoshino.cti.content.entityTicker.EntityTickerInstance;
import com.hoshino.cti.content.entityTicker.EntityTickerManager;
import com.hoshino.cti.content.entityTicker.tickers.Ejian;
import com.hoshino.cti.register.CtiEntityTickers;
import com.hoshino.cti.util.HealthSync;
import com.hoshino.cti.util.method.GetModifierLevel;
import dev.xkmc.l2hostility.content.traits.base.MobTrait;
import dev.xkmc.l2hostility.content.traits.legendary.LegendaryTrait;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.registries.ForgeRegistries;
import quek.undergarden.registry.UGDimensions;
import slimeknights.tconstruct.library.modifiers.ModifierId;


public class EjianTrait extends LegendaryTrait {

    public static final String KEY_ARMED = "cti_ejian_armed";

    public static final int ATTEMPT_INTERVAL = 20;
    public static final int MOB_COOLDOWN = 1200;
    public static final int DURATION = Ejian.DURATION;
    public static final float HEALTH_COST = 0.4F;

    public static final ModifierId FULL=new ModifierId("cti:full");

    public EjianTrait() {
        super(ChatFormatting.RED);
    }

    @Override
    public void tick(LivingEntity entity, int level) {
        if (entity.level.isClientSide || !(entity instanceof Mob mob) || !mob.isAlive()) {
            return;
        }
        CompoundTag data = mob.getPersistentData();
        var manager = EntityTickerManager.getInstance(mob);
        boolean armed = !data.contains(KEY_ARMED) || data.getBoolean(KEY_ARMED);
        boolean aboveHalf = mob.getHealth() > mob.getMaxHealth() * 0.9F;
        boolean cooldownOver = !manager.hasTicker(CtiEntityTickers.EJIAN_COOLDOWN.get());
        if ((aboveHalf || cooldownOver) && !armed) {
            data.putBoolean(KEY_ARMED, true);
            armed = true;
        }
        if (aboveHalf) {
            return;
        }
        if (!armed) {
            return;
        }
        if (mob.tickCount % ATTEMPT_INTERVAL != 0) {
            return;
        }
        if (!cooldownOver) {
            return;
        }
        if (!(mob.getTarget() instanceof ServerPlayer target)) {
            return;
        }
        if (!target.isAlive() || target.isDeadOrDying()) {
            return;
        }
        if(GetModifierLevel.equipHasModifierLevel(target,FULL)||GetModifierLevel.curioHasModifierLevel(target,FULL)){
            return;
        }
        if (Ejian.hasEjian(target)) {
            return;
        }
        apply(target, level);
        data.putBoolean(KEY_ARMED, false);
        manager.addTickerSimple(new EntityTickerInstance(CtiEntityTickers.EJIAN_COOLDOWN.get(), 1, MOB_COOLDOWN));
    }

    public static void apply(ServerPlayer player, int level) {
        float remaining = player.getHealth() - player.getMaxHealth() * HEALTH_COST;
        HealthSync.setHealth(player, Math.max(1.0F, remaining));
        player.getPersistentData().putLong(Ejian.KEY_END, player.level.getGameTime() + DURATION);
        EntityTickerManager.getInstance(player).addTickerSimple(new EntityTickerInstance(CtiEntityTickers.EJIAN.get(), Math.max(1, level), DURATION));
    }

    @Override
    public boolean allow(LivingEntity le, int difficulty, int maxModLv) {
        ResourceLocation location = ForgeRegistries.ENTITY_TYPES.getKey(le.getType());
        if(location==null)return false;
        if(location.getNamespace().equals("aether")&&le instanceof AetherBossMob<?>)return true;
        if(super.allow(le, difficulty, maxModLv)){
            if(location.getNamespace().equals("undergarden")|| location.getNamespace().equals("aquamirae"))return true;
            return le.level.dimension() == UGDimensions.UNDERGARDEN_LEVEL;
        }
        return false;
    }
}

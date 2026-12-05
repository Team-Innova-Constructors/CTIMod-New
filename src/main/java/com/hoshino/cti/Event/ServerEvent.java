package com.hoshino.cti.Event;

import com.hoshino.cti.Cti;
import com.hoshino.cti.Entity.DisposibleFakePlayer;
import com.hoshino.cti.Entity.Projectiles.MeteorEntity;
import com.hoshino.cti.Event.ModEvents.MeteorSpawnEvent;
import com.hoshino.cti.Modifier.StarDragonHit;
import com.hoshino.cti.content.entityTicker.EntityTickerManager;
import com.hoshino.cti.content.entityTicker.tickers.Ejian;
import com.hoshino.cti.content.entityTicker.tickers.ReflectTicker;
import com.hoshino.cti.content.environmentSystem.EnvironmentalHandler;
import com.hoshino.cti.library.modifier.OxygenS;
import com.hoshino.cti.mixin.EntityAccessor;
import com.hoshino.cti.register.CtiEntityTickers;
import com.hoshino.cti.register.CtiModifiers;
import com.hoshino.cti.util.CurseUtil;
import com.hoshino.cti.util.DimensionConstants;
import com.xiaoyue.tinkers_ingenuity.content.basic.entity.projectile.ShurikenEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.EntityDamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.EntityStruckByLightningEvent;
import net.minecraftforge.event.entity.EntityTravelToDimensionEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import thelm.packagedauto.block.entity.CrafterBlockEntity;
import thelm.packagedauto.block.entity.PackagerBlockEntity;
import thelm.packagedauto.block.entity.PackagerExtensionBlockEntity;
import thelm.packagedavaritia.block.entity.ExtremeCrafterBlockEntity;
import thelm.packagedexcrafting.block.entity.AdvancedCrafterBlockEntity;
import thelm.packagedexcrafting.block.entity.EliteCrafterBlockEntity;
import thelm.packagedexcrafting.block.entity.UltimateCrafterBlockEntity;

import java.util.Random;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = Cti.MOD_ID)
public class ServerEvent {
    private static final String[] END_PORTAL_PERSISTED_KEYS = {
            "cti_tickers",
            "cti_player_tickers",
            "pain_time",
            Ejian.KEY_END,
            "isFlyBeforeWarp",
            "isMayFlyBeforeWarp",
            "corrosion_cost_armor",
            "knly_cost_health",
            "ragnarok_cost_health",
            EnvironmentalHandler.IONIZE_AMOUNT,
            EnvironmentalHandler.SCORCH_AMOUNT,
            EnvironmentalHandler.FROZEN_AMOUNT,
            EnvironmentalHandler.PRESSURE_AMOUNT
    };

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLightningStrikeEntity(EntityStruckByLightningEvent event){
        LightningBolt bolt = event.getLightning();
        if (bolt.getCause()!=null){
            if (event.getEntity() instanceof ItemEntity||event.getEntity() instanceof ExperienceOrb) event.setCanceled(true);
            else if (event.getEntity()==bolt.getCause()) event.setCanceled(true);
            else if (bolt.getTags().contains("valkyrie")){
                DamageSource source = new EntityDamageSource(DamageSource.LIGHTNING_BOLT.msgId,bolt.getCause()).bypassArmor();
                event.getEntity().invulnerableTime=0;
                event.getEntity().hurt(source,bolt.getDamage());
                event.getEntity().invulnerableTime=0;
                event.setCanceled(true);
            }
        }
    }
    @SubscribeEvent
    public static void onEntityLeaveLevel(EntityLeaveLevelEvent event) {
        Entity entity = event.getEntity();
        if (!event.getLevel().isClientSide()) {
            UUID uuid = entity.getUUID();
            if (entity instanceof Player || entity.getRemovalReason() == null || entity.getRemovalReason().shouldSave()) {
                EntityTickerManager.save(entity);
            }
            EntityTickerManager.TICKER_MAP.remove(uuid);
            EntityTickerManager.PLAYER_SPECIFIC_TICKER_MAP.remove(uuid);
            ReflectTicker.DAMAGE_MAP.remove(uuid);
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        Player newPlayer = event.getEntity();
        if (newPlayer.level.isClientSide) return;
        UUID uuid = newPlayer.getUUID();
        EnvironmentalHandler.clearSyncCache(uuid);
        L2LivingEvents.clearCurseSyncCache(uuid);
        CurseUtil.clearRingSyncCache(uuid);
        if (event.isWasDeath()) {
            OxygenS.OXYGEN_TICK_MAP.remove(uuid);
            StarDragonHit.DAMAGE_SHOULD_BE.remove(uuid);
            return;
        }
        CompoundTag oldData = ((EntityAccessor) event.getOriginal()).cti$getRawPersistentData();
        if (oldData == null) return;
        CompoundTag newData = newPlayer.getPersistentData();
        for (String key : END_PORTAL_PERSISTED_KEYS) {
            Tag tag = oldData.get(key);
            if (tag != null) {
                newData.put(key, tag.copy());
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        UUID uuid = event.getEntity().getUUID();
        EnvironmentalHandler.clearSyncCache(uuid);
        L2LivingEvents.clearCurseSyncCache(uuid);
        CurseUtil.clearRingSyncCache(uuid);
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID uuid = event.getEntity().getUUID();
        // 登出事件早于 PlayerList 存盘：跃迁是无限时长的 ticker，在此先正常结束它，
        // 让 onTickerEnd 复位无重力与飞行权限后再存盘，避免重登后继续穿墙跃迁或残留 NoGravity。
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            var tickers = EntityTickerManager.getInstance(serverPlayer);
            if (tickers.hasTicker(CtiEntityTickers.WARP_ENGINE.get())) {
                tickers.removeTicker(CtiEntityTickers.WARP_ENGINE.get());
                serverPlayer.setDeltaMovement(Vec3.ZERO);
            }
        }
        OxygenS.OXYGEN_TICK_MAP.remove(uuid);
        StarDragonHit.DAMAGE_SHOULD_BE.remove(uuid);
        EnvironmentalHandler.clearSyncCache(uuid);
        L2LivingEvents.clearCurseSyncCache(uuid);
        CurseUtil.clearRingSyncCache(uuid);
        ToolEvents.clearLeftClickCooldown(uuid);
    }

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            DisposibleFakePlayer.onLevelUnload(serverLevel);
        }
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        EntityTickerManager.saveAll(event.getServer());
        CurseUtil.clearAllRingSyncCache();
    }
    @SubscribeEvent
    public static void onEntityTravelDimension(EntityTravelToDimensionEvent event) {
        if (event.getEntity() instanceof ShurikenEntity entity) {
            entity.discard();
            event.setCanceled(true);
        }
        if (event.getEntity() instanceof FallingBlockEntity) event.setCanceled(true);
    }
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (event.player.getLevel() instanceof ServerLevel level ) {
            Player player = event.player;
            if (level.dimension().equals(DimensionConstants.MOON) && level.getGameTime() % 2000 == 0)
                if (Math.abs(player.getX()) + Math.abs(player.getZ()) > 750) {
                    Random random = new Random();
                    if (random.nextInt(10) == 0) {
                        Vec2 pos = new Vec2((float) (player.getX() + random.nextFloat() * 192), (float) (player.getZ() + random.nextFloat() * 192));
                        if (level.hasChunkAt(new BlockPos(pos.x, 350, pos.y))) {
                            MeteorSpawnEvent event1 = new MeteorSpawnEvent(new Vec3(pos.x, 350, pos.y));
                            MinecraftForge.EVENT_BUS.post(event1);
                            if (!event1.isCanceled()) {
                                MeteorEntity entity = new MeteorEntity(level, pos.x, 350, pos.y, new Vec3(0, random.nextFloat() * 2.5 - 1.5, 0));
                                entity.setExplosionPower((byte) (random.nextInt(125) + 25));
                                level.addFreshEntity(entity);
                            }
                        }
                    }
                }
//            CuriosApi.getCuriosHelper().getCuriosHandler(player).ifPresent(handler ->
//                    handler.getStacksHandler("slime_can").ifPresent(stackHandler -> {
//                        for (int i = 0; i < stackHandler.getStacks().getSlots(); i++) {
//                            var stack = stackHandler.getStacks().getStackInSlot(i);
//                            if (!stack.isEmpty() && stack.getItem() instanceof SlimeCanItem)
//                                SlimeCanItem.tick(new SlotContext("slime_can", player, i, stackHandler.hasCosmetic(), stackHandler.isVisible()), stack);
//                        }
//                    }));
        }
    }

    @SubscribeEvent
    public static void onItemUse(LivingEntityUseItemEvent.Start event){
        var item = event.getItem();
        if (item.getItem() instanceof IModifiable){
            var tool = ToolStack.from(item);
            if (tool.getModifierLevel(CtiModifiers.FAR_SIGHTS.getId())>0)
                event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onServerStart(ServerStartedEvent event){
        tweakPackagedAuto();
    }

    //加速封包合成
    public static void tweakPackagedAuto(){
        CrafterBlockEntity.energyReq=500;
        CrafterBlockEntity.energyUsage=500;
        UltimateCrafterBlockEntity.energyReq=500;
        UltimateCrafterBlockEntity.energyUsage =500;
        EliteCrafterBlockEntity.energyReq=500;
        EliteCrafterBlockEntity.energyUsage=500;
        AdvancedCrafterBlockEntity.energyReq=500;
        AdvancedCrafterBlockEntity.energyUsage=500;
        ExtremeCrafterBlockEntity.energyReq=500;
        ExtremeCrafterBlockEntity.energyUsage=500;
        PackagerBlockEntity.energyReq = 500;
        PackagerBlockEntity.energyUsage = 250;
        PackagerExtensionBlockEntity.energyReq=500;
        PackagerExtensionBlockEntity.energyUsage=250;
    }
}

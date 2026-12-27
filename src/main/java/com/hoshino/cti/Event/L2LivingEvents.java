package com.hoshino.cti.Event;

import com.hoshino.cti.Cti;
import com.hoshino.cti.Event.ModEvents.DamageSourcePrepareEvent;
import com.hoshino.cti.util.Damage.DamageSourceUtil;
import net.minecraft.world.damagesource.EntityDamageSource;
import net.minecraft.world.entity.LivingEntity;
import com.hoshino.cti.content.entityTicker.EntityTickerManager;
import com.hoshino.cti.mixin.EntityAccessor;
import com.hoshino.cti.netwrok.CtiPacketHandler;
import com.hoshino.cti.netwrok.packet.CurseTimeUpdatePacket;
import com.hoshino.cti.register.CtiEntityTickers;
import com.hoshino.cti.register.CtiModifiers;
import com.hoshino.cti.util.CommonUtil;
import com.hoshino.cti.util.L2.CorodiHelper;
import com.hoshino.cti.util.L2.KnlyHelper;
import com.hoshino.cti.util.L2.RagnarokHelper;
import com.hoshino.cti.util.method.GetModifierLevel;
import com.marth7th.solidarytinker.register.SolidarytinkerModifiers;
import com.marth7th.solidarytinker.register.TinkerCuriosModifier;
import com.obscuria.aquamirae.common.entities.CaptainCornelia;
import dev.xkmc.l2hostility.content.capability.mob.MobTraitCap;
import dev.xkmc.l2hostility.content.traits.base.MobTrait;
import dev.xkmc.l2hostility.init.registrate.LHTraits;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import slimeknights.tconstruct.library.modifiers.ModifierId;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Mod.EventBusSubscriber(modid = Cti.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class L2LivingEvents {
    @SubscribeEvent
    public static void prepareTraitDamage(DamageSourcePrepareEvent event) {
        if (DamageSourceUtil.isPiercingDamage(event.getSource())) return;
        if (!(event.getSource() instanceof EntityDamageSource source)
                || !(event.getAttacker() instanceof LivingEntity attacker)) return;
        // 反射伤害和两个词条自己的追加伤害不再叠加摄魂、破魔。
        String id = source.getMsgId();
        if ("mobattackreflect".equals(id) || "dementor".equals(id) || "dispell".equals(id)) return;
        if (!MobTraitCap.HOLDER.isProper(attacker)) return;
        var traits = MobTraitCap.HOLDER.get(attacker);
        if (traits.hasTrait(LHTraits.DISPELL.get())) event.setMinDamageLevel(3);
        else if (traits.hasTrait(LHTraits.DEMENTOR.get())) event.setMinDamageLevel(2);
    }

    private static final ModifierId VITALITY_ARMOR_ID = new ModifierId("tinkersinnovation:vitality_armor");
    private static final ModifierId HEAL_HALO_ID = new ModifierId("solidarytinker:healhalo");
    private static final ConcurrentHashMap<UUID, Long> LAST_CURSE_SYNC = new ConcurrentHashMap<>();

    public static void clearCurseSyncCache(UUID uuid) {
        if (uuid != null) {
            LAST_CURSE_SYNC.remove(uuid);
        }
    }

    private static void syncCurseTimeIfChanged(ServerPlayer player, int curseLevel, int painTime) {
        long packed = (((long) curseLevel) << 32) | (painTime & 0xFFFFFFFFL);
        Long prev = LAST_CURSE_SYNC.put(player.getUUID(), packed);
        if (prev == null || prev != packed) {
            CtiPacketHandler.sendToPlayer(new CurseTimeUpdatePacket(curseLevel, painTime), player);
        }
    }
    /**
     * @author <h3>ItoolstackView</h3>
     * <h5>增强隐身词条,原本的隐身词条太过羸弱</h5>
     * <br><h5>I.在怪物拥有隐身效果并且有隐身词条时候才会触发攻击落空</h5>
     * <h5>II.落空概率会根据此次伤害/目标当前生命计算,从而在一个80%-0%的区间浮动,值得注意的是超出目标当前生命的伤害必定不会落空(第29行)</h5>
     * <h5>III.有本影合金/其他手段破除目标隐身则可无视此效果</h5>
     */
    @SubscribeEvent
    public static void invisible(LivingAttackEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || event.getSource().getEntity() == null) return;
        float amount = event.getAmount();
        float health = mob.getHealth();
        if (amount > health) return;
        mob.getCapability(MobTraitCap.CAPABILITY)
                .filter(cap -> cap.hasTrait(LHTraits.INVISIBLE.get()) && mob.hasEffect(MobEffects.INVISIBILITY))
                .ifPresent(cap -> {
                    if (event.getSource().getEntity() instanceof Player player) {
                        if (GetModifierLevel.handsHaveModifierLevel(player, CtiModifiers.end_slayer.getId())) {
                            return;
                        }
                        if (GetModifierLevel.curioHasModifierLevel(player, TinkerCuriosModifier.BHA_STATIC_MODIFIER.getId())) {
                            return;
                        }
                        var damageSource = event.getSource();
                        if (damageSource.isBypassInvul()) {
                            return;
                        }
                        var randomSource = mob.level.getRandom();
                        float number = randomSource.nextInt(100);

                        if (damageSource.isBypassArmor()) {
                            number = number / 2f;
                        }
                        if (damageSource.isBypassMagic()) {
                            number = number / 2f;
                        }

                        int o = (int) (amount / health * 100f) + 20;
                        boolean c = o > number;
                        if (!c) {
                            event.setCanceled(true);
                        }
                    }
                });
    }

    /**
     * @author <h3>ItoolstackView</h3>
     * <h5>增强诅咒词条，使其在玩家免疫效果时也能生效</h5>
     */

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void whenCurseMobAttackPlayer(LivingHurtEvent event) {
        if (event.getAmount() > 0 && event.getSource().getEntity() instanceof Mob mob && event.getEntity() instanceof Player player && !player.level.isClientSide) {
            LazyOptional<MobTraitCap> optional = mob.getCapability(MobTraitCap.CAPABILITY);
            if (optional.resolve().isPresent()) {
                MobTraitCap cap = optional.resolve().get();
                if (cap.hasTrait(LHTraits.CURSED.get()) && !checkEquipment(player)) {
                    int a = player.getPersistentData().getInt("pain_time");
                    player.getPersistentData().putInt("pain_time", Math.min(a + 8, 96));
                }
            }
        }
    }

    private static boolean checkEquipment(Player player) {
        int uranium = GetModifierLevel.curioModifierLevel(player, TinkerCuriosModifier.CleanCurio.getId()) + GetModifierLevel.getTotalArmorModifierlevel(player, SolidarytinkerModifiers.CLEAN_STATIC_MODIFIER.getId());
        if (uranium > 0) return true;
        if (GetModifierLevel.curioHasModifierLevel(player, TinkerCuriosModifier.BHA_STATIC_MODIFIER.getId())) return true;
        if (GetModifierLevel.getTotalArmorModifierlevel(player, HEAL_HALO_ID) > 0) return true;
        return GetModifierLevel.getTotalArmorModifierlevel(player, VITALITY_ARMOR_ID) > 0;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void curseCostPlayerHeal(LivingHealEvent event) {
        if (event.getEntity() instanceof Player player) {
            CompoundTag raw = ((EntityAccessor) player).cti$getRawPersistentData();
            int painTime = raw != null ? raw.getInt("pain_time") : 0;
            if (painTime > 0) {
                int a = Math.round(painTime / 8f);
                if (a > 0) {
                    float shouldHeal = event.getAmount();
                    float antiCurseFactor = 1f / (CommonUtil.getAntiCurseLevel(player) + 1);
                    switch (a) {
                        case 1, 2, 3 -> event.setAmount(Math.max(0.1F, shouldHeal - a * 0.7F * antiCurseFactor));
                        case 4, 5, 6 -> event.setAmount(Math.max(0.05F, shouldHeal - a * 0.6F * antiCurseFactor));
                        case 7, 8, 9, 10, 11, 12 -> event.setAmount(Math.max(0, shouldHeal - a * 0.5F * antiCurseFactor));
                    }
                }
            }
            if (!player.level.isClientSide && EntityTickerManager.getInstance(player).hasTicker(CtiEntityTickers.STRICT_CURSE.get())) {
                event.setCanceled(true);
            }
        }
    }
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void nightmareCostPlayerHeal(LivingHealEvent event) {
        if (event.getEntity() instanceof Player player) {
            if(EntityTickerManager.getInstance(player).hasTicker(CtiEntityTickers.NIGHTMARE.get())){
                event.setAmount(event.getAmount() * 0.15f);
            }
        }
    }

    @SubscribeEvent
    public static void livingTick(LivingEvent.LivingTickEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer && serverPlayer.tickCount % 20 == 0) {
            CompoundTag raw = ((EntityAccessor) serverPlayer).cti$getRawPersistentData();
            int painTime = raw != null ? raw.getInt("pain_time") : 0;
            if (painTime <= 0) {
                syncCurseTimeIfChanged(serverPlayer, 0, 0);
                return;
            }
            if (checkEquipment(serverPlayer)) {
                raw.remove("pain_time");
                syncCurseTimeIfChanged(serverPlayer, 0, 0);
                return;
            }
            painTime = Math.max(0, painTime - (CommonUtil.getAntiCurseLevel(serverPlayer) + 1));
            if (painTime <= 0) {
                raw.remove("pain_time");
                syncCurseTimeIfChanged(serverPlayer, 0, 0);
                return;
            }
            raw.putInt("pain_time", painTime);
            int a = Math.round(painTime / 8f);
            int curseLevelToSend = switch (a) {
                case 1, 2, 3 -> 1;
                case 4, 5, 6 -> 2;
                case 7, 8, 9, 10, 11, 12 -> 3;
                default -> 0;
            };
            syncCurseTimeIfChanged(serverPlayer, curseLevelToSend, painTime);
        }
    }

    @SubscribeEvent
    public static void ragnarokHandler(LivingEvent.LivingTickEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            if (serverPlayer.tickCount % 120 == 0) {
                if (RagnarokHelper.hasBeenCost(serverPlayer)) {
                    RagnarokHelper.removeData(serverPlayer);
                }
            }
            if (serverPlayer.tickCount % 100 == 0) {
                if (CorodiHelper.hasBeenCost(serverPlayer)) {
                    CorodiHelper.removeData(serverPlayer);
                }
            }
            if (serverPlayer.tickCount % 400 == 0) {
                if (KnlyHelper.hasBeenCost(serverPlayer)) {
                    KnlyHelper.removeData(serverPlayer);
                }
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onIncreaseCorrosion(LivingDamageEvent event) {
        if (event.getSource().getEntity() instanceof Mob mob && event.getEntity() instanceof Player player) {
            mob.getCapability(MobTraitCap.CAPABILITY).ifPresent(cap -> {
                int totalTraitLevel = cap.getTraitLevel(LHTraits.CORROSION.get()) + cap.getTraitLevel(LHTraits.EROSION.get());
                if (totalTraitLevel <= 0) return;
                float playerArmorCount = player.getArmorValue();
                float costScale = Math.max(0f, 1f - (playerArmorCount / 100f));
                float damageBonusScale = 0.5f * totalTraitLevel * costScale;
                float originalDamage = event.getAmount();
                float finalDamage = originalDamage * (1f + damageBonusScale);
                event.setAmount(finalDamage);
            });
        }
    }
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onProtectKnly(LivingDamageEvent event) {
        var entity=event.getEntity();
        var health=entity.getMaxHealth();
        if(!(entity instanceof CaptainCornelia))return;
        if (event.getSource().getEntity() instanceof Mob && event.getEntity() instanceof CaptainCornelia) {
            event.setAmount(entity.getMaxHealth() * 0.01f);
        }
        if(event.getSource().getEntity() instanceof Player){
            var amount=event.getAmount();
            if(amount>health * 0.05f&&amount<health * 2){
                event.setAmount(health * 0.05f);
            }
        }
    }
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onIncreaseLiming(LivingHurtEvent event) {
        if (event.getSource().getEntity() instanceof Mob mob) {
            CompoundTag raw = ((EntityAccessor) mob).cti$getRawPersistentData();
            if (raw != null && raw.contains("cti_liming")) {
                event.setAmount(event.getAmount() * 1.75f);
            }
        }
    }
    /**
     * 带有榴弹/潜影词条的怪物受到爆炸伤害时，将最终伤害固定为 1 点
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void capShulkerExplosionDamage(LivingDamageEvent event) {
        if (!event.getSource().isExplosion()) return;
        LivingEntity entity = event.getEntity();
        if (!MobTraitCap.HOLDER.isProper(entity)) return;
        MobTraitCap cap = MobTraitCap.HOLDER.get(entity);
        if (cap.hasTrait(LHTraits.GRENADE.get()) || cap.hasTrait(LHTraits.SHULKER.get())) {
            event.setAmount(1.0F);
        }
    }
}

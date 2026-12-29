package com.hoshino.cti.Event;

import cofh.core.init.CoreMobEffects;
import com.hoshino.cti.util.Damage.DamageReductionUtil;
import com.hoshino.cti.util.Damage.DamageSourceUtil;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.hoshino.cti.Cti;
import com.hoshino.cti.Entity.DisposibleFakePlayer;
import com.hoshino.cti.Modifier.Contributors.Mz;
import com.hoshino.cti.Modifier.Contributors.Nkssdtt;
import com.hoshino.cti.Modifier.Replace.FixedPurify;
import com.hoshino.cti.Modifier.StarDragonHit;
import com.hoshino.cti.Modifier.ThousandStarBless;
import com.hoshino.cti.Modifier.genre.insatiable.EvilInsatiable;
import com.hoshino.cti.Modifier.genre.insatiable.InsatiableDigest;
import com.hoshino.cti.Modifier.genre.insatiable.ReplacedWellTrained;
import com.hoshino.cti.content.elementalSystem.ElementalDamageSource;
import com.hoshino.cti.content.entityTicker.EntityTickerInstance;
import com.hoshino.cti.content.entityTicker.EntityTickerManager;
import com.hoshino.cti.content.radianceSystem.RadianceHandler;
import com.hoshino.cti.mixin.EntityAccessor;
import com.hoshino.cti.register.*;
import com.hoshino.cti.util.CurseUtil;
import com.hoshino.cti.util.method.GetModifierLevel;
import dev.xkmc.l2hostility.content.capability.mob.MobTraitCap;
import net.mehvahdjukaar.dummmmmmy.common.TargetDummyEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.EntityDamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.modifiers.ModifierManager;
import slimeknights.tconstruct.library.tools.capability.TinkerDataCapability;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.tools.TinkerModifiers;
import slimeknights.tconstruct.tools.TinkerTools;
import slimeknights.tconstruct.tools.stats.ToolType;
import twilightforest.init.TFItems;

import java.util.Collection;
import java.util.List;
import java.util.Random;

import static com.hoshino.cti.Modifier.genre.elemental.fiery.ReplacedHeatSword.increaseRust;

@Mod.EventBusSubscriber(modid = Cti.MOD_ID)
public class CommonLivingEvents {
    @SubscribeEvent
    public static void onGobberKillEnderDragon(LivingDeathEvent event) {
        if (event.getEntity() instanceof EnderDragon enderDragon && !enderDragon.level.isClientSide && event.getSource().getEntity() instanceof Player player) {
            ItemStack skull = new ItemStack(Items.DRAGON_HEAD);
            if (player.getMainHandItem().getItem() == TinkerTools.cleaver.get()) {
                skull.setCount(9);
                enderDragon.spawnAtLocation(skull);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (event.player instanceof ServerPlayer radiancePlayer) {
            RadianceHandler.syncMaxRadianceAttribute(radiancePlayer);
        }
        if (event.player instanceof ServerPlayer player && SuperpositionHandler.hasCurio(player, EnigmaticItems.THE_CUBE)) {
            boolean hasHarmful = false;
            for (MobEffectInstance effect : List.copyOf(player.getActiveEffects())) {
                MobEffect harm = effect.getEffect();
                if (harm.getCategory() == MobEffectCategory.HARMFUL) {
                    player.removeEffect(harm);
                    hasHarmful = true;
                }
            }
            if (hasHarmful) {
                player.kill();
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onEffectApply(MobEffectEvent.Applicable event) {
        if (event.getEffectInstance().getEffect().getCategory() == MobEffectCategory.HARMFUL) {
            if (event.getEntity() instanceof Player player && SuperpositionHandler.hasCurio(player, EnigmaticItems.THE_CUBE))
                event.setResult(Event.Result.DENY);
        } else if (event.getEffectInstance().getEffect().getCategory() == MobEffectCategory.BENEFICIAL && EntityTickerManager.getInstance(event.getEntity()).hasTicker(CtiEntityTickers.ORACLE.get())) {
            event.setResult(Event.Result.DENY);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onOverHeatStart(MobEffectEvent.Applicable event) {
        if (event.getEffectInstance().getEffect()==CtiEffects.OVERHEAT.get()&&event.getEntity() instanceof ServerPlayer player){
            var itemStack = player.getMainHandItem();
            if (itemStack.getItem() instanceof IModifiable){
                var tool = ToolStack.from(itemStack);
                tool.getModifierList().forEach(modifierEntry -> {
                    if (modifierEntry.getId().equals(CtiModifiers.REPLACED_HEAT_SWORD.getId())){
                        increaseRust(tool,1);
                    }
                    if (modifierEntry.getId().equals(CtiModifiers.STELLAR_FIERY.getId())){
                        int maxStacks = 8;
                        EntityTickerManager.getInstance(player).addTicker(
                                new EntityTickerInstance(CtiEntityTickers.STELLAR_FIERY.get(),1,400),
                                (existing,add)->Math.min(existing+add,maxStacks),
                                Integer::max);
                    }

                });

            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onEffectApplyHigh(MobEffectEvent.Applicable event) {
        if (event.getEffectInstance().getEffect().getCategory() == MobEffectCategory.HARMFUL) {
            if (event.getEntity() instanceof Player player && (SuperpositionHandler.hasCurio(player, EnigmaticItems.THE_CUBE))) {
                event.setResult(Event.Result.DENY);
            } else if (EntityTickerManager.getInstance(event.getEntity()).hasTicker(CtiEntityTickers.ORACLE.get())) {
                event.setResult(Event.Result.ALLOW);
            }
            event.getEntity().getCapability(TinkerDataCapability.CAPABILITY).ifPresent(cap -> {
                if (cap.get(FixedPurify.KEY_PURIFY, 0) > 0) event.setResult(Event.Result.DENY);
            });
        } else if (event.getEffectInstance().getEffect().getCategory() == MobEffectCategory.BENEFICIAL && EntityTickerManager.getInstance(event.getEntity()).hasTicker(CtiEntityTickers.ORACLE.get())) {
            event.setResult(Event.Result.DENY);
        }
    }
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onEffectApplicableHigest(MobEffectEvent.Applicable event){

    }

    @SubscribeEvent
    public static void onFakePlayerHurt(LivingHurtEvent event) {
        if (event.getEntity().getMaxHealth() > 10000 && event.getSource().getEntity() instanceof FakePlayer fakePlayer && !(fakePlayer instanceof DisposibleFakePlayer) && event.getAmount() < 2147483647) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void genericLivingHurt(LivingHurtEvent event) {
        var source = event.getSource();
        var attacker = source.getEntity();
        if (event.getEntity() instanceof Player player) {
            MobEffectInstance instance = player.getEffect(CtiEffects.stress.get());
            if (instance != null && instance.getDuration() > 0) {
                int level = instance.getAmplifier() + 1;
                float efficiency = DamageReductionUtil.getEfficiency(DamageSourceUtil.getDamageLevel(source), 2);
                float reduction = Math.min(0.4F, 0.04F * level * efficiency);
                event.setAmount(event.getAmount() * (1F - reduction));
            }
            if (player.hasEffect(CoreMobEffects.MAGIC_RESISTANCE.get())&&source.isMagic()&&source.isBypassMagic())
                event.setAmount(event.getAmount()*0.25f);
            if (player.hasEffect(CoreMobEffects.EXPLOSION_RESISTANCE.get())&&source.isExplosion())
                event.setAmount(event.getAmount()*0.25f);
        }
        if (event.getEntity() instanceof Warden warden && event.getSource().getMsgId().equals("sonic_boom")) {
            event.setAmount(warden.getMaxHealth() * 0.35f);
        }
        if (attacker instanceof LivingEntity) {
            float damage = event.getAmount();
            if (event.getSource() instanceof ElementalDamageSource || event.getSource().isMagic() || event.getSource().isExplosion() || event.getSource().isFire() || event.getSource().msgId.equals(DamageSource.LIGHTNING_BOLT.getMsgId()) || event.getSource().msgId.equals(DamageSource.FREEZE.msgId)) {
                if (EntityTickerManager.getInstance(attacker).hasTicker(CtiEntityTickers.DRAGON_DISORDER.get()))
                    damage *= 0.5f;
                if (EntityTickerManager.getInstance(event.getEntity()).hasTicker(CtiEntityTickers.DRAGON_DISORDER.get()))
                    damage *= 2f;
                event.setAmount(damage);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        Random random = new Random();
        if (event.getEntity().hasEffect(CtiEffects.NARROW_ESCAPE.get())&&random.nextFloat()<=0.25f)
            event.setCanceled(true);
        if (event.getEntity() instanceof EntityDragonBase && event.getSource().getEntity() != null && !(event.getSource().getEntity() instanceof Player))
            event.setCanceled(true);
        if (EntityTickerManager.getInstance(event.getEntity()).hasTicker(CtiEntityTickers.INVULNERABLE.get())&&!event.getEntity().isDeadOrDying())
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void glassWeakDamage(LivingDamageEvent event) {
        var entity = event.getEntity();
        var source=event.getSource();
        var attacker = source.getEntity();
        boolean isPlayerInvolved = (entity instanceof Player) || (attacker instanceof Player);
        if (!isPlayerInvolved) {
            return;
        }
        int minX = Mth.floor(entity.getX() - 3);
        int maxX = Mth.floor(entity.getX() + 3);
        int minZ = Mth.floor(entity.getZ() - 3);
        int maxZ = Mth.floor(entity.getZ() + 3);
        int y = Mth.floor(entity.getY() - 1);
        int count = 0;
        var level = entity.level;
        var targetBlock = CtiBlock.aluminium_glass.get();
        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                mutablePos.set(x, y, z);
                if (level.getBlockState(mutablePos).getBlock() == targetBlock) {
                    count++;
                    if (count >= 40) {
                        break;
                    }
                }
            }
            if (count == 40) break;
        }
        if (count > 0) {
            float factor = 1.0f - (Math.min(40f, count) / 100f);
            event.setAmount(event.getAmount() * factor);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onCurseDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level.isClientSide) return;
        if (!(SuperpositionHandler.isTheCursedOne(player))) return;
        if (event.isCanceled()) return;
        if (!event.getEntity().isDeadOrDying()) return;
        int fre = CurseUtil.getDeathFrequency(player);
        CurseUtil.setDeathFrequency(player, fre + 1);
        CurseUtil.setResoluteTime(player, 0);
        if (fre < 3) return;
        CurseUtil.setPunishTime(player, 1);
    }

    @SubscribeEvent
    public static void deathTimePunish(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (!SuperpositionHandler.isTheCursedOne(player)) return;
        int fre = CurseUtil.getDeathFrequency(player);
        int time = CurseUtil.getPunishTime(player);
        if (time == 0) return;
        event.setAmount((Math.max((fre - 3) * 0.5f, 0) + 1) * event.getAmount());
    }

    @SubscribeEvent
    public static void punishWeakenPlayer(LivingHurtEvent event) {
        if (!(event.getSource().getEntity() instanceof Player player)) return;
        if (!SuperpositionHandler.isTheCursedOne(player)) return;
        int fre = CurseUtil.getDeathFrequency(player);
        int time = CurseUtil.getPunishTime(player);
        if (time == 0) return;
        int divisor = fre - 3;
        if (divisor > 0) {
            event.setAmount(event.getAmount() / divisor);
        }
    }

    @SubscribeEvent
    public static void resoluteModify(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (!SuperpositionHandler.isTheCursedOne(player)) return;
        int time = CurseUtil.getResoluteTime(player);
        if (time == 0) return;
        event.setAmount(Math.max(0f, event.getAmount() * (1 - (0.06f * time))));
    }

    @SubscribeEvent
    public static void onLivingHeal(LivingHealEvent event) {
        LivingEntity living = event.getEntity();
        var tickerManager = EntityTickerManager.getInstance(living);
        var tickerInstance = tickerManager.getTicker(CtiEntityTickers.SACRIFICE_SEAL.get());
        if (tickerInstance != null) {
            float maxHealth = living.getMaxHealth() * (1 - 0.08f * tickerInstance.level);
            if (living.getHealth() + event.getAmount() > maxHealth) {
                living.setHealth(maxHealth);
                event.setCanceled(true);
            }
        }
    }
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingHealLowest(LivingHealEvent event){
        if (event.getAmount()<0) event.setAmount(0);
    }

    @SubscribeEvent
    public static void NKSSreloadTick(LivingEvent.LivingTickEvent event) {
        var entity = event.getEntity();
        if (entity.level.isClientSide) return;
        CompoundTag rawData = ((EntityAccessor) entity).cti$getRawPersistentData();
        if (rawData == null) return;
        int reload = rawData.getInt("nksszs_reload");
        if (reload > 0) {
            if (reload - 1 <= 0) {
                rawData.remove("nksszs_reload");
            } else {
                rawData.putInt("nksszs_reload", reload - 1);
            }
        }
    }

    @SubscribeEvent
    public static void NKSSKillReload(LivingDeathEvent event) {
        var entity = event.getEntity();
        if (entity.level.isClientSide) return;
        CompoundTag rawData = ((EntityAccessor) entity).cti$getRawPersistentData();
        int reload = rawData != null ? rawData.getInt("nksszs_reload") : 0;
        if (reload > 0) {
            var killer = event.getSource().getEntity();
            if (killer instanceof Player player) {
                ItemStack mainHand = player.getMainHandItem();
                if (mainHand.getItem() instanceof IModifiable) {
                    var view = ToolStack.from(mainHand);
                    view.getPersistentData().remove(Nkssdtt.NKSSTK_COOLDOWN);
                }
                var effect = player.getEffect(CtiEffects.blood_angry.get());
                if (effect != null) {
                    int level = effect.getAmplifier();
                    player.addEffect(new MobEffectInstance(CtiEffects.blood_angry.get(), 1200, Math.min(level + 1, 4)));
                } else {
                    player.addEffect(new MobEffectInstance(CtiEffects.blood_angry.get(), 1200, 0));
                }
            }
        }
    }



    @SubscribeEvent
    public static void costAluminumDamage(LivingDamageEvent event) {
        if (!(event.getSource().getEntity() instanceof Player player)) return;
        var source = event.getSource();
        if (source == null) return;
        if (source.isFire() || source.isProjectile() || source.isExplosion() || source.isMagic()) {
            if (GetModifierLevel.armorHasModifierLevel(player, CtiModifiers.ALUMINIUM_POWER_STATIC_MODIFIER.getId())) {
                event.setAmount(event.getAmount() * 0.6f);
            }
        }
    }

    @SubscribeEvent
    public static void NKSSExtraDamage(LivingDamageEvent event) {
        if (!(event.getSource().getEntity() instanceof Player player)) return;
        if (player.hasEffect(CtiEffects.blood_angry.get())) {
            var effect = player.getEffect(CtiEffects.blood_angry.get());
            if (effect != null) {
                int level = effect.getAmplifier();
                event.setAmount(event.getAmount() * (1 + (level * 0.2f)));
            }
        }

    }

    @SubscribeEvent
    public static void cancelFallDamage(LivingAttackEvent event) {
        if (event.getSource().isFall() && event.getEntity() instanceof Player player) {
            if (GetModifierLevel.handsHaveModifierLevel(player, CtiModifiers.NKSSZS_STATIC_MODIFIER.getId())) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void miziPreventDeath(LivingDeathEvent event) {
        if (DamageSourceUtil.isBypassRespawn(event.getSource())) return;
        if (!(event.getEntity() instanceof Player player) || player.level.isClientSide) return;
        var mainStack = player.getMainHandItem();
        if (mainStack.getItem() instanceof IModifiable) {
            var view = ToolStack.from(mainStack);
            int currentMizi = view.getPersistentData().getInt(Mz.CurrentMZ);
            if (currentMizi > 0) {
                prevent(event, player, view, currentMizi);
                return;
            }
        }
        var offStack = player.getOffhandItem();
        if (offStack.getItem() instanceof IModifiable) {
            var view2 = ToolStack.from(offStack);
            int currentMizi2 = view2.getPersistentData().getInt(Mz.CurrentMZ);
            if (currentMizi2 > 0) {
                prevent(event, player, view2, currentMizi2);
            }
        }
    }

    @SubscribeEvent
    public static void thousandBless(LivingHurtEvent event) {
        // 增幅的是持有者造成的伤害：此前判断的是受击者，放大的是持有者自己受到的伤害
        if (!(event.getSource().getEntity() instanceof Player player) || event.getEntity() == player) return;
        var itemStack = player.getMainHandItem();
        if (ModifierUtil.getModifierLevel(itemStack, CtiModifiers.THOUSAND_STAR_BLESS_STATIC_MODIFIER.getId()) > 0) {
            long count = ThousandStarBless.getCachedModifierCount();
            event.setAmount(event.getAmount() * count);
        }
    }

    private static void prevent(LivingDeathEvent event, Player player, IToolStackView view, int currentAmount) {
        event.setCanceled(true);
        player.setHealth(player.getMaxHealth());
        player.level.playSound(player, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.AMBIENT, 1, 1);
        view.getPersistentData().putInt(Mz.CurrentMZ, currentAmount - 1);
    }

    @SubscribeEvent
    public static void onDropAfricaHeart(BlockEvent.BreakEvent event) {
        var player = event.getPlayer();
        var pos = event.getPos();
        if (player == null) return;
        if (player instanceof FakePlayer) return;
        if (player.getLevel() instanceof ServerLevel serverLevel) {
            if (serverLevel.dimension().equals(ServerLevel.OVERWORLD)) {
                if (event.getState().is(Tags.Blocks.ORES_DIAMOND)) {
                    var randomSource = player.getRandom();
                    int currentNumber = randomSource.nextInt(4000);
                    if (currentNumber> 3998) {
                        var fzzx = new ItemEntity(player.level, pos.getX(), pos.getY(), pos.getZ(), new ItemStack(CtiItem.heart_of_africa.get(), 1));
                        player.level.addFreshEntity(fzzx);
                        fzzx.setPos(new Vec3(pos.getX(), pos.getY(), pos.getZ()));
                    }
                }
            }
        }
    }
    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent event){
        var target = event.getEntity();
        var attacker = event.getSource().getEntity();
        if (!event.isCanceled()&&attacker instanceof LivingEntity livingAttacker){
            List.of(ToolType.MELEE, ToolType.ARMOR,ToolType.RANGED).forEach(toolType -> {
                var insatiable = livingAttacker.getEffect(TinkerModifiers.insatiableEffect.get(toolType));
                if (insatiable!=null) {
                    var bonus = (insatiable.getAmplifier() * 0.25f) + 0.25f;
                    var manager = EntityTickerManager.getInstance(attacker);
                    var ticker = manager.getTicker(CtiEntityTickers.SOUL.get());
                    if (ticker!=null)
                        bonus*=1+(0.01f*ticker.level);
                    Random random = new Random();
                    float finalBonus = bonus;
                    attacker.getCapability(TinkerDataCapability.CAPABILITY).ifPresent(cap->{
                        if (cap.get(EvilInsatiable.KEY_EVIL_INSATIABLE,0)>0) {
                            var instance = livingAttacker.getAttribute(CtiAttributes.MAX_INSATIABLE.get());
                            if (instance!=null&&insatiable.getAmplifier()+1>=instance.getValue())
                                event.setAmount(event.getAmount() + finalBonus);
                        }
                        if (cap.get(ReplacedWellTrained.KEY_WELL_TRAINED,0)>0){
                            if (random.nextFloat()<0.02)
                                event.setAmount(event.getAmount()+target.getMaxHealth()*0.01f*cap.get(ReplacedWellTrained.KEY_WELL_TRAINED,0));
                        }
                        if (!(target instanceof TargetDummyEntity)&&cap.get(InsatiableDigest.KEY_INSATIABLE,0)>0&&attacker instanceof Player player){
                            if (random.nextFloat()<0.05f)
                                player.eat(player.level,new ItemStack(TFItems.HYDRA_CHOP.get()));
                            if (random.nextFloat()<0.02f){
                                player.heal(finalBonus);
                                target.setHealth(Math.max(1,target.getHealth()- finalBonus));
                            }
                        }
                    });
                    if (EntityTickerManager.getInstance(livingAttacker).hasTicker(CtiEntityTickers.DRAGON_DISORDER.get()))
                        bonus*=0.5f;
                    if (EntityTickerManager.getInstance(target).hasTicker(CtiEntityTickers.DRAGON_DISORDER.get()))
                        bonus*=2f;
                    event.setAmount(event.getAmount() + bonus);
                }
            });
        }
    }
    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event){
        if (event.getEntity() instanceof TargetDummyEntity){
            event.setCanceled(true);
        }
    }
    @SubscribeEvent
    public static void onGiveStarDust(LivingDeathEvent event){
        if (event.getEntity() instanceof Mob mob){
            if (mob.level.isClientSide || !mob.isDeadOrDying()) return;
            var entity=event.getSource().getEntity();
            if(entity instanceof Player player){
                var mainHandItem=player.getMainHandItem();
                if(!mainHandItem.isEmpty() && mainHandItem.is(TinkerTags.Items.MODIFIABLE)){
                    if(ModifierUtil.getModifierLevel(player.getMainHandItem(),new ModifierId("cti:stardragonhit"))>0){
                        var tool=ToolStack.from(mainHandItem);
                        var nbt=tool.getPersistentData();
                        var currentDust=nbt.getInt(StarDragonHit.STAR_DUST);
                        nbt.putInt(StarDragonHit.STAR_DUST,currentDust+1);
                    }
                }
            }
        }
    }
    @SubscribeEvent
    public static void onEntityMount(EntityMountEvent event){
        if (event.getEntityMounting() instanceof LivingEntity living&&!(living instanceof Player)){
            living.getCapability(MobTraitCap.CAPABILITY).ifPresent(cap->{
                if (cap.lv>49) event.setCanceled(true);
            });
        }
    }
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void cancelEnderBowIfSeating(ProjectileImpactEvent event){
        Projectile arrow = event.getProjectile();
        Entity owner = arrow.getOwner();
        if (owner instanceof Player player && player.isPassenger()) {
            CompoundTag raw = ((EntityAccessor) arrow).cti$getRawPersistentData();
            if (raw != null) {
                raw.remove("twilightforest:ender");
            }
        }
    }

    @SubscribeEvent
    public static void onEffectAdded(MobEffectEvent.Added event){
        if (event.getEffectInstance().getEffect()==CtiEffects.OVERHEAT.get()){
            event.getEntity().level.playSound(null,event.getEntity(),SoundEvents.BLAZE_SHOOT,SoundSource.PLAYERS,1,0.5f);
        }
    }
}

package com.hoshino.cti.mixin.Eni;

import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.items.CursedRing;
import com.aizistral.enigmaticlegacy.items.generic.ItemBaseCurio;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import com.aizistral.omniconfig.wrappers.Omniconfig;
import com.hoshino.cti.Modifier.Race.DemonBloodline;
import com.hoshino.cti.util.CurseUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.api.SlotContext;

@Mixin(value = CursedRing.class, remap = false)
public abstract class CurseRingMixin extends ItemBaseCurio {
    @Shadow
    public static Omniconfig.IntParameter lootingBonus;

    @Shadow
    public static Omniconfig.IntParameter fortuneBonus;

    @Shadow
    public static Omniconfig.DoubleParameter neutralAngerRange;

    @Shadow
    public static Omniconfig.DoubleParameter neutralXRayRange;

    @Shadow
    public static Omniconfig.DoubleParameter endermenRandomportRange;

    @Shadow
    public static Omniconfig.DoubleParameter endermenRandomportFrequency;

    /**
     * @author cti
     * @reason 在原版七咒之戒的 curioTick 基础上整合惩罚时间/坚毅层数逻辑、取消末影人强制传送
     * 并新增"恶魔血统"词条判定：携带该词条时不执行强制仇恨。
     */
    @Overwrite
    public void curioTick(SlotContext context, ItemStack stack) {
        if (!(context.entity() instanceof Player player) || player.level.isClientSide) return;

        CompoundTag data = stack.getTag();
        int time = data != null ? data.getInt("punish_time") : 0;
        int resoluteTime = data != null ? data.getInt("resolute") : 0;
        int deathFre = data != null ? data.getInt("death_frequency") : 0;
        boolean changed = false;
        if (time > 0) {
            if (player.tickCount % 20 == 0) {
                time -= 1;
                stack.getOrCreateTag().putInt("punish_time", time);
                changed = true;
            }
        } else {
            Level worldIn = player.getLevel();
            long worldTime = worldIn.getGameTime();
            if (worldTime % 24000 == 0 && resoluteTime < 3) {
                resoluteTime = Math.min(3, resoluteTime + 1);
                stack.getOrCreateTag().putInt("resolute", resoluteTime);
                changed = true;
            }
        }
        if (player instanceof ServerPlayer serverPlayer && (changed || player.tickCount % 20 == 0)) {
            CurseUtil.syncCurseRingIfChanged(serverPlayer, time, deathFre, resoluteTime);
        }

        if (DemonBloodline.hasBloodline(player)) return;

        if (player.isCreative() || player.isSpectator()) return;
        if (player.tickCount % 10 != 0) return;

        Level level = player.getLevel();

        for (EnderMan enderman : level.getEntitiesOfClass(EnderMan.class,
                SuperpositionHandler.getBoundingBoxAroundEntity(player, endermenRandomportRange.getValue()))) {
            if (!(random.nextDouble() <= 0.02 * endermenRandomportFrequency.getValue())
                    || !player.hasLineOfSight(enderman)) continue;
            enderman.setTarget(player);
        }

        if (!SuperpositionHandler.hasCurio(player, EnigmaticItems.AVARICE_SCROLL)) {
            for (Mob mob : level.getEntitiesOfClass(Mob.class,
                    SuperpositionHandler.getBoundingBoxAroundEntity(player, neutralAngerRange.getValue()))) {
                if (!(mob instanceof Piglin) && !(mob instanceof ZombifiedPiglin)) continue;

                double visibility = player.getVisibilityPercent(mob);
                double angerDistance = Math.max(neutralAngerRange.getValue() * visibility, neutralXRayRange.getValue());
                if (mob.distanceToSqr(player.getX(), player.getY(), player.getZ()) > angerDistance * angerDistance) continue;
                if (mob.getTarget() != null && mob.getTarget().isAlive()) continue;
                if (!player.hasLineOfSight(mob) && (double) player.distanceTo(mob) > neutralXRayRange.getValue()) continue;

                if (mob instanceof Piglin piglin) {
                    PiglinAiAccessor.cti$wasHurtBy(piglin, player);
                } else {
                    ZombifiedPiglin zombifiedPiglin = (ZombifiedPiglin) mob;
                    zombifiedPiglin.setPersistentAngerTarget(player.getUUID());
                    zombifiedPiglin.startPersistentAngerTimer();
                    zombifiedPiglin.setTarget(player);
                }
            }
        }
    }

    @Inject(method = "getFortuneLevel", at = @At("RETURN"), cancellable = true)
    private void fortuneLevel(SlotContext slotContext, LootContext lootContext, ItemStack curio, CallbackInfoReturnable<Integer> cir) {
        CompoundTag tag = curio.getTag();
        int resoluteTime = tag != null ? tag.getInt("resolute") : 0;
        cir.setReturnValue(super.getFortuneLevel(slotContext, lootContext, curio) + fortuneBonus.getValue() - 1 + resoluteTime);
    }

    @Inject(method = "getLootingLevel", at = @At("RETURN"), cancellable = true)
    private void lootLevel(SlotContext slotContext, DamageSource source, LivingEntity target, int baseLooting, ItemStack curio, CallbackInfoReturnable<Integer> cir) {
        CompoundTag tag = curio.getTag();
        int resoluteTime = tag != null ? tag.getInt("resolute") : 0;
        cir.setReturnValue(super.getLootingLevel(slotContext, source, target, baseLooting, curio) + lootingBonus.getValue() - 1 + resoluteTime);
    }
}

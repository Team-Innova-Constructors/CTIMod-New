package com.hoshino.cti.mixin.AdAstraMixin;

import com.hoshino.cti.Modifier.Base.OxygenConsumeModifier;
import com.hoshino.cti.content.environmentSystem.EnvironmentalHandler;
import com.hoshino.cti.library.modifier.OxygenS;
import com.hoshino.cti.mixin.EntityAccessor;
import com.hoshino.cti.register.CtiModifiers;
import com.hoshino.cti.util.BiomeUtil;
import com.hoshino.cti.util.CtiTagkey;
import com.hoshino.cti.util.PlanetUtil;
import earth.terrarium.ad_astra.common.util.ModUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

@Mixin(value = ModUtils.class, remap = false)
public abstract class ModUtilMixin {
    @Inject(method = "teleportPlayer", at = @At("HEAD"), cancellable = true)
    private static void cti$checkPlayerDestination(ResourceKey<Level> destination, ServerPlayer player, CallbackInfo ci) {
        if (PlanetUtil.isDisplayOnlyMoon(destination)) ci.cancel();
    }

    @Inject(method = "teleportToLevel", at = @At("HEAD"), cancellable = true)
    private static void cti$checkVehicleDestination(ResourceKey<Level> destination, Entity entity, CallbackInfo ci) {
        if (PlanetUtil.isDisplayOnlyMoon(destination) && (entity instanceof ServerPlayer || entity.hasPassenger(e -> e instanceof ServerPlayer))) {
            ci.cancel();
        }
    }

    @Unique
    private static final Map<Level, Boolean> CTI_HAS_DISORDERED_ZONE = Collections.synchronizedMap(new WeakHashMap<>());
    @Unique
    private static float cti$deterministicDisorderedGravity(LivingEntity living) {
        long bucket = living.level.getGameTime() / 5L;
        long seed = bucket * 0x9E3779B97F4A7C15L ^ living.getUUID().getLeastSignificantBits();
        seed = (seed ^ (seed >>> 30)) * 0xBF58476D1CE4E5B9L;
        seed = (seed ^ (seed >>> 27)) * 0x94D049BB133111EBL;
        seed = seed ^ (seed >>> 31);
        float unit = ((seed >>> 40) & 0xFFFFFF) / (float) (1 << 24);
        return unit * 4.0f - 1.0f;
    }

    @Unique
    private static boolean cti$shouldConsumeOxygenNow(LivingEntity entity) {
        long now = entity.level.getGameTime();
        CompoundTag raw = ((EntityAccessor) entity).cti$getRawPersistentData();
        if (raw != null && raw.getLong("cti_last_oxy_tick") == now) {
            return false;
        }
        entity.getPersistentData().putLong("cti_last_oxy_tick", now);
        return true;
    }

    @Inject(method = "getEntityGravity", at = @At("TAIL"), cancellable = true)
    private static void getEntityGravity(Entity entity, CallbackInfoReturnable<Float> callbackInfo) {
        float gravity = callbackInfo.getReturnValueF();
        if (gravity != 1.0F && entity instanceof LivingEntity living) {
            for (EquipmentSlot slot : EnvironmentalHandler.ARMOR_SLOTS) {
                ItemStack stack = living.getItemBySlot(slot);
                if (stack.isEmpty()) continue;
                if (stack.is(CtiTagkey.ENVIRONMENT_ADV)) {
                    callbackInfo.setReturnValue(1f);
                    break;
                }
                if (stack.getItem() instanceof IModifiable && ToolStack.from(stack).getModifierLevel(CtiModifiers.gravity_normalizer.get()) > 0) {
                    callbackInfo.setReturnValue(1f);
                    break;
                }
            }
        }
        if (entity instanceof LivingEntity living) {
            boolean mayHaveDisorderedZone = true;
            if (living.level instanceof ServerLevel serverLevel) {
                mayHaveDisorderedZone = CTI_HAS_DISORDERED_ZONE.computeIfAbsent(
                        serverLevel,
                        lvl -> ((ServerLevel) lvl).getChunkSource().getGenerator().getBiomeSource().possibleBiomes()
                                .stream().anyMatch(holder -> holder.is(BiomeUtil.DISORDERED_ZONE))
                );
            }
            if (mayHaveDisorderedZone && BiomeUtil.getBiomeKey(living.level.getBiome(living.blockPosition())) == BiomeUtil.DISORDERED_ZONE) {
                callbackInfo.setReturnValue(cti$deterministicDisorderedGravity(living));
            }
        }
    }

    @Inject(method = "armourIsOxygenated", at = @At("TAIL"), cancellable = true)
    private static void armourIsOxygenated(LivingEntity entity, CallbackInfoReturnable<Boolean> callbackInfo) {
        boolean oxygenated = callbackInfo.getReturnValueZ();
        if (!oxygenated) {
            ItemStack stack = entity.getItemBySlot(EquipmentSlot.HEAD);
            if (stack.isEmpty()) return;
            if (stack.getItem() instanceof IModifiable) {
                ToolStack tool = ToolStack.from(stack);
                for (ModifierEntry entry : tool.getModifierList()) {
                    if (entry.getModifier() instanceof OxygenConsumeModifier modifier) {
                        if (entity.level.isClientSide) {
                            if (modifier.tankHasOxygen(entity, entry) || modifier.hasOxygen(tool, entry)) {
                                callbackInfo.setReturnValue(true);
                                return;
                            }
                        } else {
                            if (modifier.tankHasOxygen(entity, entry)) {
                                if (cti$shouldConsumeOxygenNow(entity)) {
                                    modifier.consumeTankOxygen(entity, entry);
                                    if (entity instanceof ServerPlayer serverPlayer) {
                                        OxygenS.checkAndRecoverOxygen(serverPlayer);
                                    }
                                }
                                callbackInfo.setReturnValue(true);
                                return;
                            } else if (modifier.hasOxygen(tool, entry)) {
                                if (cti$shouldConsumeOxygenNow(entity)) {
                                    modifier.consumeOxygen(tool, entry);
                                    if (entity instanceof ServerPlayer serverPlayer) {
                                        OxygenS.checkAndRecoverOxygen(serverPlayer);
                                    }
                                }
                                callbackInfo.setReturnValue(true);
                                return;
                            }
                        }
                    }
                }
            } else if (stack.is(CtiTagkey.OXYGEN_REGEN)) {
                callbackInfo.setReturnValue(true);
            }
        }
    }
}

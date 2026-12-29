package com.hoshino.cti.mixin.L2;

import com.hoshino.cti.mixin.EntityAccessor;
import com.hoshino.cti.register.CtiModifiers;
import com.hoshino.cti.util.EntityUtil;
import com.hoshino.cti.util.method.GetModifierLevel;
import com.marth7th.solidarytinker.register.TinkerCuriosModifier;
import dev.xkmc.l2hostility.content.traits.goals.EnderTrait;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EnderTrait.class, remap = false)
public class TeleportMixin {
    @Inject(method = "tick", at = @At(value = "HEAD"), cancellable = true)
    private void mobTick(LivingEntity mob, int level, CallbackInfo ci) {
        if (mob.level.isClientSide()) {
            return;
        }
        CompoundTag raw = ((EntityAccessor) mob).cti$getRawPersistentData();
        if (raw != null && (raw.getInt("emp") > 0 || raw.contains("cti:teleport_banner"))) {
            ci.cancel();
            return;
        }
        if (mob instanceof Mob mob1) {
            var entity = mob1.getTarget();
            if (entity instanceof ServerPlayer serverPlayer) {
                if (GetModifierLevel.curioHasModifierLevel(serverPlayer, TinkerCuriosModifier.BHA_STATIC_MODIFIER.getId()) || GetModifierLevel.equipHasModifierLevel(serverPlayer, CtiModifiers.qcfStaticModifier.getId())) {
                    ci.cancel();
                    return;
                }
            }
        }
        // EnderTrait fires a cancellable Forge event only when it actually tries to teleport.
    }

    @Inject(method = "onAttackedByOthers", at = @At("HEAD"), cancellable = true)
    private void onAttack(int level, LivingEntity entity, LivingAttackEvent event, CallbackInfo ci) {
        CompoundTag raw = ((EntityAccessor) entity).cti$getRawPersistentData();
        if (raw != null && (raw.contains("cti:teleport_banner") || raw.getInt("emp") > 0)) {
            ci.cancel();
            return;
        }
        if (EntityUtil.hasAlGlass(entity)) {
            ci.cancel();
            return;
        }
        var attacker = event.getSource().getEntity();
        if (attacker instanceof LivingEntity lv) {
            if (GetModifierLevel.curioHasModifierLevel(lv, TinkerCuriosModifier.BHA_STATIC_MODIFIER.getId()) || GetModifierLevel.equipHasModifierLevel(lv, CtiModifiers.qcfStaticModifier.getId())) {
                ci.cancel();
            }
        }
    }
}

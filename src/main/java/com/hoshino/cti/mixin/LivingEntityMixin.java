package com.hoshino.cti.mixin;

import com.hoshino.cti.util.Damage.ILivingEntityMixin;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin implements ILivingEntityMixin {
    @Unique
    public boolean cti$shouldCancelKnockBack = false;

    @Shadow
    private float absorptionAmount;

    @Inject(at = @At(value = "HEAD"), method = "checkTotemDeathProtection", cancellable = true)
    private void checkTotemDeathProtection(DamageSource pDamageSource, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity living = (LivingEntity) (Object) this;
        if (pDamageSource.isBypassInvul() || pDamageSource.isBypassMagic() || pDamageSource.getEntity() == living) {
            cir.setReturnValue(false);
        }
    }

    @Inject(at = @At(value = "HEAD"), method = "aiStep", cancellable = true)
    public void StopAi(CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        CompoundTag raw = ((EntityAccessor) entity).cti$getRawPersistentData();
        if (raw != null) {
            int emp = raw.getInt("emp");
            if (emp > 0) {
                if (emp - 1 <= 0) {
                    raw.remove("emp");
                } else {
                    raw.putInt("emp", emp - 1);
                }
                ci.cancel();
            }
        }
    }

    @Inject(method = "setAbsorptionAmount", at = @At("HEAD"))
    public void crashWhenOverAbsorb(float pAbsorptionAmount, CallbackInfo ci) {
        if (this.absorptionAmount < 5000 && pAbsorptionAmount >= 5000)
            throw new RuntimeException("Abnormal Absorption amount");
    }

    @Inject(at = @At(value = "HEAD"), method = "tick")
    public void CtiTick(CallbackInfo callbackInfo) {
        LivingEntity entity = ((LivingEntity) (Object) this);
        if (!(entity instanceof Player)) {
            CompoundTag raw = ((EntityAccessor) entity).cti$getRawPersistentData();
            if (raw != null && raw.getBoolean("vulnerable")) {
                entity.invulnerableTime = 0;
            }
        }
    }

    @Inject(method = "hurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;knockback(DDD)V"))
    private void set(DamageSource pSource, float pAmount, CallbackInfoReturnable<Boolean> cir) {
        if (pSource.isMagic()){
            cti$shouldCancelKnockBack = true;
        }
    }
    @Inject(method = "knockback", at = @At("HEAD"), cancellable = true)
    private void knock(double pStrength, double pX, double pZ, CallbackInfo ci) {
        if (cti$shouldCancelKnockBack) {
            cti$shouldCancelKnockBack = false;
            ci.cancel();
        }
    }
}

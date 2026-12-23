package com.hoshino.cti.mixin;

import com.hoshino.cti.content.environmentSystem.EnvironmentalHooks;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class EnvironmentalMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void cti$beforeEnvironmentalTick(CallbackInfo ci) {
        EnvironmentalHooks.beforeTick((LivingEntity) (Object) this);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void cti$afterEnvironmentalTick(CallbackInfo ci) {
        EnvironmentalHooks.afterTick((LivingEntity) (Object) this);
    }
}

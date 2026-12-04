package com.hoshino.cti.mixin;

import com.hoshino.cti.client.event.ClientEventHandler;
import com.hoshino.cti.register.CtiModifiers;
import com.hoshino.cti.util.method.GetModifierLevel;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow private Entity entity;

    @Inject(at = @At("HEAD"), method = "getFluidInCamera", cancellable = true)
    private void cancelFluid(CallbackInfoReturnable<FogType> cir) {
        Entity entity = this.entity;
        if (entity == Minecraft.getInstance().player) {
            if (ClientEventHandler.hasPhoenixEquip) {
                cir.setReturnValue(FogType.NONE);
            }
        } else if (entity instanceof LivingEntity living && GetModifierLevel.equipHasModifierLevel(living, CtiModifiers.PHOENIX.getId())) {
            cir.setReturnValue(FogType.NONE);
        }
    }
}

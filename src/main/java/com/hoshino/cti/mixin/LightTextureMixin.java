package com.hoshino.cti.mixin;

import com.hoshino.cti.client.event.ClientEventHandler;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.level.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LightTexture.class)
public class LightTextureMixin {
    @Inject(method = "getBrightness", cancellable = true, at = @At("HEAD"))
    private static void boostBrightness(DimensionType pDimensionType, int pLightLevel, CallbackInfoReturnable<Float> cir) {
        if (ClientEventHandler.hasBrightnessBoost) {
            cir.setReturnValue(1f);
        }
    }
}

package com.hoshino.cti.mixin.AdAstraMixin;

import com.mojang.blaze3d.vertex.PoseStack;
import earth.terrarium.ad_astra.client.screen.util.PlanetSelectionScreen;
import earth.terrarium.ad_astra.client.screen.util.ScreenUtils;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ScreenUtils.class, remap = false)
public abstract class ScreenUtilsMixin {
    @Unique private static final ResourceLocation CTI_EARTH = new ResourceLocation("ad_astra", "textures/sky/earth.png");

    @Inject(method = "addRotatingTexture", at = @At(value = "INVOKE",
            target = "Learth/terrarium/ad_astra/client/screen/util/ScreenUtils;addTexture(Lcom/mojang/blaze3d/vertex/PoseStack;IIIILnet/minecraft/resources/ResourceLocation;)V",
            shift = At.Shift.AFTER))
    private static void cti$drawEarthMoons(PlanetSelectionScreen screen, PoseStack pose, int x, int y,
                                           int width, int height, ResourceLocation texture, float speed, CallbackInfo ci) {
        if (!CTI_EARTH.equals(texture)) return;
        pose.pushPose();
        try {
            pose.translate(x + width / 2.0, y + height / 2.0, 0);
            double angle = Math.toRadians(screen.getGuiTime() * (365.0 / 27 - speed) / 3);
            float size = Math.max(4f, width * 0.38f);
            double phase = 2 * Math.PI / 3;
            // 恒月、虹月、霜月
            cti$drawMoon(pose, width * 0.85, angle, size, 0xFF16428D, 0xFF327DF0, 0xFF82C6FF);
            cti$drawMoon(pose, width * 1.02, angle + phase, size, 0xFF750E20, 0xFFCE3443, 0xFFFFDEDC);
            cti$drawMoon(pose, width * 1.2, angle - phase, size, 0xFF93C8EF, 0xFFD4EFFF, 0xFFFFFFFF);
        } finally {
            pose.popPose();
        }
    }

    @Unique
    private static void cti$drawMoon(PoseStack pose, double radius, double angle, float size,
                                     int shadow, int surface, int highlight) {
        pose.pushPose();
        pose.translate(radius * Math.cos(angle), radius * Math.sin(angle), 0);
        pose.scale(size / 6, size / 6, 1);
        GuiComponent.fill(pose, -2, -3, 2, 3, shadow);
        GuiComponent.fill(pose, -3, -2, 3, 2, shadow);
        GuiComponent.fill(pose, -2, -3, 1, 2, surface);
        GuiComponent.fill(pose, -3, -2, 2, 1, surface);
        GuiComponent.fill(pose, -2, -2, 0, 0, highlight);
        GuiComponent.fill(pose, 0, -3, 1, -1, highlight);
        pose.popPose();
    }
}

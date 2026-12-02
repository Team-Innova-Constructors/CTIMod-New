package com.hoshino.cti.mixin.MowzieMixin;

import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieGeoBone;
import com.bobmowzie.mowziesmobs.client.render.MMRenderType;
import com.bobmowzie.mowziesmobs.client.render.entity.MowzieGeoEntityRenderer;
import com.bobmowzie.mowziesmobs.client.render.entity.RenderSunstrike;
import com.bobmowzie.mowziesmobs.client.render.entity.RenderUmvuthi;
import com.bobmowzie.mowziesmobs.server.entity.umvuthana.EntityUmvuthi;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;
import com.mojang.math.Quaternion;
import com.mojang.math.Vector3d;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import software.bernie.geckolib3.model.AnimatedGeoModel;

import static com.bobmowzie.mowziesmobs.client.render.entity.RenderUmvuthi.drawBurst;

@Mixin(value = RenderUmvuthi.class,remap = false)
public abstract class RenderUmvuthiMixin extends MowzieGeoEntityRenderer<EntityUmvuthi> {

    protected RenderUmvuthiMixin(EntityRendererProvider.Context renderManager, AnimatedGeoModel<EntityUmvuthi> modelProvider) {
        super(renderManager, modelProvider);
    }
    @Inject(method = "render(Lcom/bobmowzie/mowziesmobs/server/entity/umvuthana/EntityUmvuthi;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",at = @At("HEAD"),cancellable = true)
    private void cancelIfNull(EntityUmvuthi umvuthi, float entityYaw, float delta, PoseStack matrixStackIn, MultiBufferSource bufferIn, int packedLightIn, CallbackInfo ci){
        if (this.animatable==null) this.animatable = umvuthi;
    }
}

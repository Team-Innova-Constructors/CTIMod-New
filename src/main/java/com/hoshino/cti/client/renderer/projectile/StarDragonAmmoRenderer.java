package com.hoshino.cti.client.renderer.projectile;

import com.hoshino.cti.Cti;
import com.hoshino.cti.Entity.Projectiles.StarDragonAmmo;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class StarDragonAmmoRenderer extends EntityRenderer<StarDragonAmmo> {

    private final ItemRenderer itemRenderer;

    public StarDragonAmmoRenderer(EntityRendererProvider.Context pContext) {
        super(pContext);
        this.itemRenderer = pContext.getItemRenderer();
    }

    @Override
    public void render(StarDragonAmmo pEntity, float pEntityYaw, float pPartialTick, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) {
        if (pEntity.hasArrived()) return;
        if (pEntity.tickCount >= 2 || !(this.entityRenderDispatcher.camera.getEntity().distanceToSqr(pEntity) < 12.25D)) {
            pPoseStack.pushPose();
            float age = pEntity.tickCount + pPartialTick;
            float scale = 5f + 0.25f * (float) Math.sin(age * 0.45);
            pPoseStack.scale(scale, scale, scale);
            pPoseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
            pPoseStack.mulPose(Vector3f.YP.rotationDegrees(180.0F));
            pPoseStack.mulPose(Vector3f.ZP.rotationDegrees(age * 5f));
            this.itemRenderer.renderStatic(pEntity.getItem(), ItemTransforms.TransformType.GROUND, net.minecraft.client.renderer.LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, pPoseStack, pBuffer, pEntity.getId());
            pPoseStack.popPose();
            super.render(pEntity, pEntityYaw, pPartialTick, pPoseStack, pBuffer, pPackedLight);
        }
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(StarDragonAmmo starDargonAmmo) {
        return Cti.getResource("textures/item/projectile/star_dragon_ammo.png");
    }
}

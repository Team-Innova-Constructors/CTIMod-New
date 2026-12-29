package com.hoshino.cti.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.client.renderer.LightTexture;
import lombok.Getter;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

@Getter
public class StarFallParticle extends TextureSheetParticle {
    private final Vec3 origin;
    private final float speed;
    private final float maxRadius;
    private float currentRadius;

    public StarFallParticle(ClientLevel pLevel, double pX, double pY, double pZ, int alpha, int color, float speed, float size, float maxRadius, Vec3 origin) {
        super(pLevel, pX, pY, pZ);
        this.lifetime = speed > 0 ? Math.max(1, Mth.ceil(maxRadius / speed)) : 80;
        float r = (color >> 16) & 0xFF;
        float g = (color >> 8) & 0xFF;
        float b = color & 0xFF;
        this.setColor(r / 255f, g / 255f, b / 255f);
        this.hasPhysics = false;
        this.origin = origin;
        this.speed = speed;
        this.maxRadius = maxRadius;
        this.currentRadius = 0;
        this.quadSize = size;
        this.alpha = Mth.clamp(alpha, 0, 1);
        for (int i = 0; i < 48; i++) {
            double angle = i * Math.PI / 24;
            double radial = i % 2 == 0 ? 0.62 : 0.24;
            pLevel.addParticle(ParticleTypes.END_ROD, true, pX, pY, pZ,
                    Math.cos(angle) * radial, 0.08 + random.nextDouble() * (0.85 - radial), Math.sin(angle) * radial);
        }
        pLevel.addParticle(ParticleTypes.FLASH, true, pX, pY + 0.6, pZ, 0, 0, 0);
    }

    @Override
    public boolean shouldCull() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        currentRadius = Math.min(maxRadius, age * speed);
    }

    @Override
    public void render(@NotNull VertexConsumer pBuffer, Camera camera, float partial) {
        Vec3 pos = camera.getPosition();
        float cx = (float) (x - pos.x);
        float cy = (float) (y - pos.y);
        float cz = (float) (z - pos.z);
        float radius = Math.min(maxRadius, currentRadius + partial * speed);
        float time = age + partial;
        float opacity = alpha;
        alpha = opacity * Mth.clamp((lifetime - time) / 20f, 0f, 1f);
        renderRing(pBuffer, cx, cy, cz, radius);
        if (time < 16) {
            alpha = opacity * (1 - time / 16f);
            renderRing(pBuffer, cx, cy + 0.12f, cz, 10 * (1 - alpha * alpha));
        }
        alpha = opacity;
    }

    private void renderRing(VertexConsumer pBuffer, float x, float y, float z, float radius) {
        float u0 = getU0(), u1 = getU1(), v0 = getV0(), v1 = getV1();
        int packedLight = LightTexture.FULL_BRIGHT;
        addVertex(pBuffer, x - radius, y, z - radius, u1, v1, packedLight);
        addVertex(pBuffer, x - radius, y, z + radius, u1, v0, packedLight);
        addVertex(pBuffer, x + radius, y, z + radius, u0, v0, packedLight);
        addVertex(pBuffer, x + radius, y, z - radius, u0, v1, packedLight);
        addVertex(pBuffer, x + radius, y, z - radius, u0, v1, packedLight);
        addVertex(pBuffer, x + radius, y, z + radius, u0, v0, packedLight);
        addVertex(pBuffer, x - radius, y, z + radius, u1, v0, packedLight);
        addVertex(pBuffer, x - radius, y, z - radius, u1, v1, packedLight);
    }

    private void addVertex(VertexConsumer buffer, float x, float y, float z, float u, float v, int light) {
        buffer.vertex(x, y, z)
                .uv(u, v)
                .color(this.rCol, this.gCol, this.bCol, this.alpha)
                .uv2(light)
                .endVertex();
    }

    @Override
    public @NotNull ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}

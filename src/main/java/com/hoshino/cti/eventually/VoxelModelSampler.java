package com.hoshino.cti.eventually;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Vector3f;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.List;

// Consume only the base model's quads. No second entity render, layers or texture readback.
final class VoxelModelSampler implements VertexConsumer {
    private record Point(float x, float y, float z, float u, float v) {
        float distance(Point b) {
            return Mth.sqrt(Mth.square(x-b.x) + Mth.square(y-b.y) + Mth.square(z-b.z));
        }
    }

    private final List<Point> vertices = new ArrayList<>();
    private float x, y, z, u, v;

    static <T extends LivingEntity> boolean sample(T mob, VoxelBurst burst, int limit) {
        var mc = Minecraft.getInstance();
        if (!(mc.getEntityRenderDispatcher().getRenderer(mob) instanceof LivingEntityRenderer<?, ?> raw))
            return false;
        @SuppressWarnings("unchecked")
        var renderer = (LivingEntityRenderer<T, ?>) raw;
        var model = renderer.getModel();
        float partial = mc.getFrameTime();
        float yaw = Mth.rotLerp(partial, mob.yBodyRotO, mob.yBodyRot);
        float head = Mth.rotLerp(partial, mob.yHeadRotO, mob.yHeadRot);
        float speed = mob.isPassenger() ? 0 : Mth.lerp(partial, mob.animationSpeedOld, mob.animationSpeed);
        float step = (mob.animationPosition - mob.animationSpeed * (1 - partial)) * (mob.isBaby() ? 3 : 1);
        var pose = new PoseStack();
        pose.mulPose(Vector3f.YP.rotationDegrees(180 - yaw));
        pose.scale(-mob.getScale(), -mob.getScale(), mob.getScale());
        pose.translate(0, -1.501, 0);
        var sink = new VoxelModelSampler();
        boolean young = model.young, riding = model.riding;
        float attack = model.attackTime;
        try {
            model.young = mob.isBaby();
            model.riding = mob.isPassenger();
            model.attackTime = mob.getAttackAnim(partial);
            model.prepareMobModel(mob, step, speed, partial);
            model.setupAnim(mob, step, Math.min(speed, 1), mob.tickCount + partial,
                    Mth.wrapDegrees(head - yaw), mob.getViewXRot(partial));
            model.renderToBuffer(pose, sink, 0, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        } finally {
            model.young = young;
            model.riding = riding;
            model.attackTime = attack;
        }
        var texture = renderer.getTextureLocation(mob);
        if (texture == null || !sink.voxelize(burst, limit)) return false;
        burst.texture = texture;
        return true;
    }

    private boolean voxelize(VoxelBurst burst, int limit) {
        int n = vertices.size();
        if (n == 0 || n >= 8192 || n % 4 != 0) return false;
        float bottom = Float.MAX_VALUE, top = -Float.MAX_VALUE, area = 0;
        for (int i = 0; i < n; i += 4) {
            Point a = vertices.get(i);
            area += a.distance(vertices.get(i+1)) * a.distance(vertices.get(i+3));
        }
        for (Point p : vertices) {
            if (!Float.isFinite(p.x+p.y+p.z+p.u+p.v)) return false;
            bottom = Math.min(bottom, p.y);
            top = Math.max(top, p.y);
        }
        if (!(area > 0) || !Float.isFinite(area) || top-bottom < 0.01F) return false;
        float scale = Mth.clamp(burst.target.height() / (top-bottom), 0.4F, 4F);
        float cell = Mth.sqrt(area / (limit * 1.45F));
        float mid = (bottom + top) / 2;
        var occupied = new LongOpenHashSet(limit * 2);
        // Sample all six sides before reducing the count, so late parts (legs, wings) survive.
        for (int i = 0; i < n; i += 4) {
            Point a = vertices.get(i), b = vertices.get(i+1), d = vertices.get(i+3);
            int cols = Mth.clamp(Math.round(a.distance(b)/cell), 1, 32);
            int rows = Mth.clamp(Math.round(a.distance(d)/cell), 1, 32);
            for (int j = 0; j < cols; j++) for (int k = 0; k < rows; k++) {
                float s = (j+0.5F)/cols, t = (k+0.5F)/rows;
                int ix = Mth.floor((a.x+s*(b.x-a.x)+t*(d.x-a.x))/cell);
                int iy = Mth.floor((a.y+s*(b.y-a.y)+t*(d.y-a.y)-mid)/cell);
                int iz = Mth.floor((a.z+s*(b.z-a.z)+t*(d.z-a.z))/cell);
                if (!occupied.add(BlockPos.asLong(ix,iy,iz))) continue;
                float size = cell * scale;
                burst.add((ix+0.5F)*size, (iy+0.5F)*size, (iz+0.5F)*size, size,
                        a.u+s*(b.u-a.u)+t*(d.u-a.u), a.v+s*(b.v-a.v)+t*(d.v-a.v));
            }
        }
        return !burst.parts.isEmpty();
    }

    public VertexConsumer vertex(double x, double y, double z) {
        this.x = (float)x;
        this.y = (float)y;
        this.z = (float)z;
        return this;
    }
    public VertexConsumer uv(float u, float v) { this.u = u; this.v = v; return this; }
    public void endVertex() {
        if (vertices.size() < 8192) vertices.add(new Point(x,y,z,u,v));
    }
    public VertexConsumer color(int r,int g,int b,int a) { return this; }
    public VertexConsumer overlayCoords(int u,int v) { return this; }
    public VertexConsumer uv2(int u,int v) { return this; }
    public VertexConsumer normal(float x,float y,float z) { return this; }
    public void defaultColor(int r,int g,int b,int a) {}
    public void unsetDefaultColor() {}
}

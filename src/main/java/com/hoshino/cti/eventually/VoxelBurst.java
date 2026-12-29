package com.hoshino.cti.eventually;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix4f;
import com.mojang.logging.LogUtils;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

final class VoxelBurst {
    private static final ResourceLocation WHITE = new ResourceLocation("textures/block/white_concrete.png");
    private static final int[] FACES = {0,4,6,2, 1,3,7,5, 0,1,5,4, 2,6,7,3, 0,2,3,1, 4,5,7,6};
    private static final float[] SHADE = {0.76F,0.89F,0.57F,1,0.69F,0.94F};
    private record Part(float x,float y,float z,float size,float u,float v,
                        float dx,float dy,float dz,float spin,float delay) {}

    final DeletionPacket target;
    final long start;
    final ArrayList<Part> parts = new ArrayList<>();
    ResourceLocation texture = WHITE;
    final AABB bounds;
    private final Random random;
    private final float[] corners = new float[24];

    VoxelBurst(DeletionPacket target, long start, LivingEntity mob, int limit) {
        this.target = target;
        this.start = start;
        random = new Random(target.id());
        boolean sampled = false;
        if (mob != null) {
            try {
                sampled = VoxelModelSampler.sample(mob, this, limit);
            } catch (RuntimeException ex) {
                LogUtils.getLogger().debug("Cannot sample model for {}", mob.getType(), ex);
            }
        }
        if (!sampled) {
            parts.clear();
            float w = Mth.clamp(target.width(), 0.25F, 8), h = Mth.clamp(target.height(), 0.25F, 12);
            float size = (float)Math.cbrt(w*w*h/limit);
            int side = Math.max(1, Math.round(w/size)), rows = Math.max(1, Math.round(h/size));
            for (int x=0; x<side; x++) for (int z=0; z<side; z++) for (int y=0; y<rows; y++)
                add((x+0.5F-side/2F)*size, (y+0.5F-rows/2F)*size, (z+0.5F-side/2F)*size, size, 0.5F, 0.5F);
        }
        if (parts.size() > limit) {
            Collections.shuffle(parts, random);
            parts.subList(limit, parts.size()).clear();
        }
        float radius = 0;
        for (Part p : parts)
            radius = Math.max(radius, Math.max(Math.abs(p.x), Math.max(Math.abs(p.y), Math.abs(p.z))) + p.size);
        bounds = new AABB(target.x(),target.y(),target.z(),target.x(),target.y(),target.z()).inflate(radius+4);
    }

    void add(float x,float y,float z,float size,float u,float v) {
        float dx = x + (random.nextFloat()-0.5F)*target.width();
        float dy = y + (random.nextFloat()-0.5F)*target.height()*0.55F;
        float dz = z + (random.nextFloat()-0.5F)*target.width();
        float speed = (0.7F+random.nextFloat()*1.4F)*(target.strike()?1.35F:0.85F)
                / Math.max(0.01F, Mth.sqrt(dx*dx+dy*dy+dz*dz));
        parts.add(new Part(x,y,z,size,u,v,dx*speed,dy*speed,dz*speed,
                (random.nextFloat()-0.5F)*12,random.nextFloat()*3));
    }

    void draw(Matrix4f matrix, VertexConsumer out, float age) {
        for (Part p : parts) {
            float t = Mth.clamp((age-1-p.delay)/16, 0, 1);
            if (t >= 1) continue;
            float travel = 1-(1-t)*(1-t)*(1-t);
            float x = p.x+p.dx*travel, y = p.y+p.dy*travel+0.6F*t, z = p.z+p.dz*travel;
            float half = p.size*0.48F*(1-t*t);
            float a = p.spin*t, c = Mth.cos(a), s = Mth.sin(a);
            float b = a*0.61F, cb = Mth.cos(b), sb = Mth.sin(b);
            for (int i=0; i<8; i++) {
                float u = (i&1)==0 ? -half : half, v = (i&2)==0 ? -half : half, w = (i&4)==0 ? -half : half;
                float depth = v*sb+w*cb;
                corners[3*i] = x+u*c+depth*s;
                corners[3*i+1] = y+v*cb-w*sb;
                corners[3*i+2] = z+depth*c-u*s;
            }
            float tint = texture == WHITE ? 0.13F : 1-t;
            for (int f=0; f<6; f++) {
                int red = (int)(255*SHADE[f]*(1-t*t));
                int green = (int)(red*tint);
                for (int j=0; j<4; j++) {
                    int k = 3*FACES[f*4+j];
                    out.vertex(matrix,corners[k],corners[k+1],corners[k+2]).color(red,green,green,255)
                            .uv(p.u,p.v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT)
                            .normal(0,1,0).endVertex();
                }
            }
        }
    }
}

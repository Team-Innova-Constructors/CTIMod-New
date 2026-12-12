package com.hoshino.cti.client.renderer.projectile;

import com.hoshino.cti.Entity.Projectiles.RadianceFlareEntity;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Matrix4f;
import net.minecraft.Util;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.opengl.GL11;

/**
 * 耀斑光柱渲染器。
 * <p>
 * 柱体根部固定在实体出生点（本地坐标系原点），目标位置由实体同步过来。整段演出一共三个阶段：
 * <ol>
 *     <li>蓄能（{@link RadianceFlareEntity#CHARGE_TICKS} tick）：只在射出点画一个越聚越亮的光球和扩散光环，
 *         还没有光束——先把“射出口”亮出来；</li>
 *     <li>发射（{@link RadianceFlareEntity#FLY_TICKS} tick）：光束从前端一点点射出去，同时由细变粗，
 *         到达目标后继续越过 {@link RadianceFlareEntity#OVERSHOOT_DISTANCE} 格，并在穿过目标的位置炸开一圈光；</li>
 *     <li>停滞 + 淡出（{@link RadianceFlareEntity#HOLD_TICKS} + {@link RadianceFlareEntity#FADE_TICKS} tick）。</li>
 * </ol>
 * 外观由四层构成：外层暖黄光晕、主体黄色柱面、近白色亮芯、两条反向旋转的光带，
 * 外加沿柱体流动的光环；所有半径都乘 {@link #THICKNESS}（整体粗细倍率）。
 */
public class RadianceBeamRenderer extends EntityRenderer<RadianceFlareEntity> {
    /** 整体粗细倍率，1.0 是原始粗细。 */
    private static final float THICKNESS = 0.25F;

    /** 颜色：外层暖黄。 */
    private static final int OUTER_R = 255, OUTER_G = 188, OUTER_B = 56;
    /** 颜色：主体金黄。 */
    private static final int BODY_R = 255, BODY_G = 214, BODY_B = 96;
    /** 颜色：亮芯淡黄白。 */
    private static final int CORE_R = 255, CORE_G = 248, CORE_B = 214;
    /** 颜色：炽白。 */
    private static final int HOT_R = 255, HOT_G = 255, HOT_B = 246;

    private static final RenderType BEAM_TYPE = RenderType.create(
            "cti_radiance_beam",
            DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS,
            256,
            false,
            true,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(GameRenderer::getPositionColorShader))
                    .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                    .setCullState(RenderStateShard.NO_CULL)
                    .setWriteMaskState(new RenderStateShard.WriteMaskStateShard(true, false))
                    .createCompositeState(false)
    );

    /**
     * 透过方块也能看到的虚影层：关闭深度测试，只画外发光，
     * 让光柱被地形挡住时也保留一点光感（类似信标光柱）。
     */
    private static final RenderType BEAM_THROUGH_TYPE = RenderType.create(
            "cti_radiance_beam_through",
            DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS,
            256,
            false,
            true,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(GameRenderer::getPositionColorShader))
                    .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                    .setCullState(RenderStateShard.NO_CULL)
                    .setWriteMaskState(new RenderStateShard.WriteMaskStateShard(true, false))
                    .setDepthTestState(new RenderStateShard.DepthTestStateShard("always", GL11.GL_ALWAYS))
                    .createCompositeState(false)
    );

    public RadianceBeamRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public ResourceLocation getTextureLocation(RadianceFlareEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }

    @Override
    public boolean shouldRender(RadianceFlareEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        // 光柱的长度远超实体自身的包围盒，交给实体的 shouldRenderAtSqrDistance 控制距离即可
        return true;
    }

    @Override
    public void render(RadianceFlareEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight) {
        float age = entity.tickCount + partialTick;
        if (age < 0.0F || !(bufferSource instanceof MultiBufferSource.BufferSource batch)) {
            return;
        }

        Matrix4f matrix = poseStack.last().pose();
        Vec3 origin = Vec3.ZERO;
        Vec3 end = resolveEnd(entity, partialTick);
        Vec3 aim = end.lengthSqr() > 1.0E-6D ? end.normalize() : new Vec3(0.0D, 1.0D, 0.0D);
        Vec3[] perp = basis(aim);
        long time = Util.getMillis();

        float fadeStart = RadianceFlareEntity.CHARGE_TICKS + RadianceFlareEntity.FLY_TICKS
                + RadianceFlareEntity.HOLD_TICKS;
        float fade = Mth.clamp((age - fadeStart) / RadianceFlareEntity.FADE_TICKS, 0.0F, 1.0F);
        float alpha = 1.0F - fade;
        if (alpha <= 0.02F) {
            return;
        }

        float flyAge = age - RadianceFlareEntity.CHARGE_TICKS;
        if (flyAge < 0.0F) {
            // 阶段一：射出点先亮起来，此时还没有光束
            drawMuzzle(batch.getBuffer(BEAM_TYPE), matrix, origin, aim, perp, age);
            batch.endBatch(BEAM_TYPE);
            return;
        }

        // 阶段二：发射。前端从射出点推进，越过目标中心后继续延伸 OVERSHOOT 格
        float progress = RadianceFlareEntity.fireProgress(flyAge);
        float distance = (float) end.length();
        float fullLength = distance + (float) RadianceFlareEntity.OVERSHOOT_DISTANCE;
        float length = fullLength * progress;
        Vec3 tip = origin.add(aim.scale(length));

        float radius = (0.10F + 0.52F * progress) * THICKNESS;
        float holdAge = flyAge - RadianceFlareEntity.FLY_TICKS;
        if (holdAge > 0.0F) {
            radius *= 1.0F + 0.12F * Mth.clamp(holdAge / RadianceFlareEntity.HOLD_TICKS, 0.0F, 1.0F);
        }
        radius *= 1.0F + fade * 0.65F;

        VertexConsumer buffer = batch.getBuffer(BEAM_TYPE);
        if (length > 0.05F) {
            float spin = (time % 60000L) / 1000.0F * 5.5F;

            // 外层光晕 / 主体柱面 / 亮芯
            tube(buffer, matrix, tip, origin, perp[0], perp[1], radius * 1.55F, 18,
                    OUTER_R, OUTER_G, OUTER_B, (int) (46.0F * alpha));
            tube(buffer, matrix, tip, origin, perp[0], perp[1], radius, 14,
                    BODY_R, BODY_G, BODY_B, (int) (128.0F * alpha));
            tube(buffer, matrix, tip, origin, perp[0], perp[1], radius * 0.46F, 10,
                    CORE_R, CORE_G, CORE_B, (int) (196.0F * alpha));

            // 两条反向旋转的光带
            helix(buffer, matrix, origin, aim, perp[0], perp[1], radius * 0.98F, spin, length,
                    BODY_R, BODY_G, BODY_B, (int) (150.0F * alpha));
            helix(buffer, matrix, origin, aim, perp[0], perp[1], radius * 0.76F, -spin * 1.25F + 2.1F, length,
                    HOT_R, HOT_G, HOT_B, (int) (120.0F * alpha));

            // 沿柱体流向目标的光环
            for (int i = 0; i < 3; i++) {
                float t = ((time % 1600L) / 1600.0F + i / 3.0F) % 1.0F;
                Vec3 center = origin.add(aim.scale(length * t));
                ring(buffer, matrix, center, perp[0], perp[1], radius * 0.52F, radius * 1.06F, 14,
                        HOT_R, HOT_G, HOT_B, (int) (90.0F * alpha * (1.0F - 0.4F * t)));
            }

            // 射出点与前端的光斑
            disc(buffer, matrix, origin, perp[0], perp[1], radius * 0.95F, 12,
                    HOT_R, HOT_G, HOT_B, (int) (140.0F * alpha));
            disc(buffer, matrix, tip, perp[0], perp[1], radius * 1.30F, 14,
                    CORE_R, CORE_G, CORE_B, (int) (150.0F * alpha));
        } else {
            // 刚发射的第一帧：只剩射出点的光点
            disc(buffer, matrix, origin, perp[0], perp[1], 0.09F, 10,
                    HOT_R, HOT_G, HOT_B, (int) (200.0F * alpha));
        }

        // 射出点光环：一圈圈从射出点向外扩散的光环，贯穿整段演出（而不是套在目标身上）
        if (length > 0.05F) {
            float pulse = ((time % 1200L) / 1200.0F);
            for (int i = 0; i < 3; i++) {
                float phase = (pulse + i / 3.0F) % 1.0F;
                float r = (0.20F + 0.85F * phase) * (1.0F + fade * 0.5F);
                ring(buffer, matrix, origin, perp[0], perp[1], r * 0.82F, r, 20,
                        OUTER_R, OUTER_G, OUTER_B, (int) (150.0F * (1.0F - phase) * alpha));
            }
            // 贴着射出点常驻的一圈亮环
            ring(buffer, matrix, origin, perp[0], perp[1], radius * 1.15F, radius * 1.65F, 20,
                    HOT_R, HOT_G, HOT_B, (int) (130.0F * alpha));

            // 刚发射时射出点炸开的光环
            if (flyAge < 6.0F) {
                float k = Mth.clamp(flyAge / 6.0F, 0.0F, 1.0F);
                float r = 0.15F + 0.75F * k;
                ring(buffer, matrix, origin, perp[0], perp[1], r * 0.75F, r, 18,
                        HOT_R, HOT_G, HOT_B, (int) (190.0F * (1.0F - k)));
            }
        }

        // 穿透虚影：被地形挡住时仍能看见光柱的轮廓（关闭深度测试，只画一层低透明度发光）
        if (length > 0.05F) {
            VertexConsumer ghost = batch.getBuffer(BEAM_THROUGH_TYPE);
            int ghostAlpha = (int) (54.0F * alpha);
            tube(ghost, matrix, tip, origin, perp[0], perp[1], radius * 1.55F, 14,
                    OUTER_R, OUTER_G, OUTER_B, ghostAlpha);
            tube(ghost, matrix, tip, origin, perp[0], perp[1], radius * 0.50F, 10,
                    CORE_R, CORE_G, CORE_B, ghostAlpha);
            batch.endBatch(BEAM_THROUGH_TYPE);
        }
        batch.endBatch(BEAM_TYPE);
    }

    /**
     * 蓄能阶段的射出点：一个越聚越亮的光球 + 向外扩散的光环 + 一小截指向目标的枪口焰。
     */
    private static void drawMuzzle(VertexConsumer buffer, Matrix4f matrix, Vec3 origin, Vec3 aim, Vec3[] perp, float age) {
        float t = Mth.clamp(age / RadianceFlareEntity.CHARGE_TICKS, 0.0F, 1.0F);
        float glow = 0.30F + 0.70F * t;
        float core = 0.045F + 0.075F * t;

        // 三个互相垂直的圆盘，看起来像一个正在蓄能的小光球
        disc(buffer, matrix, origin, perp[0], perp[1], core, 12,
                HOT_R, HOT_G, HOT_B, (int) (200.0F * glow));
        disc(buffer, matrix, origin, aim, perp[0], core * 0.9F, 12,
                CORE_R, CORE_G, CORE_B, (int) (150.0F * glow));
        disc(buffer, matrix, origin, aim, perp[1], core * 0.9F, 12,
                CORE_R, CORE_G, CORE_B, (int) (150.0F * glow));

        // 不断向外扩散的光环
        for (int i = 0; i < 2; i++) {
            float phase = (t + i * 0.5F) % 1.0F;
            float r = 0.10F + 0.55F * phase;
            ring(buffer, matrix, origin, perp[0], perp[1], r * 0.86F, r, 16,
                    OUTER_R, OUTER_G, OUTER_B, (int) (120.0F * (1.0F - phase) * glow));
        }

        // 指向目标的一小截蓄能焰
        float spike = 0.18F + 0.35F * t;
        tube(buffer, matrix, origin.add(aim.scale(spike)), origin, perp[0], perp[1], core * 0.45F, 8,
                CORE_R, CORE_G, CORE_B, (int) (140.0F * glow));
    }

    /** 解析当前帧柱体末端的位置：优先跟着目标，目标消失后用最后一次记录的位置继续淡出。 */
    private static Vec3 resolveEnd(RadianceFlareEntity entity, float partialTick) {
        LivingEntity target = entity.getTargetEntity();
        if (target != null && target.isAlive()) {
            Vec3 world = target.getPosition(partialTick).add(0, target.getBbHeight() * 0.5D, 0);
            Vec3 local = world.subtract(entity.position());
            entity.setLastEnd(local);
            return local;
        }
        Vec3 last = entity.getLastEnd();
        return last != null ? last : new Vec3(0, 2, 0);
    }

    /** 由柱体轴向构造一组正交基，用于截面。 */
    private static Vec3[] basis(Vec3 axis) {
        Vec3 up = Math.abs(axis.y) > 0.99D ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 perp1 = axis.cross(up);
        if (perp1.lengthSqr() < 1.0E-6D) {
            perp1 = new Vec3(1, 0, 0);
        }
        perp1 = perp1.normalize();
        Vec3 perp2 = axis.cross(perp1).normalize();
        return new Vec3[]{perp1, perp2};
    }

    private static void tube(VertexConsumer buffer, Matrix4f matrix, Vec3 start, Vec3 end, Vec3 perp1, Vec3 perp2,
                             float radius, int sides, int r, int g, int b, int alpha) {
        int tipAlpha = Math.min(255, alpha + 24);
        for (int i = 0; i < sides; i++) {
            double a1 = (i / (double) sides) * Math.PI * 2.0D;
            double a2 = ((i + 1) / (double) sides) * Math.PI * 2.0D;
            Vec3 o1 = perp1.scale(Math.cos(a1) * radius).add(perp2.scale(Math.sin(a1) * radius));
            Vec3 o2 = perp1.scale(Math.cos(a2) * radius).add(perp2.scale(Math.sin(a2) * radius));
            quad(buffer, matrix,
                    start.add(o1), start.add(o2), end.add(o2), end.add(o1),
                    r, g, b, alpha, tipAlpha);
        }
    }

    /**
     * 螺旋光带：沿柱体绕两圈，两端收窄（透明度更低），避免生硬的切面。
     */
    private static void helix(VertexConsumer buffer, Matrix4f matrix, Vec3 origin, Vec3 axis, Vec3 perp1, Vec3 perp2,
                              float radius, float spin, float length, int r, int g, int b, int alpha) {
        int segments = Math.max(8, (int) (length * 3.0F));
        double twists = Math.PI * 2.0D * 2.0D;
        double halfWidth = Math.max(0.012F, radius * 0.22F);

        for (int i = 0; i < segments; i++) {
            double t1 = i / (double) segments;
            double t2 = (i + 1) / (double) segments;
            double a1 = spin + t1 * twists;
            double a2 = spin + t2 * twists;

            Vec3 c1 = origin.add(axis.scale(length * t1));
            Vec3 c2 = origin.add(axis.scale(length * t2));

            Vec3 radial1 = perp1.scale(Math.cos(a1)).add(perp2.scale(Math.sin(a1)));
            Vec3 radial2 = perp1.scale(Math.cos(a2)).add(perp2.scale(Math.sin(a2)));
            Vec3 tangent1 = perp1.scale(-Math.sin(a1)).add(perp2.scale(Math.cos(a1)));
            Vec3 tangent2 = perp1.scale(-Math.sin(a2)).add(perp2.scale(Math.cos(a2)));

            Vec3 p1 = c1.add(radial1.scale(radius)).subtract(tangent1.scale(halfWidth));
            Vec3 p2 = c1.add(radial1.scale(radius)).add(tangent1.scale(halfWidth));
            Vec3 p3 = c2.add(radial2.scale(radius)).add(tangent2.scale(halfWidth));
            Vec3 p4 = c2.add(radial2.scale(radius)).subtract(tangent2.scale(halfWidth));

            int a = (int) (alpha * Math.min(1.0D, Math.min(t1, 1.0D - t1) * 5.0D + 0.30D));
            quad(buffer, matrix, p1, p2, p3, p4, r, g, b, a);
        }
    }

    /** 垂直于柱体轴线的圆环（内径/外径之间的一段环带）。 */
    private static void ring(VertexConsumer buffer, Matrix4f matrix, Vec3 center, Vec3 perp1, Vec3 perp2,
                             float inner, float outer, int sides, int r, int g, int b, int alpha) {
        for (int i = 0; i < sides; i++) {
            double a1 = (i / (double) sides) * Math.PI * 2.0D;
            double a2 = ((i + 1) / (double) sides) * Math.PI * 2.0D;
            Vec3 d1 = perp1.scale(Math.cos(a1)).add(perp2.scale(Math.sin(a1)));
            Vec3 d2 = perp1.scale(Math.cos(a2)).add(perp2.scale(Math.sin(a2)));
            quad(buffer, matrix,
                    center.add(d1.scale(inner)), center.add(d2.scale(inner)),
                    center.add(d2.scale(outer)), center.add(d1.scale(outer)),
                    r, g, b, alpha);
        }
    }

    /** 垂直于柱体轴线的实心圆盘。 */
    private static void disc(VertexConsumer buffer, Matrix4f matrix, Vec3 center, Vec3 perp1, Vec3 perp2,
                             float radius, int sides, int r, int g, int b, int alpha) {
        ring(buffer, matrix, center, perp1, perp2, 0.0F, radius, sides, r, g, b, alpha);
    }

    private static void quad(VertexConsumer buffer, Matrix4f matrix, Vec3 v1, Vec3 v2, Vec3 v3, Vec3 v4,
                             int r, int g, int b, int alpha) {
        quad(buffer, matrix, v1, v2, v3, v4, r, g, b, alpha, alpha);
    }

    /** 四个顶点组成一个四边形；前两个顶点用 startAlpha，后两个用 endAlpha。 */
    private static void quad(VertexConsumer buffer, Matrix4f matrix, Vec3 v1, Vec3 v2, Vec3 v3, Vec3 v4,
                             int r, int g, int b, int startAlpha, int endAlpha) {
        vertex(buffer, matrix, v1, r, g, b, startAlpha);
        vertex(buffer, matrix, v2, r, g, b, startAlpha);
        vertex(buffer, matrix, v3, r, g, b, endAlpha);
        vertex(buffer, matrix, v4, r, g, b, endAlpha);
    }

    private static void vertex(VertexConsumer buffer, Matrix4f matrix, Vec3 v, int r, int g, int b, int alpha) {
        buffer.vertex(matrix, (float) v.x, (float) v.y, (float) v.z)
                .color(clamp(r), clamp(g), clamp(b), clamp(alpha))
                .endVertex();
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }
}

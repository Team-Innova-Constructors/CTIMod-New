package com.hoshino.cti.eventually;

import com.hoshino.cti.Cti;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Mod.EventBusSubscriber(modid = Cti.MOD_ID, value = Dist.CLIENT)
public final class EventuallyClient {
    private static final RenderType EFFECT = RenderType.create("cti_eventually",
            DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 4096, false, false,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(GameRenderer::getPositionColorShader))
                    .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                    .setCullState(RenderStateShard.NO_CULL)
                    .setWriteMaskState(new RenderStateShard.WriteMaskStateShard(true, false))
                    .createCompositeState(false));
    private static final MultiBufferSource.BufferSource BUFFER = MultiBufferSource.immediate(new BufferBuilder(65536));
    private static final List<AbstractClientPlayer> WEARERS = new ArrayList<>();
    private static final Map<Integer, Long> FLASHES = new LinkedHashMap<>();
    private static final Map<Integer, VoxelBurst> BURSTS = new LinkedHashMap<>();
    private record MeteorBurst(DeletionPacket target, long start) {}
    private static final Map<Integer, MeteorBurst> METEORS = new LinkedHashMap<>();
    private static final int MAX_PARTS = 4200;
    private static long sampleTick;
    private static int samples;
    private static ClientLevel world;
    private static long nextSound;
    private static DeletionPacket sounding;

    private static void switchWorld(ClientLevel level) {
        if (world == level) return;
        world = level;
        WEARERS.clear();
        BURSTS.clear();
        METEORS.clear();
        samples = 0;
        FLASHES.clear();
        nextSound = 0;
        sounding = null;
    }

    static void flash(int playerId) {
        switchWorld(Minecraft.getInstance().level);
        if (world != null) FLASHES.put(playerId, world.getGameTime());
    }

    static void accept(DeletionPacket target) {
        switchWorld(Minecraft.getInstance().level);
        if (world == null || BURSTS.containsKey(target.id()) || METEORS.containsKey(target.id())) return;
        long now = world.getGameTime();
        if (target.meteor()) {
            if (METEORS.size() >= 32) METEORS.remove(METEORS.keySet().iterator().next());
            METEORS.put(target.id(), new MeteorBurst(target, now));
        } else {
            addBurst(target, now);
        }
        if (now < nextSound) return;
        nextSound = now + 10;
        sounding = target;
        // 高频碎裂、短促电击和低频收尾，同一批抹除只播放一次。
        world.playLocalSound(target.x(), target.y(), target.z(), SoundEvents.AMETHYST_BLOCK_BREAK,
                SoundSource.PLAYERS, 0.42F, 1.85F, false);
    }

    private static void addBurst(DeletionPacket target, long now) {
        if (now != sampleTick) {
            sampleTick = now;
            samples = 0;
        }
        double distance = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()
                .distanceToSqr(target.x(), target.y(), target.z());
        int limit = Mth.clamp((int)(168 * target.width() * target.height()), 50, 448);
        if (distance > 32*32) limit = Math.min(limit, 50);
        else if (distance > 16*16) limit = Math.min(limit, 112);
        int free = MAX_PARTS;
        for (var burst : BURSTS.values()) free -= burst.parts.size();
        if (target.strike()) {
            var iterator = BURSTS.values().iterator();
            while ((free < limit || BURSTS.size() >= 32) && iterator.hasNext()) {
                var old = iterator.next();
                if (!old.target.strike()) {
                    free += old.parts.size();
                    iterator.remove();
                }
            }
        }
        if (free < 24 || BURSTS.size() >= 32) return;
        var entity = world.getEntity(target.id());
        var mob = entity instanceof net.minecraft.world.entity.LivingEntity living
                && samples < (target.strike() ? 12 : 8) ? living : null;
        if (mob != null) samples++;
        BURSTS.put(target.id(), new VoxelBurst(target, now, mob, Math.min(limit, free)));
    }

    private static void updateSound(long now) {
        if (sounding == null) return;
        var t = sounding;
        long remaining = nextSound - now;
        if (remaining == 8 || remaining == 6) {
            world.playLocalSound(t.x(), t.y(), t.z(), SoundEvents.TRIDENT_RETURN,
                    SoundSource.PLAYERS, 0.26F, remaining == 8 ? 1.9F : 1.35F, false);
        } else if (remaining <= 2) {
            world.playLocalSound(t.x(), t.y(), t.z(), SoundEvents.END_PORTAL_FRAME_FILL,
                    SoundSource.PLAYERS, t.strike() ? 0.85F : 0.55F, 0.58F, false);
            sounding = null;
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        switchWorld(mc.level);
        if (world == null || mc.isPaused()) return;
        long now = world.getGameTime();
        updateSound(now);
        FLASHES.values().removeIf(start -> now - start >= 10);
        BURSTS.values().removeIf(b -> now - b.start >= 20);
        METEORS.values().removeIf(b -> now - b.start >= 20);
        WEARERS.clear();
        for (var player : world.players()) {
            if (player.isAlive() && !player.isInvisible() && !player.isSpectator()
                    && player.distanceToSqr(mc.gameRenderer.getMainCamera().getPosition()) < 48 * 48
                    && MoonFlash.wearsFull(player)) {
                WEARERS.add(player);
            }
        }
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || world == null
                || world != Minecraft.getInstance().level || (WEARERS.isEmpty() && BURSTS.isEmpty() && METEORS.isEmpty())) return;
        var camera = event.getCamera();
        var eye = camera.getPosition();
        var pose = event.getPoseStack();
        float partial = event.getPartialTick();
        long tick = world.getGameTime();
        var out = BUFFER.getBuffer(EFFECT);
        for (var player : WEARERS) {
            if ((player == camera.getEntity() && !camera.isDetached()) || player.isSleeping()
                    || !event.getFrustum().isVisible(player.getBoundingBox().inflate(1))) continue;
            var center = player.getPosition(partial).subtract(eye);
            float yaw = Mth.rotLerp(partial, player.yBodyRotO, player.yBodyRot) * Mth.DEG_TO_RAD;
            pose.pushPose();
            pose.translate(center.x, center.y + player.getBbHeight() * 0.68, center.z);
            Long start = FLASHES.get(player.getId());
            float fade = start == null ? 0 : Mth.clamp(1 - (tick - start + partial) / 10F, 0, 1);
            MoonHalo.draw(pose, out, camera, yaw, tick % 240 + partial, fade * fade);
            pose.popPose();
        }
        for (MeteorBurst burst : METEORS.values()) {
            var t = burst.target;
            pose.pushPose();
            pose.translate(t.x() - eye.x, t.y() - eye.y, t.z() - eye.z);
            pose.mulPose(camera.rotation());
            ErrorBurst.draw(pose.last().pose(), out, t, tick - burst.start + partial);
            pose.popPose();
        }
        BUFFER.endBatch(EFFECT);
        for (VoxelBurst burst : BURSTS.values()) {
            if (!event.getFrustum().isVisible(burst.bounds)) continue;
            var t = burst.target;
            pose.pushPose();
            pose.translate(t.x() - eye.x, t.y() - eye.y, t.z() - eye.z);
            burst.draw(pose.last().pose(), BUFFER.getBuffer(RenderType.entityCutout(burst.texture)),
                    tick - burst.start + partial);
            pose.popPose();
        }
        BUFFER.endBatch();
    }
}

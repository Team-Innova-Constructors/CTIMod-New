package com.hoshino.cti.netwrok;

import com.hoshino.cti.Cti;
import com.hoshino.cti.eventually.DeletionPacket;
import com.hoshino.cti.eventually.MoonFlash;
import com.hoshino.cti.netwrok.packet.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;


public class CtiPacketHandler {
    /**
     * 网络协议版本：新增/删除包、调整注册顺序或修改任一包的编解码字段时必须递增，
     * 握手阶段会据此拒绝版本不一致的客户端，避免连入后收到未知包 id 或按错误字段顺序解码而报错断线。
     * 2：新增 PHealthSyncS2C，PMachineEnergySync 结构变更。
     * 5：新增 PRadianceOverloadC2S（掣光过载快捷键）。
     * 6：新增 DeletionPacket（终焉抹除特效）。
     * 7：新增 MoonFlash（盈满击杀闪光）。
     * 8：DeletionPacket 区分天瀑陨石与终焉。
     */
    private static final String PROTOCOL_VERSION = "8";
    public static SimpleChannel INSTANCE;
    static int id = 0;

    public static void init() {
        INSTANCE = NetworkRegistry.ChannelBuilder.named(new ResourceLocation(Cti.MOD_ID, "cti_message"))
                .networkProtocolVersion(() -> PROTOCOL_VERSION)
                .clientAcceptedVersions(PROTOCOL_VERSION::equals)
                .serverAcceptedVersions(PROTOCOL_VERSION::equals)
                .simpleChannel();
        INSTANCE.messageBuilder(PIonizeValueSync.class, id++, NetworkDirection.PLAY_TO_CLIENT).decoder(PIonizeValueSync::new).encoder(PIonizeValueSync::toByte).consumerMainThread(PIonizeValueSync::handle).add();
        INSTANCE.messageBuilder(PScorchValueSync.class, id++, NetworkDirection.PLAY_TO_CLIENT).decoder(PScorchValueSync::new).encoder(PScorchValueSync::toByte).consumerMainThread(PScorchValueSync::handle).add();
        INSTANCE.messageBuilder(PFrozenValueSync.class, id++, NetworkDirection.PLAY_TO_CLIENT).decoder(PFrozenValueSync::new).encoder(PFrozenValueSync::toByte).consumerMainThread(PFrozenValueSync::handle).add();
        INSTANCE.messageBuilder(PMachineEnergySync.class, id++, NetworkDirection.PLAY_TO_CLIENT).decoder(PMachineEnergySync::new).encoder(PMachineEnergySync::toByte).consumerMainThread(PMachineEnergySync::handle).add();
        INSTANCE.messageBuilder(PMachineFluidSync.class, id++, NetworkDirection.PLAY_TO_CLIENT).decoder(PMachineFluidSync::new).encoder(PMachineFluidSync::toByte).consumerMainThread(PMachineFluidSync::handle).add();
        INSTANCE.messageBuilder(PPressureValueSync.class, id++, NetworkDirection.PLAY_TO_CLIENT).decoder(PPressureValueSync::new).encoder(PPressureValueSync::toByte).consumerMainThread(PPressureValueSync::handle).add();
        INSTANCE.messageBuilder(PStellarBlade.class, id++, NetworkDirection.PLAY_TO_SERVER).decoder(PStellarBlade::new).encoder(PStellarBlade::toByte).consumerMainThread(PStellarBlade::handle).add();
        INSTANCE.messageBuilder(PRailgunItemS2C.class, id++, NetworkDirection.PLAY_TO_CLIENT).decoder(PRailgunItemS2C::new).encoder(PRailgunItemS2C::toByte).consumerMainThread(PRailgunItemS2C::handle).add();
        INSTANCE.messageBuilder(PLeftClickEmptyC2S.class, id++, NetworkDirection.PLAY_TO_SERVER).decoder(PLeftClickEmptyC2S::new).encoder(PLeftClickEmptyC2S::toByte).consumerMainThread(PLeftClickEmptyC2S::handle).add();
        INSTANCE.messageBuilder(ServerCursePacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .decoder(ServerCursePacket::new)
                .encoder(ServerCursePacket::ToByte)
                .consumerMainThread(ServerCursePacket::handle)
                .add();
        INSTANCE.messageBuilder(ExposedUpdatePacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .decoder(ExposedUpdatePacket::new)
                .encoder(ExposedUpdatePacket::ToByte)
                .consumerMainThread(ExposedUpdatePacket::handle)
                .add();
        INSTANCE.messageBuilder(CurseTimeUpdatePacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .decoder(CurseTimeUpdatePacket::new)
                .encoder(CurseTimeUpdatePacket::ToByte)
                .consumerMainThread(CurseTimeUpdatePacket::handle)
                .add();
        INSTANCE.messageBuilder(StarHitPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .decoder(StarHitPacket::new)
                .encoder(StarHitPacket::ToByte)
                .consumerMainThread(StarHitPacket::handle)
                .add();
        INSTANCE.messageBuilder(NksszsPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .decoder(NksszsPacket::new)
                .encoder(NksszsPacket::ToByte)
                .consumerMainThread(NksszsPacket::handle)
                .add();
        INSTANCE.messageBuilder(BreakBlockPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .decoder(BreakBlockPacket::new)
                .encoder(BreakBlockPacket::ToByte)
                .consumerMainThread(BreakBlockPacket::handle)
                .add();
        INSTANCE.messageBuilder(PAirHandlerSyncS2C.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .decoder(PAirHandlerSyncS2C::new)
                .encoder(PAirHandlerSyncS2C::encode)
                .consumerMainThread(PAirHandlerSyncS2C::handle)
                .add();
        INSTANCE.messageBuilder(PHeatSyncS2C.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .decoder(PHeatSyncS2C::new)
                .encoder(PHeatSyncS2C::encode)
                .consumerMainThread(PHeatSyncS2C::handle)
                .add();
        INSTANCE.messageBuilder(PAddParticleS2C.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .decoder(PAddParticleS2C::new)
                .encoder(PAddParticleS2C::toByte)
                .consumerMainThread(PAddParticleS2C::handle)
                .add();
        INSTANCE.messageBuilder(PParticleRingS2C.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .decoder(PParticleRingS2C::new)
                .encoder(PParticleRingS2C::toByte)
                .consumerMainThread(PParticleRingS2C::handle)
                .add();
        INSTANCE.messageBuilder(PClientAttackS2C.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .decoder(PClientAttackS2C::new)
                .encoder(PClientAttackS2C::toByte)
                .consumerMainThread(PClientAttackS2C::handle)
                .add();
        INSTANCE.messageBuilder(PClientSwingHandS2C.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .decoder(PClientSwingHandS2C::new)
                .encoder(PClientSwingHandS2C::toByte)
                .consumerMainThread(PClientSwingHandS2C::handle)
                .add();
        INSTANCE.messageBuilder(PSyncAttackTickerS2C.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .decoder(PSyncAttackTickerS2C::new)
                .encoder(PSyncAttackTickerS2C::toByte)
                .consumerMainThread(PSyncAttackTickerS2C::handle)
                .add();
        INSTANCE.messageBuilder(PFreezeAttackTickerS2C.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .decoder(PFreezeAttackTickerS2C::new)
                .encoder(PFreezeAttackTickerS2C::toByte)
                .consumerMainThread(PFreezeAttackTickerS2C::handle)
                .add();
        INSTANCE.messageBuilder(PStopWarpEngineC2S.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .decoder(PStopWarpEngineC2S::new)
                .encoder(PStopWarpEngineC2S::toByte)
                .consumerMainThread(PStopWarpEngineC2S::handle)
                .add();
        INSTANCE.messageBuilder(PTurnPlayerBackS2C.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .decoder(PTurnPlayerBackS2C::new)
                .encoder(PTurnPlayerBackS2C::toByte)
                .consumerMainThread(PTurnPlayerBackS2C::handle)
                .add();
        INSTANCE.messageBuilder(PSyncPlayerMovementS2C.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .decoder(PSyncPlayerMovementS2C::new)
                .encoder(PSyncPlayerMovementS2C::toByte)
                .consumerMainThread(PSyncPlayerMovementS2C::handle)
                .add();
        INSTANCE.messageBuilder(PEjianS2C.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .decoder(PEjianS2C::new)
                .encoder(PEjianS2C::toByte)
                .consumerMainThread(PEjianS2C::handle)
                .add();
        INSTANCE.messageBuilder(PHealthSyncS2C.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .decoder(PHealthSyncS2C::new)
                .encoder(PHealthSyncS2C::toByte)
                .consumerMainThread(PHealthSyncS2C::handle)
                .add();
        INSTANCE.messageBuilder(PBatchedCasterSyncS2C.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .decoder(PBatchedCasterSyncS2C::new)
                .encoder(PBatchedCasterSyncS2C::toByte)
                .consumerMainThread(PBatchedCasterSyncS2C::handle)
                .add();
        INSTANCE.messageBuilder(PRadianceOverloadC2S.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .decoder(PRadianceOverloadC2S::new)
                .encoder(PRadianceOverloadC2S::toByte)
                .consumerMainThread(PRadianceOverloadC2S::handle)
                .add();
        INSTANCE.messageBuilder(DeletionPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .decoder(DeletionPacket::new)
                .encoder(DeletionPacket::encode)
                .consumerMainThread(DeletionPacket::handle)
                .add();
        INSTANCE.messageBuilder(MoonFlash.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .decoder(MoonFlash::new)
                .encoder(MoonFlash::encode)
                .consumerMainThread(MoonFlash::handle)
                .add();
    }

    public static <MSG> void sendToServer(MSG msg) {
        INSTANCE.sendToServer(msg);
    }

    public static <MSG> void sendToPlayer(MSG msg, ServerPlayer player) {
        if (player == null || player instanceof FakePlayer || player.connection == null) {
            return;
        }
        INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), msg);
    }

    public static <MSG> void sendToTrackingAndPlayer(MSG msg, ServerPlayer player) {
        if (player == null) {
            return;
        }
        if (player instanceof FakePlayer || player.connection == null) {
            INSTANCE.send(PacketDistributor.TRACKING_ENTITY.with(() -> player), msg);
            return;
        }
        INSTANCE.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), msg);
    }

    public static <MSG> void sendToChunk(MSG msg, LevelChunk chunk) {
        INSTANCE.send(PacketDistributor.TRACKING_CHUNK.with(() -> chunk), msg);
    }

    public static <MSG> void sendToNear(MSG msg, PacketDistributor.TargetPoint point) {
        INSTANCE.send(PacketDistributor.NEAR.with(() -> point), msg);
    }

    public static <MSG> void sendToClient(MSG msg) {
        INSTANCE.send(PacketDistributor.ALL.noArg(), msg);
    }
}

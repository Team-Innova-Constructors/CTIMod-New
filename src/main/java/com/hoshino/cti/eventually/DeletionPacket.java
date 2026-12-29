package com.hoshino.cti.eventually;

import com.hoshino.cti.netwrok.CtiPacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.function.Supplier;

// 目标会立即被移除，客户端不能依赖实体仍然存在。
public record DeletionPacket(int id, double x, double y, double z, float width, float height, boolean strike, boolean meteor) {
    public static void send(LivingEntity target, boolean strike) {
        send(target, strike, false);
    }

    public static void sendMeteor(LivingEntity target) {
        send(target, true, true);
    }

    private static void send(LivingEntity target, boolean strike, boolean meteor) {
        var box = target.getBoundingBox();
        var center = box.getCenter();
        var packet = new DeletionPacket(target.getId(), center.x, center.y, center.z,
                (float) box.getXsize(), (float) box.getYsize(), strike, meteor);
        CtiPacketHandler.sendToNear(packet, new PacketDistributor.TargetPoint(
                center.x, center.y, center.z, 48, target.level.dimension()));
    }

    public DeletionPacket(FriendlyByteBuf buf) {
        this(buf.readVarInt(), buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readFloat(), buf.readFloat(), buf.readBoolean(), buf.readBoolean());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(id).writeDouble(x).writeDouble(y).writeDouble(z);
        buf.writeFloat(width).writeFloat(height).writeBoolean(strike).writeBoolean(meteor);
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> EventuallyClient.accept(this));
        context.get().setPacketHandled(true);
    }
}

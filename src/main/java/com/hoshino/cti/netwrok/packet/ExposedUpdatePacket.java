package com.hoshino.cti.netwrok.packet;

import com.hoshino.cti.client.ClientPacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class ExposedUpdatePacket {
    private final int textureIndex;
    private final int exposedTick;

    public ExposedUpdatePacket(int index, int tick) {
        this.textureIndex = index;
        this.exposedTick = tick;
    }

    public ExposedUpdatePacket(FriendlyByteBuf buf) {
        this.textureIndex = buf.readInt();
        this.exposedTick = buf.readInt();
    }

    public void ToByte(FriendlyByteBuf buf) {
        buf.writeInt(textureIndex);
        buf.writeInt(exposedTick);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandler.handleExposedUpdate(exposedTick, textureIndex)));
        return true;
    }
}

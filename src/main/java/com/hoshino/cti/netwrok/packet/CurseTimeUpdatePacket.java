package com.hoshino.cti.netwrok.packet;

import com.hoshino.cti.client.ClientPacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class CurseTimeUpdatePacket {
    private final int curseLevel;
    private final int curseTime;

    public CurseTimeUpdatePacket(int curseLevel, int curseTime) {
        this.curseLevel = curseLevel;
        this.curseTime = curseTime;
    }

    public CurseTimeUpdatePacket(FriendlyByteBuf buf) {
        this.curseLevel=buf.readInt();
        this.curseTime=buf.readInt();
    }
    public void ToByte(FriendlyByteBuf buf) {
        buf.writeInt(curseLevel);
        buf.writeInt(curseTime);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandler.handleCurseTimeUpdate(curseLevel, curseTime)));
        return true;
    }
}

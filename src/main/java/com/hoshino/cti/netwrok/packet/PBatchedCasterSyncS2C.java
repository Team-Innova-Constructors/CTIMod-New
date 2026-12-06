package com.hoshino.cti.netwrok.packet;

import com.hoshino.cti.Blocks.BlockEntity.tinker.caster.BatchedCasterControllerBlockEntity;
import com.hoshino.cti.client.ClientPacketHandler;
import com.hoshino.cti.netwrok.CtiPacketHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * 同步铸造炉槽位的配方状态(槽内流体、冷却产出、进度)到客户端
 */
public class PBatchedCasterSyncS2C {
    private final BlockPos pos;
    private final Map<Integer, CompoundTag> slots;

    public PBatchedCasterSyncS2C(BlockPos pos, Map<Integer, CompoundTag> slots) {
        this.pos = pos;
        this.slots = slots;
    }

    public PBatchedCasterSyncS2C(FriendlyByteBuf buf) {
        this.pos = buf.readBlockPos();
        int size = buf.readVarInt();
        this.slots = new HashMap<>(size);
        for (int i = 0; i < size; i++) {
            int slot = buf.readVarInt();
            CompoundTag tag = buf.readNbt();
            slots.put(slot, tag == null ? new CompoundTag() : tag);
        }
    }

    public void toByte(FriendlyByteBuf buf) {
        buf.writeBlockPos(pos);
        buf.writeVarInt(slots.size());
        slots.forEach((slot, tag) -> {
            buf.writeVarInt(slot);
            buf.writeNbt(tag);
        });
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context ctx = supplier.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                ClientPacketHandler.handleBatchedCasterSync(this.pos, this.slots)));
        ctx.setPacketHandled(true);
    }

    /** 发送给追踪控制器所在区块的玩家 */
    public static void send(BatchedCasterControllerBlockEntity controller, Map<Integer, CompoundTag> slots) {
        if (controller.getLevel() instanceof ServerLevel serverLevel) {
            var chunk = serverLevel.getChunkAt(controller.getBlockPos());
            CtiPacketHandler.INSTANCE.send(PacketDistributor.TRACKING_CHUNK.with(() -> chunk), new PBatchedCasterSyncS2C(controller.getBlockPos(), slots));
        }
    }
}

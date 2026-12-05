package com.hoshino.cti.netwrok.packet;

import com.hoshino.cti.Items.RandomReward;
import com.hoshino.cti.Items.SoyoKey;
import com.hoshino.cti.Items.SoyoKeyCategory;
import com.hoshino.cti.register.CtiBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class BreakBlockPacket {
    private final BlockPos pos;
    private final int categoryIndex;

    public BreakBlockPacket(BlockPos pos, int categoryIndex) {
        this.pos = pos;
        this.categoryIndex = categoryIndex;
    }
    public BreakBlockPacket(FriendlyByteBuf buf){
       this.pos=buf.readBlockPos();
        this.categoryIndex=buf.readInt();
    }
    public void ToByte(FriendlyByteBuf buf) {
        buf.writeBlockPos(pos);
        buf.writeInt(categoryIndex);
    }
    public static void handle(BreakBlockPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) return;
            SoyoKeyCategory[] categories = SoyoKeyCategory.values();
            if (msg.categoryIndex < 0 || msg.categoryIndex >= categories.length) return;
            Level level = player.level;
            BlockPos pos = msg.pos;
            if (!level.isLoaded(pos)) return;
            if (player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) < 64 && level.getBlockState(pos).is(CtiBlock.qi_yao_matrix.get())) {
                SoyoKeyCategory category = categories[msg.categoryIndex];
                ItemStack mainHand = player.getMainHandItem();
                if (!player.getAbilities().instabuild) {
                    if (!(mainHand.getItem() instanceof SoyoKey key) || key.getSoyoKeyCategory() != category || mainHand.isEmpty()) {
                        return;
                    }
                    mainHand.shrink(1);
                }
                level.removeBlock(pos, false);
                for (RandomReward reward : category.getReward()) {
                    ItemStack stack = reward.roll(player.getRandom());
                    if (stack.isEmpty()) continue;
                    ItemEntity itemEntity = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack);
                    itemEntity.setDeltaMovement(level.random.nextGaussian() * 0.05D, 0.2D, level.random.nextGaussian() * 0.05D);
                    level.addFreshEntity(itemEntity);
                }
                level.levelEvent(2001, pos, Block.getId(CtiBlock.qi_yao_matrix.get().defaultBlockState()));
            }
        });
        ctx.get().setPacketHandled(true);
    }
}

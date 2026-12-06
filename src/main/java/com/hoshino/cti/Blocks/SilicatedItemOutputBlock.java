package com.hoshino.cti.Blocks;

import com.hoshino.cti.Blocks.BlockEntity.tinker.caster.SilicatedItemOutputBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import slimeknights.tconstruct.smeltery.block.component.OrientableSmelteryBlock;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 硅碳物品端口:可以放置在铸造炉的面、棱和角,接收冷却产物并可接入ME网络
 */
public class SilicatedItemOutputBlock extends OrientableSmelteryBlock {
    public SilicatedItemOutputBlock(Properties properties) {
        // 无论是否在结构中都需要方块实体(存储空间与AE节点)
        super(properties, true, SilicatedItemOutputBlockEntity::new);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
        return List.of(new ItemStack(this.asItem()));
    }

    @Override
    public void setPlacedBy(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(world, pos, state, placer, stack);
        if (!world.isClientSide && placer instanceof Player player && world.getBlockEntity(pos) instanceof SilicatedItemOutputBlockEntity port) {
            port.setOwner(player);
        }
    }

    @Override
    @Deprecated
    public void onRemove(BlockState oldState, Level world, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!newState.is(this) && world.getBlockEntity(pos) instanceof SilicatedItemOutputBlockEntity port) {
            port.dropContents();
        }
        super.onRemove(oldState, world, pos, newState, isMoving);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.cti.silicated_item_output").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.cti.silicated_item_output2").withStyle(ChatFormatting.GRAY));
    }
}

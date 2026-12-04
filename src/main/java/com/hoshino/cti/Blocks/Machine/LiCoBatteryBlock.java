package com.hoshino.cti.Blocks.Machine;

import com.hoshino.cti.Blocks.BlockEntity.LiCoBatteryBlockEntity;
import com.hoshino.cti.register.CtiBlockEntityType;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

public class LiCoBatteryBlock extends BaseEntityBlock {

    public LiCoBatteryBlock(Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LiCoBatteryBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, CtiBlockEntityType.LI_CO_BATTERY.get(), LiCoBatteryBlockEntity::tick);
    }

    // 挖掘时把损耗数据存进掉落物
    @Override
    public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
        ItemStack stack = new ItemStack(this.asItem());
        if (builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof LiCoBatteryBlockEntity battery) {
            stack.getOrCreateTag().putInt(LiCoBatteryBlockEntity.TAG_WEAR, battery.getWear());
        }
        return List.of(stack);
    }

    // 放置时把物品内的损耗数据同步到方块实体
    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains(LiCoBatteryBlockEntity.TAG_WEAR)
                && level.getBlockEntity(pos) instanceof LiCoBatteryBlockEntity battery) {
            battery.setWear(tag.getInt(LiCoBatteryBlockEntity.TAG_WEAR));
        }
    }

    // 创造模式选取方块时同样保留损耗数据
    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        ItemStack stack = super.getCloneItemStack(level, pos, state);
        if (level.getBlockEntity(pos) instanceof LiCoBatteryBlockEntity battery) {
            stack.getOrCreateTag().putInt(LiCoBatteryBlockEntity.TAG_WEAR, battery.getWear());
        }
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.cti.li_co_battery").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.cti.li_co_battery2").withStyle(ChatFormatting.GRAY));
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains(LiCoBatteryBlockEntity.TAG_WEAR) && tag.getInt(LiCoBatteryBlockEntity.TAG_WEAR) > 0) {
            String percent = String.format(Locale.ROOT, "%.1f%%",
                    tag.getInt(LiCoBatteryBlockEntity.TAG_WEAR) * 100f / LiCoBatteryBlockEntity.MAX_WEAR);
            tooltip.add(Component.translatable("tooltip.cti.li_co_battery.wear", percent).withStyle(ChatFormatting.GOLD));
        }
    }
}

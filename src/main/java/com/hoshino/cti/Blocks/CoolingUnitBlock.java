package com.hoshino.cti.Blocks;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import slimeknights.tconstruct.smeltery.block.component.SearedBlock;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 铸造炉冷却单元:只能放置在铸造炉的内部空间中,结构成型时按数量增加控制器的冷却速度倍率
 * 继承 {@link SearedBlock} 以便在结构中作为从属方块,被破坏时通知控制器重新检测结构
 */
public class CoolingUnitBlock extends SearedBlock {
    /** 每个冷却单元提供的倍率(除以内部空间体积前),仅用于提示 */
    private final float bonus;

    public CoolingUnitBlock(Properties properties, float bonus) {
        super(properties, false);
        this.bonus = bonus;
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
        return List.of(new ItemStack(this.asItem()));
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.cti.cooling_unit", String.format(java.util.Locale.ROOT, "%.1f", bonus)).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.cti.cooling_unit2").withStyle(ChatFormatting.GRAY));
    }
}

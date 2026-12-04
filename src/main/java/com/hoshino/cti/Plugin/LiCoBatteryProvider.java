package com.hoshino.cti.Plugin;

import com.hoshino.cti.Blocks.BlockEntity.LiCoBatteryBlockEntity;
import com.hoshino.cti.Cti;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

import java.util.Locale;

/**
 * 钴酸锂电池的Jade兼容:以百分比形式显示损耗进度
 */
public class LiCoBatteryProvider {
    private static final ResourceLocation UID = Cti.getResource("li_co_battery");

    public static class DataProvider implements IServerDataProvider<BlockEntity> {
        public static final DataProvider INSTANCE = new DataProvider();

        @Override
        public void appendServerData(CompoundTag data, ServerPlayer player, Level level, BlockEntity blockEntity, boolean showDetails) {
            if (blockEntity instanceof LiCoBatteryBlockEntity battery) {
                data.putInt("wear", battery.getWear());
                data.putInt("max_wear", LiCoBatteryBlockEntity.MAX_WEAR);
            }
        }

        @Override
        public ResourceLocation getUid() {
            return UID;
        }
    }

    public static class TooltipProvider implements IBlockComponentProvider {
        public static final TooltipProvider INSTANCE = new TooltipProvider();

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            CompoundTag data = accessor.getServerData();
            if (data.contains("wear") && data.contains("max_wear")) {
                float percent = Math.min(100f, data.getInt("wear") * 100f / data.getInt("max_wear"));
                tooltip.add(Component.translatable("tooltip.cti.li_co_battery.wear",
                        String.format(Locale.ROOT, "%.1f%%", percent)));
            }
        }

        @Override
        public ResourceLocation getUid() {
            return UID;
        }
    }
}

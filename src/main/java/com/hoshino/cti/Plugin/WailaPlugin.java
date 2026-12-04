package com.hoshino.cti.Plugin;

import com.hoshino.cti.Blocks.BlockEntity.LiCoBatteryBlockEntity;
import com.hoshino.cti.Blocks.BlockEntity.tinker.AlloyCentrifugeEntity;
import com.hoshino.cti.Blocks.BlockEntity.tinker.ValveBlockEntity;
import com.hoshino.cti.Blocks.BlockEntity.tinker.ZirconiumCastingBlockEntity;
import com.hoshino.cti.Blocks.BlockEntity.tinker.soulforge.SoulForgeControllerBlockEntity;
import com.hoshino.cti.Blocks.BlockEntity.tinker.refinery.RefineryControllerBlockEntity;
import com.hoshino.cti.Blocks.Machine.LiCoBatteryBlock;
import me.desht.pneumaticcraft.common.thirdparty.waila.PneumaticProvider;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;

@snownee.jade.api.WailaPlugin
public class WailaPlugin implements IWailaPlugin {
    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(new PneumaticProvider.DataProvider(), ZirconiumCastingBlockEntity.class);
        registration.registerBlockDataProvider(new PneumaticProvider.DataProvider(), AlloyCentrifugeEntity.class);
        registration.registerBlockDataProvider(new PneumaticProvider.DataProvider(), RefineryControllerBlockEntity.class);
        registration.registerBlockDataProvider(new PneumaticProvider.DataProvider(), ValveBlockEntity.class);
        registration.registerBlockDataProvider(new PneumaticProvider.DataProvider(), SoulForgeControllerBlockEntity.class);
        registration.registerBlockDataProvider(LiCoBatteryProvider.DataProvider.INSTANCE, LiCoBatteryBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(LiCoBatteryProvider.TooltipProvider.INSTANCE, LiCoBatteryBlock.class);
    }
}

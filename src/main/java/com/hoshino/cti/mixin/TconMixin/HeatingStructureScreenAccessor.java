package com.hoshino.cti.mixin.TconMixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
import slimeknights.tconstruct.smeltery.client.screen.HeatingStructureScreen;
import slimeknights.tconstruct.smeltery.client.screen.module.GuiFuelModule;
import slimeknights.tconstruct.smeltery.client.screen.module.GuiMeltingModule;
import slimeknights.tconstruct.smeltery.client.screen.module.HeatingStructureSideInventoryScreen;

/**
 * 铸造炉界面复用 HeatingStructureScreen,需要替换其中的燃料显示与进度条模块
 */
@Mixin(value = HeatingStructureScreen.class, remap = false)
public interface HeatingStructureScreenAccessor {
    @Mutable
    @Accessor("fuel")
    void cti$setFuel(GuiFuelModule fuel);

    @Mutable
    @Accessor("melting")
    void cti$setMelting(GuiMeltingModule melting);

    @Accessor("sideInventory")
    HeatingStructureSideInventoryScreen cti$getSideInventory();
}

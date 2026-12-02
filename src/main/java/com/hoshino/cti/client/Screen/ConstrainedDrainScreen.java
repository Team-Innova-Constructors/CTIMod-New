package com.hoshino.cti.client.Screen;

import appeng.client.gui.AEBaseScreen;
import appeng.client.gui.NumberEntryType;
import appeng.client.gui.style.StyleManager;
import appeng.client.gui.widgets.NumberEntryWidget;
import com.hoshino.cti.Screen.menu.ConstrainedDrainMenu;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * 约束硅碳排液孔的阈值设置界面, 采用AE2的{@link NumberEntryWidget}输入数值
 */
public class ConstrainedDrainScreen extends AEBaseScreen<ConstrainedDrainMenu> {
    private final NumberEntryWidget threshold;

    public ConstrainedDrainScreen(ConstrainedDrainMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title,
                StyleManager.loadStyleDoc("/screens/cti/constrained_drain.json"));

        this.threshold = widgets.addNumberEntryWidget("threshold", NumberEntryType.UNITLESS);
        this.threshold.setTextFieldStyle(style.getWidget("thresholdInput"));
        this.threshold.setMinValue(0);
        this.threshold.setMaxValue(Integer.MAX_VALUE);
        this.threshold.setLongValue(menu.getThreshold());
        this.threshold.setOnChange(this::saveThreshold);
        this.threshold.setOnConfirm(this::saveThreshold);
    }

    private void saveThreshold() {
        this.threshold.getIntValue().ifPresent(menu::setThreshold);
    }
}

package com.hoshino.cti.client.Screen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import slimeknights.mantle.client.screen.ElementScreen;
import slimeknights.mantle.client.screen.MultiModuleScreen;
import slimeknights.mantle.client.screen.ScalableElementScreen;
import slimeknights.tconstruct.smeltery.block.controller.ControllerBlock;
import slimeknights.tconstruct.smeltery.block.entity.controller.HeatingStructureBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.module.MeltingModuleInventory;
import slimeknights.tconstruct.smeltery.client.screen.HeatingStructureScreen;
import slimeknights.tconstruct.smeltery.client.screen.IScreenWithFluidTank;
import slimeknights.tconstruct.smeltery.client.screen.module.GuiMeltingModule;
import slimeknights.tconstruct.smeltery.client.screen.module.GuiSmelteryTank;
import slimeknights.tconstruct.tables.client.inventory.module.SideInventoryScreen;
import slimeknights.tconstruct.tables.menu.module.SideInventoryContainer;

import javax.annotation.Nullable;
import java.util.Objects;

/**
 * 电解炉侧背包渲染(电极槽带损耗进度条)
 */
public class ElectrolyserSideInventoryScreen extends SideInventoryScreen<ElectrolyserScreen, SideInventoryContainer<? extends HeatingStructureBlockEntity>> {
    private static final ResourceLocation SLOT_LOCATION = HeatingStructureScreen.BACKGROUND;

    public ElectrolyserSideInventoryScreen(ElectrolyserScreen parent, SideInventoryContainer<? extends HeatingStructureBlockEntity> container, Inventory playerInventory, int slotCount, int columns) {
        super(parent, container, playerInventory, Component.empty(), slotCount, columns, false, true);
        slot = new ScalableElementScreen(0, 166, 22, 18, 256, 256);
        slotEmpty = new ScalableElementScreen(22, 166, 22, 18, 256, 256);
        yOffset = 0;
    }

    @Override
    protected boolean shouldDrawName() {
        return false;
    }

    @Override
    protected void updateSlots() {
        // 调整以给损耗进度条留出空间
        xOffset += 4;
        super.updateSlots();
        xOffset -= 4;
    }

    @Override
    protected int drawSlots(PoseStack matrices, int xPos, int yPos) {
        RenderSystem.setShaderTexture(0, SLOT_LOCATION);
        int ret = super.drawSlots(matrices, xPos, yPos);
        RenderSystem.setShaderTexture(0, GENERIC_INVENTORY);
        return ret;
    }

    @Override
    public void renderTooltip(PoseStack matrices, int mouseX, int mouseY) {
        super.renderTooltip(matrices, mouseX, mouseY);
        if (parent.melting != null) {
            parent.melting.drawHeatTooltips(matrices, mouseX, mouseY);
        }
    }
}

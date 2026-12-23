package com.hoshino.cti.client.Screen;

import com.hoshino.cti.Blocks.BlockEntity.tinker.electrolyser.ElectrolyserControllerBlockEntity;
import com.hoshino.cti.Screen.menu.ElectrolyserMenu;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import slimeknights.mantle.client.screen.ElementScreen;
import slimeknights.mantle.client.screen.MultiModuleScreen;
import slimeknights.tconstruct.library.client.GuiUtil;
import slimeknights.tconstruct.smeltery.block.controller.ControllerBlock;
import slimeknights.tconstruct.smeltery.block.entity.controller.HeatingStructureBlockEntity;
import slimeknights.tconstruct.smeltery.client.screen.HeatingStructureScreen;
import slimeknights.tconstruct.smeltery.client.screen.IScreenWithFluidTank;
import slimeknights.tconstruct.smeltery.client.screen.module.GuiMeltingModule;
import slimeknights.tconstruct.smeltery.client.screen.module.GuiSmelteryTank;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * 电解炉GUI:与普通匠魂炉大部分一致,除了:
 * 1. 燃料槽不再显示燃料而是显示硅碳电池内的能量
 * 2. 鼠标移到带损耗值的电极槽上时tooltip显示销毁电极
 */
public class ElectrolyserScreen extends MultiModuleScreen<ElectrolyserMenu> implements IScreenWithFluidTank {
    /** 背景与普通匠魂炉一致 */
    public static final ResourceLocation BACKGROUND = HeatingStructureScreen.BACKGROUND;
    private static final ElementScreen SCALA = new ElementScreen(176, 76, 52, 52, 256, 256);
    /** 能量条绘制区域(对应原燃料栏位置) */
    private static final int ENERGY_X = 71, ENERGY_Y = 32, ENERGY_W = 12, ENERGY_H = 36;

    private final HeatingStructureBlockEntity te;
    private final ElectrolyserSideInventoryScreen sideInventory;
    private final GuiSmelteryTank tank;
    public final GuiMeltingModule melting;

    public ElectrolyserScreen(ElectrolyserMenu container, Inventory playerInventory, Component title) {
        super(container, playerInventory, title);
        HeatingStructureBlockEntity tile = container.getTile();
        if (tile != null) {
            this.te = tile;
            this.tank = new GuiSmelteryTank(this, te.getTank(), 8, 16, SCALA.w, SCALA.h, Objects.requireNonNull(Registry.BLOCK_ENTITY_TYPE.getKey(te.getType())));
            int slots = te.getMeltingInventory().getSlots();
            this.sideInventory = new ElectrolyserSideInventoryScreen(this, container.getSideInventory(), playerInventory, slots, ElectrolyserMenu.calcColumns(slots));
            addModule(sideInventory);
            // 温度恒为正:进度条只用于显示电极损耗进度
            this.melting = new GuiMeltingModule(this, te.getMeltingInventory(), () -> 1, sideInventory::shouldDrawSlot);
        } else {
            this.te = null;
            this.sideInventory = null;
            this.tank = null;
            this.melting = null;
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        // 结构失效或槽位数量变化时关闭GUI
        if (te == null || !te.getBlockState().getValue(ControllerBlock.IN_STRUCTURE)
                || te.getMeltingInventory().getSlots() != sideInventory.getSlotCount()) {
            this.onClose();
        }
    }

    @Override
    protected void renderBg(PoseStack matrices, float partialTicks, int mouseX, int mouseY) {
        GuiUtil.drawBackground(matrices, this, BACKGROUND);
        super.renderBg(matrices, partialTicks, mouseX, mouseY);
        // 硅碳电池能量(替代燃料栏)
        drawEnergyBar(matrices);
        // 流体槽
        if (tank != null) {
            tank.renderFluids(matrices);
        }
    }

    private void drawEnergyBar(PoseStack matrices) {
        int x = leftPos + ENERGY_X, y = topPos + ENERGY_Y;
        fill(matrices, x - 1, y - 1, x + ENERGY_W + 1, y + ENERGY_H + 1, 0xFF3B3B3B);
        fill(matrices, x, y, x + ENERGY_W, y + ENERGY_H, 0xFF161618);
        long capacity = menu.getEnergyCapacityLong();
        if (capacity > 0) {
            long stored = Math.min(menu.getEnergyStoredLong(), capacity);
            int height = (int) (stored * ENERGY_H / capacity);
            if (height > 0) {
                // 自底向上的能量条
                fill(matrices, x, y + ENERGY_H - height, x + ENERGY_W, y + ENERGY_H, 0xFFD40004);
                fill(matrices, x, y + ENERGY_H - height, x + ENERGY_W, y + ENERGY_H - height + 1, 0xFFFF4144);
            }
        }
    }

    @Override
    protected void renderLabels(PoseStack matrices, int mouseX, int mouseY) {
        super.renderLabels(matrices, mouseX, mouseY);
        slimeknights.tconstruct.library.client.RenderUtils.setup(BACKGROUND);
        SCALA.draw(matrices, 8, 16);
        // 高亮悬停的流体
        if (tank != null) {
            tank.renderHighlight(matrices, mouseX, mouseY);
        }
        // 电极损耗进度条
        if (melting != null) {
            melting.drawHeatBars(matrices);
        }
    }

    @Override
    protected void renderTooltip(PoseStack matrices, int mouseX, int mouseY) {
        super.renderTooltip(matrices, mouseX, mouseY);
        if (tank != null) {
            tank.drawTooltip(matrices, mouseX, mouseY);
        }
        // 能量tooltip
        int checkX = mouseX - leftPos, checkY = mouseY - topPos;
        if (GuiUtil.isHovered(checkX, checkY, ENERGY_X - 1, ENERGY_Y - 1, ENERGY_W + 2, ENERGY_H + 2)) {
            var list = new ArrayList<>(List.of((Component)Component.translatable("gui.cti.tooltip.energy", menu.getEnergyStoredLong(), menu.getEnergyCapacityLong()).withStyle(ChatFormatting.GRAY)));
            this.menu.addWorkStateTooltips(list);
            Optional<TooltipComponent> optional = Optional.empty();
            renderTooltip(matrices, list, optional, mouseX, mouseY);
        }
        // 带损耗值的电极槽tooltip:销毁电极
        if (te instanceof ElectrolyserControllerBlockEntity controller && hoveredSlot != null && hoveredSlot.hasItem()
                && menu.getSideInventory() != null && menu.slots.indexOf(hoveredSlot) < menu.getSideInventory().getSlotCount()) {
            var module = controller.getElectrodeInventory().getModule(hoveredSlot.getSlotIndex());
            if (!module.isSpent() && module.getWear() > 0) {
                renderComponentTooltip(matrices, List.of(Component.translatable("gui.cti.tooltip.destroy_electrode").withStyle(ChatFormatting.RED)), mouseX, mouseY-14);
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int mouseButton) {
        if (mouseButton == 0 && tank != null) {
            tank.handleClick((int) mouseX - cornerX, (int) mouseY - cornerY);
        }
        return super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Nullable
    @Override
    public Object getIngredientUnderMouse(double mouseX, double mouseY) {
        Object ingredient = null;
        int checkX = (int) mouseX - cornerX;
        int checkY = (int) mouseY - cornerY;
        if (tank != null) ingredient = tank.getIngredient(checkX, checkY);
        return ingredient;
    }
}

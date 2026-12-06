package com.hoshino.cti.client.Screen;

import com.hoshino.cti.Blocks.BlockEntity.tinker.caster.BatchedCasterCoolantModule;
import com.hoshino.cti.Blocks.BlockEntity.tinker.caster.BatchedCasterControllerBlockEntity;
import com.hoshino.cti.Blocks.BlockEntity.tinker.caster.BatchedCasterMeltingModule;
import com.hoshino.cti.Blocks.BlockEntity.tinker.caster.BatchedCasterMeltingModuleInventory;
import com.hoshino.cti.mixin.TconMixin.HeatingStructureScreenAccessor;
import com.hoshino.cti.recipe.CasterCoolantRecipe;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import slimeknights.mantle.client.screen.ScalableElementScreen;
import slimeknights.mantle.fluid.tooltip.FluidTooltipHandler;
import slimeknights.mantle.inventory.WrapperSlot;
import slimeknights.tconstruct.library.client.GuiUtil;
import slimeknights.tconstruct.smeltery.block.entity.controller.HeatingStructureBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.multiblock.HeatingStructureMultiblock.StructureData;
import slimeknights.tconstruct.smeltery.client.screen.HeatingStructureScreen;
import slimeknights.tconstruct.smeltery.client.screen.module.GuiFuelModule;
import slimeknights.tconstruct.smeltery.client.screen.module.GuiMeltingModule;
import slimeknights.tconstruct.smeltery.client.screen.module.HeatingStructureSideInventoryScreen;
import slimeknights.tconstruct.smeltery.menu.HeatingStructureContainerMenu;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 铸造炉GUI:采用 HeatingStructureScreen,与铸造厂基本一致,不同点:
 * <ul>
 *     <li>燃料栏显示储罐中的冷却剂与冷却加速倍率</li>
 *     <li>槽位物品下方渲染槽内存储的流体(尺寸始终为16*16,无视流体量)</li>
 *     <li>槽位物品的tooltip中添加槽内流体的名称与量以及冷却产出</li>
 * </ul>
 */
public class BatchedCasterScreen extends HeatingStructureScreen {
    /** 燃料栏位置,与 HeatingStructureScreen 一致 */
    private static final int COOLANT_X = 71, COOLANT_Y = 32, COOLANT_W = 12, COOLANT_H = 36;
    private static final int ICON_X = 70, ICON_Y = 15;

    @Nullable
    private final BatchedCasterControllerBlockEntity caster;
    @Nullable
    private final HeatingStructureSideInventoryScreen side;

    public BatchedCasterScreen(HeatingStructureContainerMenu container, Inventory playerInventory, Component title) {
        super(container, playerInventory, title);
        HeatingStructureBlockEntity te = container.getTile();
        if (te instanceof BatchedCasterControllerBlockEntity controller) {
            this.caster = controller;
            HeatingStructureScreenAccessor accessor = (HeatingStructureScreenAccessor) this;
            this.side = accessor.cti$getSideInventory();
            accessor.cti$setFuel(new CoolantGui(controller));
            if (side != null) {
                accessor.cti$setMelting(new CasterMeltingGui(controller, side));
            }
        } else {
            this.caster = null;
            this.side = null;
        }
    }

    @Override
    protected void renderBg(PoseStack matrices, float partialTicks, int mouseX, int mouseY) {
        super.renderBg(matrices, partialTicks, mouseX, mouseY);
        // 在物品下方渲染槽内存储的流体
        if (caster == null || side == null) {
            return;
        }
        BatchedCasterMeltingModuleInventory inventory = caster.getCasterInventory();
        int slots = Math.min(inventory.getSlots(), menu.slots.size());
        for (int i = 0; i < slots; i++) {
            Slot slot = menu.slots.get(i);
            Slot real = slot instanceof WrapperSlot wrapper ? wrapper.parent : slot;
            if (!real.hasItem() || !side.shouldDrawSlot(real)) {
                continue;
            }
            BatchedCasterMeltingModule module = inventory.getModuleIfPresent(real.getSlotIndex());
            if (module == null || module.getInputFluid().isEmpty()) {
                continue;
            }
            GuiUtil.renderTiledFluid(matrices, this, module.getInputFluid(), real.x, real.y, 16, 16, 0);
        }
    }

    @Override
    public List<Component> getTooltipFromItem(ItemStack stack) {
        List<Component> tooltip = new ArrayList<>(super.getTooltipFromItem(stack));
        if (caster == null || hoveredSlot == null || hoveredSlot.getItem() != stack) {
            return tooltip;
        }
        BatchedCasterMeltingModuleInventory inventory = caster.getCasterInventory();
        if (hoveredSlot.index < 0 || hoveredSlot.index >= inventory.getSlots()) {
            return tooltip;
        }
        BatchedCasterMeltingModule module = inventory.getModuleIfPresent(hoveredSlot.getSlotIndex());
        if (module == null || !module.isWorking()) {
            return tooltip;
        }
        FluidStack fluid = module.getInputFluid();
        if (!fluid.isEmpty()) {
            tooltip.add(Component.translatable("gui.cti.batched_caster.input_fluid", fluid.getDisplayName(), fluid.getAmount()).withStyle(ChatFormatting.AQUA));
        }
        ItemStack output = module.getOutput();
        if (!output.isEmpty()) {
            tooltip.add(Component.translatable("gui.cti.batched_caster.output", output.getHoverName(), output.getCount()).withStyle(ChatFormatting.GOLD));
        }
        tooltip.add(Component.translatable("gui.cti.batched_caster.locked").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        return tooltip;
    }

    /* 冷却剂信息 */

    /**
     * 当前用于显示的冷却剂信息:优先显示上次提供冷却剂的储罐,否则显示第一个储罐,
     * 并累加其他储罐中相同的流体
     */
    private CoolantInfo getCoolantInfo() {
        if (caster == null) {
            return CoolantInfo.EMPTY;
        }
        StructureData structure = caster.getStructure();
        Level level = caster.getLevel();
        if (structure == null || level == null || structure.getTanks().isEmpty()) {
            return CoolantInfo.EMPTY;
        }
        List<BlockPos> tanks = structure.getTanks();
        BlockPos main = caster.getCoolantModule().getLastTankPos();
        if (main == null || !tanks.contains(main)) {
            main = tanks.get(0);
        }
        IFluidHandler mainHandler = getHandler(level, main);
        if (mainHandler == null) {
            return CoolantInfo.EMPTY;
        }
        FluidStack fluid = mainHandler.getFluidInTank(0).copy();
        if (fluid.isEmpty()) {
            return CoolantInfo.EMPTY;
        }
        int amount = fluid.getAmount();
        int capacity = Math.max(mainHandler.getTankCapacity(0), amount);
        for (BlockPos pos : tanks) {
            if (pos.equals(main)) {
                continue;
            }
            IFluidHandler handler = getHandler(level, pos);
            if (handler == null) {
                continue;
            }
            FluidStack other = handler.getFluidInTank(0);
            if (other.isEmpty()) {
                capacity += handler.getTankCapacity(0);
            } else if (other.isFluidEqual(fluid)) {
                amount += other.getAmount();
                capacity += handler.getTankCapacity(0);
            }
        }
        return new CoolantInfo(fluid, amount, capacity, CasterCoolantRecipe.find(level, fluid.getFluid()));
    }

    @Nullable
    private static IFluidHandler getHandler(Level level, BlockPos pos) {
        if (!level.isLoaded(pos)) {
            return null;
        }
        BlockEntity be = level.getBlockEntity(pos);
        return be == null ? null : be.getCapability(ForgeCapabilities.FLUID_HANDLER).resolve().orElse(null);
    }

    private record CoolantInfo(FluidStack fluid, int totalAmount, int capacity, @Nullable CasterCoolantRecipe recipe) {
        private static final CoolantInfo EMPTY = new CoolantInfo(FluidStack.EMPTY, 0, 0, null);

        private boolean isEmpty() {
            return fluid.isEmpty() || totalAmount <= 0 || capacity <= 0;
        }
    }

    private static String formatSpeed(float speed) {
        return String.format(Locale.ROOT, "%.1f", speed);
    }

    /**
     * 替换燃料栏:显示储罐中的冷却剂,图标表示剩余冷却时间
     */
    private class CoolantGui extends GuiFuelModule {
        private static final ScalableElementScreen ICON = new ScalableElementScreen(176, 136, 14, 14, 256, 256);
        private final BatchedCasterControllerBlockEntity controller;
        private CoolantInfo info = CoolantInfo.EMPTY;

        private CoolantGui(BatchedCasterControllerBlockEntity controller) {
            super(BatchedCasterScreen.this, controller.getFuelModule(), COOLANT_X, COOLANT_Y, COOLANT_W, COOLANT_H, ICON_X, ICON_Y, false);
            this.controller = controller;
        }

        private boolean isHovered(int checkX, int checkY) {
            return GuiUtil.isHovered(checkX, checkY, COOLANT_X - 1, COOLANT_Y - 1, COOLANT_W + 2, COOLANT_H + 2);
        }

        @Override
        public void draw(PoseStack matrices) {
            BatchedCasterCoolantModule coolant = controller.getCoolantModule();
            // 冷却状态图标(按剩余冷却时间缩放),染成冰蓝色以区别于燃料
            if (coolant.isCooling()) {
                int height = Math.max(1, Math.round(14 * Math.min(1f, coolant.getClientCoolantRatio())));
                RenderSystem.setShaderColor(0.45f, 0.8f, 1.0f, 1.0f);
                ICON.drawScaledYUp(matrices, ICON_X + leftPos, ICON_Y + topPos, height);
                RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
            }
            info = getCoolantInfo();
            if (!info.isEmpty()) {
                GuiUtil.renderFluidTank(matrices, BatchedCasterScreen.this, info.fluid(), info.totalAmount(), info.capacity(), COOLANT_X, COOLANT_Y, COOLANT_W, COOLANT_H, 100);
            }
        }

        @Override
        public void addTooltip(PoseStack matrices, int mouseX, int mouseY, boolean hasTank) {
            int checkX = mouseX - leftPos;
            int checkY = mouseY - topPos;
            if (!isHovered(checkX, checkY)) {
                return;
            }
            List<Component> tooltip;
            if (!info.isEmpty()) {
                tooltip = new ArrayList<>(FluidTooltipHandler.getFluidTooltip(info.fluid(), info.totalAmount()));
                CasterCoolantRecipe recipe = info.recipe();
                if (recipe != null) {
                    tooltip.add(1, Component.translatable("gui.cti.batched_caster.coolant_speed", formatSpeed(recipe.getSpeed())).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
                } else {
                    tooltip.add(1, Component.translatable("gui.cti.batched_caster.coolant_invalid").withStyle(ChatFormatting.RED));
                }
            } else {
                tooltip = new ArrayList<>();
                tooltip.add(Component.translatable(hasTank ? "gui.cti.batched_caster.coolant_empty" : "gui.cti.batched_caster.coolant_no_tank"));
            }
            BatchedCasterCoolantModule coolant = controller.getCoolantModule();
            float structureMultiplier = coolant.getClientCoolingMultiplier();
            tooltip.add(Component.translatable("gui.cti.batched_caster.structure_multiplier", formatSpeed(structureMultiplier)).withStyle(ChatFormatting.DARK_AQUA));
            if (coolant.isCooling()) {
                tooltip.add(Component.translatable("gui.cti.batched_caster.total_speed", formatSpeed(structureMultiplier + coolant.getSpeed())).withStyle(ChatFormatting.AQUA));
            }
            renderComponentTooltip(matrices, tooltip, mouseX, mouseY);
        }

        @Nullable
        @Override
        public FluidStack getIngredient(int checkX, int checkY) {
            if (isHovered(checkX, checkY) && !info.isEmpty()) {
                return info.fluid();
            }
            return null;
        }
    }

    /**
     * 替换进度条模块:以冷却状态(0/1)作为"温度",并给出铸造炉专用的提示
     */
    private class CasterMeltingGui extends GuiMeltingModule {
        private static final ScalableElementScreen BAR = new ScalableElementScreen(176, 150, 3, 16, 256, 256);
        private final BatchedCasterControllerBlockEntity controller;
        private final HeatingStructureSideInventoryScreen sideInventory;

        private CasterMeltingGui(BatchedCasterControllerBlockEntity controller, HeatingStructureSideInventoryScreen sideInventory) {
            super(BatchedCasterScreen.this, controller.getMeltingInventory(), () -> controller.getCoolantModule().isCooling() ? 1 : 0, sideInventory::shouldDrawSlot);
            this.controller = controller;
            this.sideInventory = sideInventory;
        }

        @Override
        public void drawHeatTooltips(PoseStack matrices, int mouseX, int mouseY) {
            int checkX = mouseX - leftPos;
            int checkY = mouseY - topPos;
            int cooling = controller.getCoolantModule().isCooling() ? 1 : 0;
            BatchedCasterMeltingModuleInventory inventory = controller.getCasterInventory();
            int slots = Math.min(inventory.getSlots(), menu.slots.size());
            for (int i = 0; i < slots; i++) {
                Slot slot = menu.slots.get(i);
                if (!slot.hasItem() || !sideInventory.shouldDrawSlot(slot)) {
                    continue;
                }
                if (!GuiUtil.isHovered(checkX, checkY, slot.x - 5, slot.y - 1, BAR.w + 1, BAR.h + 2)) {
                    continue;
                }
                int index = slot.getSlotIndex();
                Component tooltip = null;
                if (inventory.getRequiredTime(index) == 0) {
                    tooltip = Component.translatable("gui.cti.batched_caster.no_recipe");
                } else if (inventory.getRequiredTemp(index) > cooling) {
                    tooltip = Component.translatable("gui.cti.batched_caster.no_coolant");
                } else if (inventory.getCurrentTime(index) < 0) {
                    tooltip = Component.translatable("gui.cti.batched_caster.no_output");
                }
                if (tooltip != null) {
                    renderTooltip(matrices, tooltip, mouseX, mouseY);
                }
                break;
            }
        }
    }
}

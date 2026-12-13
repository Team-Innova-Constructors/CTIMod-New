package com.hoshino.cti.client.hud;

import com.hoshino.cti.client.CtiKeyBinding;
import com.hoshino.cti.content.radianceSystem.RadianceHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

/**
 * 掣光流派固有 HUD：屏幕最左侧中间竖直显示的掣光条，以及条右侧的掣光值文字。
 * <p>
 * 掣光值存在工具自身上，所以这里直接读主手工具（客户端能拿到同步过来的工具 NBT）；
 * 只要主手工具带有掣光词条（属于掣光系列工具）就显示整条 HUD，即使掣光值为 0。掣光条以该工具的上限为满值，
 * 在 25%（可触发耀斑）与 60%（掣光祝福）处绘制刻度线。
 */
public class RadianceHud {
    public static final int BAR_WIDTH = 6;
    public static final int BAR_HEIGHT = 80;
    public static final int BAR_LEFT = 5;

    private static final int COLOR_BACKGROUND = 0x66000000;
    private static final int COLOR_NORMAL = 0xFFE8E8E8;
    private static final int COLOR_BLESSING = 0xFFF7D24A;
    private static final int COLOR_OVERLOAD = 0xFFFFF6B0;
    private static final int COLOR_THRESHOLD = 0xFF8A8A8A;
    private static final int COLOR_BLESSING_LINE = 0xFFFFD700;
    private static final int COLOR_TEXT = 0xFFFFFFFF;

    public static final IGuiOverlay RADIANCE_OVERLAY = (gui, poseStack, partialTick, screenWidth, screenHeight) -> {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) return;

        ItemStack stack = minecraft.player.getMainHandItem();
        if (!(stack.getItem() instanceof IModifiable)) return;
        IToolStackView tool = ToolStack.from(stack);

        float radiance = RadianceHandler.getRadiance(tool);
        // 主手是掣光系列工具（带掣光词条）就显示，即使当前掣光值为 0（从未积累或被过载清空）
        if (!RadianceHandler.hasRadianceModifier(tool)) return;

        float max = Math.max(1f, RadianceHandler.getMaxRadiance(tool));

        int left = BAR_LEFT;
        int top = screenHeight / 2 - BAR_HEIGHT / 2;
        int bottom = top + BAR_HEIGHT;

        GuiComponent.fill(poseStack, left - 1, top - 1, left + BAR_WIDTH + 1, bottom + 1, COLOR_BACKGROUND);

        float ratio = Mth.clamp(radiance / max, 0f, 1f);
        int filledHeight = (int) (BAR_HEIGHT * ratio);
        int color = ratio >= 1f ? COLOR_OVERLOAD : ratio >= RadianceHandler.BLESSING_THRESHOLD_RATIO ? COLOR_BLESSING : COLOR_NORMAL;
        GuiComponent.fill(poseStack, left, bottom - filledHeight, left + BAR_WIDTH, bottom, color);

        int flareLine = bottom - (int) (BAR_HEIGHT * RadianceHandler.FLARE_THRESHOLD_RATIO);
        int blessingLine = bottom - (int) (BAR_HEIGHT * RadianceHandler.BLESSING_THRESHOLD_RATIO);
        GuiComponent.fill(poseStack, left - 1, flareLine, left + BAR_WIDTH + 1, flareLine + 1, COLOR_THRESHOLD);
        GuiComponent.fill(poseStack, left - 1, blessingLine, left + BAR_WIDTH + 1, blessingLine + 1, COLOR_BLESSING_LINE);

        Font font = minecraft.font;
        int textX = left + BAR_WIDTH + 5;
        GuiComponent.drawString(poseStack, font, Component.translatable("cti.gui.radiance.value", (int) radiance, (int) max), textX, top, COLOR_TEXT);
        if (ratio >= 1f) {
            GuiComponent.drawString(poseStack, font,
                    Component.translatable("cti.gui.radiance.overload_ready", CtiKeyBinding.RADIANCE_OVERLOAD.getTranslatedKeyMessage()),
                    textX, top + 10, COLOR_OVERLOAD);
        }
    };
}

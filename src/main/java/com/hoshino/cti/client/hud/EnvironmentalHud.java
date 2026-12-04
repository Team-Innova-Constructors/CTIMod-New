package com.hoshino.cti.client.hud;

import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.hoshino.cti.Items.PlanetGuiItem;
import com.hoshino.cti.Cti;
import com.hoshino.cti.register.CtiItem;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

import java.util.List;

public class EnvironmentalHud {
    private static boolean cachedHasTabletCurio = false;
    private static long lastCurioCheckBucket = -1L;

    public static void resetCache() {
        cachedHasTabletCurio = false;
        lastCurioCheckBucket = -1L;
    }

    private static boolean hasTabletCurioCached(Player player) {
        long bucket = player.level.getGameTime() / 10L;
        if (bucket != lastCurioCheckBucket) {
            lastCurioCheckBucket = bucket;
            cachedHasTabletCurio = SuperpositionHandler.hasCurio(player, CtiItem.astra_tablet_5.get());
        }
        return cachedHasTabletCurio;
    }

    public static final List<ChatFormatting> COLOR = List.of(
            ChatFormatting.GREEN,
            ChatFormatting.GOLD,
            ChatFormatting.GOLD,
            ChatFormatting.RED,
            ChatFormatting.DARK_RED,
            ChatFormatting.DARK_RED
    );
    public static final String Str = "cti.gui.environmental.";
    public static final ResourceLocation LV_0 = new ResourceLocation(Cti.MOD_ID, "textures/gui/environmental/lv0.png");
    public static final ResourceLocation LV_1 = new ResourceLocation(Cti.MOD_ID, "textures/gui/environmental/lv1.png");
    public static final ResourceLocation LV_2 = new ResourceLocation(Cti.MOD_ID, "textures/gui/environmental/lv2.png");
    public static final ResourceLocation LV_3 = new ResourceLocation(Cti.MOD_ID, "textures/gui/environmental/lv3.png");
    public static final ResourceLocation LV_4 = new ResourceLocation(Cti.MOD_ID, "textures/gui/environmental/lv4.png");
    public static final ResourceLocation LV_5 = new ResourceLocation(Cti.MOD_ID, "textures/gui/environmental/lv5.png");
    public static final List<ResourceLocation> LVL = List.of(LV_0, LV_1, LV_2, LV_3, LV_4, LV_5);

    public static final ResourceLocation IONIZE = new ResourceLocation(Cti.MOD_ID, "textures/gui/environmental/gui_ionize.png");
    public static final ResourceLocation SCORCH = new ResourceLocation(Cti.MOD_ID, "textures/gui/environmental/gui_scorch.png");
    public static final ResourceLocation FROZEN = new ResourceLocation(Cti.MOD_ID, "textures/gui/environmental/gui_frozen.png");
    public static final ResourceLocation PRESSURE = new ResourceLocation(Cti.MOD_ID, "textures/gui/environmental/gui_pressure.png");


    public static final IGuiOverlay ENVIRONMENT_OVERLAY = ((gui, poseStack, partialTick, width, height) -> {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        Font font = mc.font;
        if (player != null && font != null && (player.getMainHandItem().getItem() instanceof PlanetGuiItem || player.getOffhandItem().getItem() instanceof PlanetGuiItem || hasTabletCurioCached(player))) {
            int x = width / 2;

            float pre_val = EnvironmentalPlayerData.getPressureValue();
            double pre_build = EnvironmentalPlayerData.getPressureBuild() / 2;
            int pre_lvl = (int) Mth.clamp(pre_build, 0.0d, 5.0d);
            int preBuildIdx = pre_build <= 0 ? 0 : Math.min(pre_lvl + 1, 5);
            int player_pre_lvl = pre_val <= 0 ? 0 : Math.min((int) Mth.clamp(pre_val / 50, 0, 4) + 1, 5);

            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderColor(1, 1, 1, 1);
            RenderSystem.setShaderTexture(0, PRESSURE);
            GuiComponent.blit(poseStack, x + 116, height - 82, 0, 0, 16, 16, 16, 16);
            RenderSystem.setShaderTexture(0, LVL.get(preBuildIdx));
            GuiComponent.blit(poseStack, x + 116, height - 82, 0, 0, 16, 16, 16, 16);
            GuiComponent.drawString(poseStack, font,
                    Component.translatable(Str + "pressure_value").append(": ")
                            .append(String.valueOf((int) pre_val))
                            .append("%").withStyle(COLOR.get(player_pre_lvl))
                    , x + 132, height - 82, 255);
            GuiComponent.drawString(poseStack, font,
                    Component.translatable(Str + "pressure_build").append(": ")
                            .append(String.format("%.01f", pre_build * 2))
                            .withStyle(COLOR.get(preBuildIdx))
                    , x + 132, height - 74, 255);


            float ion_val = EnvironmentalPlayerData.getIonizeValue();
            double ion_build = EnvironmentalPlayerData.getIonizeBuild() / 2;
            int ion_lvl = (int) Mth.clamp(ion_build, 0.0d, 5.0d);
            int ionBuildIdx = ion_build <= 0 ? 0 : Math.min(ion_lvl + 1, 5);
            int player_ion_lvl = ion_val <= 0 ? 0 : Math.min((int) Mth.clamp(ion_val / 50, 0, 4) + 1, 5);

            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderColor(1, 1, 1, 1);
            RenderSystem.setShaderTexture(0, IONIZE);
            GuiComponent.blit(poseStack, x + 116, height - 64, 0, 0, 16, 16, 16, 16);
            RenderSystem.setShaderTexture(0, LVL.get(ionBuildIdx));
            GuiComponent.blit(poseStack, x + 116, height - 64, 0, 0, 16, 16, 16, 16);
            GuiComponent.drawString(poseStack, font,
                    Component.translatable(Str + "ionize_value").append(": ")
                            .append(String.valueOf((int) ion_val))
                            .append("%").withStyle(COLOR.get(player_ion_lvl))
                    , x + 132, height - 64, 255);
            GuiComponent.drawString(poseStack, font,
                    Component.translatable(Str + "ionize_build").append(": ")
                            .append(String.format("%.01f", ion_build * 2))
                            .withStyle(COLOR.get(ionBuildIdx))
                    , x + 132, height - 56, 255);


            float sco_val = EnvironmentalPlayerData.getScorchValue();
            double sco_build = EnvironmentalPlayerData.getScorchBuild() / 2;
            int sco_lvl = (int) Mth.clamp(sco_build, 0.0d, 5.0d);
            int scoBuildIdx = sco_build <= 0 ? 0 : Math.min(sco_lvl + 1, 5);
            int player_sco_lvl = sco_val <= 0 ? 0 : Math.min((int) Mth.clamp(sco_val / 50, 0, 4) + 1, 5);

            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderColor(1, 1, 1, 1);
            RenderSystem.setShaderTexture(0, SCORCH);
            GuiComponent.blit(poseStack, x + 116, height - 46, 0, 0, 16, 16, 16, 16);
            RenderSystem.setShaderTexture(0, LVL.get(scoBuildIdx));
            GuiComponent.blit(poseStack, x + 116, height - 46, 0, 0, 16, 16, 16, 16);
            GuiComponent.drawString(poseStack, font,
                    Component.translatable(Str + "scorch_value").append(": ")
                            .append(String.valueOf((int) sco_val))
                            .append("%").withStyle(COLOR.get(player_sco_lvl))
                    , x + 132, height - 46, 255);
            GuiComponent.drawString(poseStack, font,
                    Component.translatable(Str + "scorch_build").append(": ")
                            .append(String.format("%.01f", sco_build * 2))
                            .withStyle(COLOR.get(scoBuildIdx))
                    , x + 132, height - 38, 255);


            float fzn_val = EnvironmentalPlayerData.getFrozenValue();
            double fzn_build = EnvironmentalPlayerData.getFrozenBuild() / 2;
            int fzn_lvl = (int) Mth.clamp(fzn_build, 0.0d, 5.0d);
            int fznBuildIdx = fzn_build <= 0 ? 0 : Math.min(fzn_lvl + 1, 5);
            int player_fzn_lvl = fzn_val <= 0 ? 0 : Math.min((int) Mth.clamp(fzn_val / 50, 0, 4) + 1, 5);

            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderColor(1, 1, 1, 1);
            RenderSystem.setShaderTexture(0, FROZEN);
            GuiComponent.blit(poseStack, x + 116, height - 28, 0, 0, 16, 16, 16, 16);
            RenderSystem.setShaderTexture(0, LVL.get(fznBuildIdx));
            GuiComponent.blit(poseStack, x + 116, height - 28, 0, 0, 16, 16, 16, 16);
            GuiComponent.drawString(poseStack, font,
                    Component.translatable(Str + "frozen_value").append(": ")
                            .append(String.valueOf((int) fzn_val))
                            .append("%").withStyle(COLOR.get(player_fzn_lvl))
                    , x + 132, height - 28, 255);
            GuiComponent.drawString(poseStack, font,
                    Component.translatable(Str + "frozen_build").append(": ")
                            .append(String.format("%.01f", fzn_build * 2))
                            .withStyle(COLOR.get(fznBuildIdx))
                    , x + 132, height - 20, 255);
        }

    });

}

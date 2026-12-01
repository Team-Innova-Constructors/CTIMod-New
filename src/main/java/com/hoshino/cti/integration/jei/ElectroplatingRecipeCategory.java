package com.hoshino.cti.integration.jei;

import com.hoshino.cti.recipe.ElectrodeSide;
import com.hoshino.cti.recipe.ElectroplatingRecipe;
import com.mojang.blaze3d.vertex.PoseStack;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.forge.ForgeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import slimeknights.mantle.fluid.tooltip.FluidTooltipHandler;
import slimeknights.tconstruct.plugin.jei.IRecipeTooltipReplacement;

/**
 * 电镀配方的JEI分类:展示需求流体/需求电极/电镀产物以及需要的炉侧
 */
public class ElectroplatingRecipeCategory implements IRecipeCategory<ElectroplatingRecipe> {
    public static final ResourceLocation UID = com.hoshino.cti.Cti.getResource("electrolyser_electroplating");
    private static final IRecipeTooltipReplacement FLUID_TOOLTIP = (slot, list) ->
            slot.getDisplayedIngredient(ForgeTypes.FLUID_STACK).ifPresent(stack -> FluidTooltipHandler.appendMaterial(stack, list));
    private final IDrawable background;
    private final IDrawable icon;

    public ElectroplatingRecipeCategory(IGuiHelper helper, ItemStack icon) {
        this.background = helper.createBlankDrawable(120, 44);
        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, icon);
    }

    @Override
    public RecipeType<ElectroplatingRecipe> getRecipeType() {
        return com.hoshino.cti.Plugin.JEIPlugin.ELECTROPLATING;
    }

    @Override
    public Component getTitle() {
        return Component.literal("电镀");
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, ElectroplatingRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 4, 5).addIngredient(ForgeTypes.FLUID_STACK, recipe.getFluid())
                .setFluidRenderer(1,false,16,16).addTooltipCallback(FLUID_TOOLTIP);
        builder.addSlot(RecipeIngredientRole.INPUT, 4, 24).addIngredients(recipe.getElectrode());
        builder.addSlot(RecipeIngredientRole.OUTPUT, 96, 14).addItemStack(recipe.getOutput());
    }

    @Override
    public void draw(ElectroplatingRecipe recipe, IRecipeSlotsView recipeSlotsView, PoseStack stack, double mouseX, double mouseY) {
        var font = Minecraft.getInstance().font;
        font.draw(stack, "→", 74, 18, 4144959);
        Component side = recipe.getSide().isCathode()
                ? Component.literal("阴极反应").withStyle(s->s.withColor(0x3B3FC4).withBold(true))
                : Component.literal("阳极反应").withStyle(s->s.withColor(0xC43E40).withBold(true));
        font.draw(stack, side, 26, 16, 0);
        IRecipeCategory.super.draw(recipe, recipeSlotsView, stack, mouseX, mouseY);
    }
}

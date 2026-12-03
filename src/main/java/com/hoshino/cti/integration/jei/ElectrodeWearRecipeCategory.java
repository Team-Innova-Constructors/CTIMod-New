package com.hoshino.cti.integration.jei;

import com.hoshino.cti.recipe.ElectrodeWearRecipe;
import com.mojang.blaze3d.vertex.PoseStack;
import mezz.jei.api.constants.VanillaTypes;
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

/**
 * 电极损耗配方的JEI分类:展示电极寿命与损耗产物
 */
public class ElectrodeWearRecipeCategory implements IRecipeCategory<ElectrodeWearRecipe> {
    public static final ResourceLocation UID = com.hoshino.cti.Cti.getResource("electrolyser_electrode_wear");

    private final IDrawable background;
    private final IDrawable icon;

    public ElectrodeWearRecipeCategory(IGuiHelper helper, ItemStack icon) {
        this.background = helper.createBlankDrawable(120, 44);
        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, icon);
    }

    @Override
    public RecipeType<ElectrodeWearRecipe> getRecipeType() {
        return com.hoshino.cti.Plugin.JEIPlugin.ELECTRODE_WEAR;
    }

    @Override
    public Component getTitle() {
        return Component.literal("电极寿命与损耗产物");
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
    public void setRecipe(IRecipeLayoutBuilder builder, ElectrodeWearRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 4, 14).addIngredients(recipe.getElectrode());
        builder.addSlot(RecipeIngredientRole.OUTPUT, 46, 5).addItemStack(recipe.getProduct(com.hoshino.cti.recipe.ElectrodeSide.ANODE).stack());
        builder.addSlot(RecipeIngredientRole.OUTPUT, 46, 24).addItemStack(recipe.getProduct(com.hoshino.cti.recipe.ElectrodeSide.CATHODE).stack());
    }

    @Override
    public void draw(ElectrodeWearRecipe recipe, IRecipeSlotsView recipeSlotsView, PoseStack stack, double mouseX, double mouseY) {
        var font = Minecraft.getInstance().font;
        var anodeProduct = recipe.getProduct(com.hoshino.cti.recipe.ElectrodeSide.ANODE);
        var cathodeProduct = recipe.getProduct(com.hoshino.cti.recipe.ElectrodeSide.CATHODE);
        font.draw(stack, Component.literal("阳极         ").withStyle(s->s.withColor(0xC43E40).withBold(true))
                .append(Component.literal(recipe.getLifetime(com.hoshino.cti.recipe.ElectrodeSide.ANODE) + "次 ").withStyle(ChatFormatting.DARK_GRAY))
                .append(Component.literal(String.format("%.0f%%", anodeProduct.chance() * 100)).withStyle(ChatFormatting.DARK_GRAY)), 30, 9, 0);
        font.draw(stack, Component.literal("阴极         ").withStyle(s->s.withColor(0x3B3FC4).withBold(true))
                .append(Component.literal(recipe.getLifetime(com.hoshino.cti.recipe.ElectrodeSide.CATHODE) + "次 ").withStyle(ChatFormatting.DARK_GRAY))
                .append(Component.literal(String.format("%.0f%%", cathodeProduct.chance() * 100)).withStyle(ChatFormatting.DARK_GRAY)), 30, 28, 0);
        IRecipeCategory.super.draw(recipe, recipeSlotsView, stack, mouseX, mouseY);
    }
}

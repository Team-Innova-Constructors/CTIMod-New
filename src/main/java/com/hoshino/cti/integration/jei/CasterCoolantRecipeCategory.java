package com.hoshino.cti.integration.jei;

import com.hoshino.cti.Cti;
import com.hoshino.cti.Plugin.JEIPlugin;
import com.hoshino.cti.recipe.CasterCoolantRecipe;
import com.hoshino.cti.register.CtiItem;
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

import java.util.Locale;

/**
 * 铸造炉冷却剂的JEI显示,仿照 {@link MeltingFuelRecipeCategory},用冷却加速倍率替换燃烧温度
 */
public class CasterCoolantRecipeCategory implements IRecipeCategory<CasterCoolantRecipe> {
    public static final ResourceLocation UID = new ResourceLocation(Cti.MOD_ID, "caster_coolant");
    public static final ResourceLocation TEXTURE = new ResourceLocation(Cti.MOD_ID, "textures/gui/jei/gui_melting_fuel.png");

    private final IDrawable background;
    private final IDrawable icon;

    public CasterCoolantRecipeCategory(IGuiHelper helper) {
        this.background = helper.createDrawable(TEXTURE, 0, 0, 140, 26);
        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(CtiItem.BATCHED_CASTER_CONTROLLER.get()));
    }

    @Override
    public RecipeType<CasterCoolantRecipe> getRecipeType() {
        return JEIPlugin.CASTER_COOLANT;
    }

    @Override
    public Component getTitle() {
        return Component.literal("铸造炉冷却剂");
    }

    @Override
    public IDrawable getBackground() {
        return this.background;
    }

    @Override
    public IDrawable getIcon() {
        return this.icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, CasterCoolantRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 5, 5).setFluidRenderer(1, false, 16, 16).addIngredients(ForgeTypes.FLUID_STACK, recipe.getInputs());
    }

    @Override
    public void draw(CasterCoolantRecipe recipe, IRecipeSlotsView recipeSlotsView, PoseStack stack, double mouseX, double mouseY) {
        Component tick = Component.literal("持续时间").append(": ").append(recipe.getDuration() + "ticks").withStyle(ChatFormatting.DARK_GRAY);
        Component speed = Component.literal("冷却加速:+" + String.format(Locale.ROOT, "%.1f", recipe.getSpeed()) + "x").withStyle(ChatFormatting.DARK_GRAY);
        Minecraft.getInstance().font.draw(stack, tick, 26, 4, 0);
        Minecraft.getInstance().font.draw(stack, speed, 26, 14, 0);
        IRecipeCategory.super.draw(recipe, recipeSlotsView, stack, mouseX, mouseY);
    }
}

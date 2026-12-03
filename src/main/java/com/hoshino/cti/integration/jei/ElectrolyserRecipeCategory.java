package com.hoshino.cti.integration.jei;

import com.hoshino.cti.Cti;
import com.hoshino.cti.recipe.ElectrolyserRecipe;
import com.hoshino.cti.register.CtiItem;
import com.mojang.blaze3d.vertex.PoseStack;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.forge.ForgeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated.StartDirection;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import slimeknights.mantle.fluid.tooltip.FluidTooltipHandler;
import slimeknights.tconstruct.plugin.jei.AlloyRecipeCategory;
import slimeknights.tconstruct.plugin.jei.IRecipeTooltipReplacement;

import java.awt.Color;
import java.util.List;

/**
 * 电解炉工作配方(阴极配方/阳极配方)的JEI分类
 * 采用TCon原版合金配方的显示风格,但流体位置镜像反转:左侧一个输入流体,右侧多个输出流体
 * 原温度位置显示电子数量,原燃料位置悬停显示能量消耗
 */
public class ElectrolyserRecipeCategory implements IRecipeCategory<ElectrolyserRecipe> {
    /** 背景图(布局坐标与TCon合金配方一致:172x62面板) */
    private static final ResourceLocation BACKGROUND_LOC = Cti.getResource("textures/gui/jei/electrolysis.png");
    /** 箭头与燃料槽贴图:暂复用TCon合金配方贴图,后续可替换为electrolysis.png内同位置的专属贴图 */
    private static final ResourceLocation ALLOY_LOC = new ResourceLocation("tconstruct", "textures/gui/jei/alloy.png");
    /** 电子数量文本键 */
    private static final String KEY_ELECTRONS = "gui.cti.jei.electrons";
    /** 能量消耗tooltip键 */
    private static final String KEY_ENERGY = "gui.cti.jei.energy";

    /** 流体tooltip:沿用TCon的材料信息格式 */
    private static final IRecipeTooltipReplacement FLUID_TOOLTIP = (slot, list) ->
            slot.getDisplayedIngredient(ForgeTypes.FLUID_STACK).ifPresent(stack -> FluidTooltipHandler.appendMaterial(stack, list));

    private final RecipeType<ElectrolyserRecipe> recipeType;
    private final Component title;
    private final IDrawable background;
    private final IDrawable icon;
    private final IDrawable arrow;
    private final IDrawable tank;

    public ElectrolyserRecipeCategory(IGuiHelper helper, RecipeType<ElectrolyserRecipe> recipeType, Component title, ItemStack icon) {
        this.recipeType = recipeType;
        this.title = title;
        this.background = helper.createDrawable(BACKGROUND_LOC, 0, 0, 172, 62);
        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, icon);
        this.arrow = helper.drawableBuilder(ALLOY_LOC, 172, 0, 24, 17).buildAnimated(200, StartDirection.LEFT, false);
        this.tank = helper.createDrawable(BACKGROUND_LOC, 172, 17, 16, 16);
    }

    @Override
    public RecipeType<ElectrolyserRecipe> getRecipeType() {
        return recipeType;
    }

    @Override
    public Component getTitle() {
        return title;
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
    public void draw(ElectrolyserRecipe recipe, IRecipeSlotsView recipeSlotsView, PoseStack matrices, double mouseX, double mouseY) {
        // 镜像后的箭头位置:输入(左) -> 输出(右)
        arrow.draw(matrices, 58, 21);
        // 原温度位置显示电子数量
        Font font = Minecraft.getInstance().font;
        String electronString = I18n.get(KEY_ELECTRONS);
        font.draw(matrices, electronString, 70 - (font.width(electronString) / 2), 1, Color.GRAY.getRGB());
        String electronCount = ""+recipe.getElectrons();
        font.draw(matrices, electronCount, 70 - (font.width(electronCount) / 2), 9, Color.GRAY.getRGB());
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, ElectrolyserRecipe recipe, IFocusGroup focuses) {
        // 输出:右侧多个流体(合金配方多流体输入区的镜像位置)
        List<List<FluidStack>> outputs = recipe.getOutputs().stream().map(List::of).toList();
        int maxAmount = AlloyRecipeCategory.drawVariableFluids(builder, RecipeIngredientRole.OUTPUT, 105, 11, 48, 32, outputs, recipe.getInput().getAmount(), FLUID_TOOLTIP);
        // 输入:左侧单个流体(合金配方单一输出槽的镜像位置),与输出共用maxAmount保证高度比例一致
        builder.addSlot(RecipeIngredientRole.INPUT, 19, 11)
                .addTooltipCallback(FLUID_TOOLTIP)
                .setFluidRenderer(maxAmount, false, 16, 32)
                .addIngredient(ForgeTypes.FLUID_STACK, recipe.getInput());
        // 能量:原燃料位置,鼠标移上去tooltip显示能量消耗
        builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 62, 43)
                .setOverlay(tank, 0, 0)
                .addItemStack(new ItemStack(CtiItem.SILICATED_ENERGY_STORAGE.get()))
                .addTooltipCallback((slot, tooltip) ->
                        tooltip.add(Component.translatable(KEY_ENERGY, recipe.getEnergy()).withStyle(ChatFormatting.RED)));
    }
}

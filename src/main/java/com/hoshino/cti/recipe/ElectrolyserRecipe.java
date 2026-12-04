package com.hoshino.cti.recipe;

import com.hoshino.cti.register.CtiRecipeTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidStack;
import slimeknights.mantle.data.loadable.common.FluidStackLoadable;
import slimeknights.mantle.data.loadable.field.ConstantField;
import slimeknights.mantle.data.loadable.field.ContextKey;
import slimeknights.mantle.data.loadable.field.LoadableField;
import slimeknights.mantle.data.loadable.primitive.IntLoadable;
import slimeknights.mantle.data.loadable.record.RecordLoadable;

import java.util.List;

/**
 * 电解炉的工作配方(阴极配方/阳极配方)
 * 消耗炉内流体,产出若干新流体,并产生定量的电子数与能耗(电子数与能耗按电极数量翻倍)
 * 序列化采用Mantle的Loadable体系,阴极/阳极分别对应两个序列化器(炉侧由序列化器常量注入)
 */
public class ElectrolyserRecipe implements Recipe<SimpleContainer> {
    /* 复用字段 */
    protected static final LoadableField<FluidStack, ElectrolyserRecipe> INPUT = FluidStackLoadable.REQUIRED_STACK_NBT.requiredField("input", ElectrolyserRecipe::getInput);
    protected static final LoadableField<List<FluidStack>, ElectrolyserRecipe> OUTPUTS = FluidStackLoadable.REQUIRED_STACK_NBT.list(1).requiredField("outputs", ElectrolyserRecipe::getOutputs);
    protected static final LoadableField<Integer, ElectrolyserRecipe> ELECTRONS = IntLoadable.FROM_ONE.requiredField("electrons", ElectrolyserRecipe::getElectrons);
    protected static final LoadableField<Integer, ElectrolyserRecipe> ENERGY = IntLoadable.FROM_ZERO.requiredField("energy", ElectrolyserRecipe::getEnergy);

    /** 阴极配方加载器(炉侧为常量注入,不参与JSON/网络序列化) */
    public static final RecordLoadable<ElectrolyserRecipe> CATHODE_LOADER = RecordLoadable.create(
            ContextKey.ID.requiredField(), new ConstantField<>(ElectrodeSide.CATHODE),
            INPUT, OUTPUTS, ELECTRONS, ENERGY, ElectrolyserRecipe::new);
    /** 阳极配方加载器 */
    public static final RecordLoadable<ElectrolyserRecipe> ANODE_LOADER = RecordLoadable.create(
            ContextKey.ID.requiredField(), new ConstantField<>(ElectrodeSide.ANODE),
            INPUT, OUTPUTS, ELECTRONS, ENERGY, ElectrolyserRecipe::new);

    private final ResourceLocation id;
    private final ElectrodeSide side;
    private final FluidStack input;
    private final List<FluidStack> outputs;
    private final int electrons;
    private final int energy;

    public ElectrolyserRecipe(ResourceLocation id, ElectrodeSide side, FluidStack input, List<FluidStack> outputs, int electrons, int energy) {
        this.id = id;
        this.side = side;
        this.input = input;
        this.outputs = outputs;
        this.electrons = electrons;
        this.energy = energy;
    }

    public ElectrodeSide getSide() {
        return side;
    }

    public FluidStack getInput() {
        return input;
    }

    public List<FluidStack> getOutputs() {
        return outputs;
    }

    public int getElectrons() {
        return electrons;
    }

    public int getEnergy() {
        return energy;
    }

    /**
     * 检测给定的流体层是否满足本配方的输入需求
     */
    public boolean matchesFluid(FluidStack fluid) {
        return !fluid.isEmpty() && fluid.isFluidEqual(input) && fluid.getAmount() >= input.getAmount();
    }

    @Override
    public boolean matches(SimpleContainer pContainer, Level pLevel) {
        return false;
    }

    @Override
    public ItemStack assemble(SimpleContainer pContainer) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int pWidth, int pHeight) {
        return false;
    }

    @Override
    public ItemStack getResultItem() {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return side.isCathode() ? ctiRecipes.ELECTROLYSER_CATHODE_SERIALIZER.get() : ctiRecipes.ELECTROLYSER_ANODE_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return side.isCathode() ? CtiRecipeTypes.ELECTROLYSER_CATHODE.get() : CtiRecipeTypes.ELECTROLYSER_ANODE.get();
    }
}

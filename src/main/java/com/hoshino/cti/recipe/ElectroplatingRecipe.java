package com.hoshino.cti.recipe;

import com.hoshino.cti.register.CtiRecipeTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidStack;
import slimeknights.mantle.data.loadable.common.FluidStackLoadable;
import slimeknights.mantle.data.loadable.common.IngredientLoadable;
import slimeknights.mantle.data.loadable.common.ItemStackLoadable;
import slimeknights.mantle.data.loadable.field.ContextKey;
import slimeknights.mantle.data.loadable.field.LoadableField;
import slimeknights.mantle.data.loadable.primitive.EnumLoadable;
import slimeknights.mantle.data.loadable.record.RecordLoadable;

/**
 * 电镀配方
 * 当电极与炉内流体合适时,一次电解会将电极直接替换为电镀产物,并将该槽标记为已损耗电极
 * 序列化采用Mantle的Loadable体系
 */
public class ElectroplatingRecipe implements Recipe<SimpleContainer> {
    /* 复用字段 */
    protected static final LoadableField<FluidStack, ElectroplatingRecipe> FLUID = FluidStackLoadable.REQUIRED_STACK_NBT.requiredField("fluid", ElectroplatingRecipe::getFluid);
    protected static final LoadableField<ElectrodeSide, ElectroplatingRecipe> SIDE = new EnumLoadable<>(ElectrodeSide.class).requiredField("side", ElectroplatingRecipe::getSide);
    protected static final LoadableField<Ingredient, ElectroplatingRecipe> ELECTRODE = IngredientLoadable.DISALLOW_EMPTY.requiredField("electrode", ElectroplatingRecipe::getElectrode);
    protected static final LoadableField<ItemStack, ElectroplatingRecipe> OUTPUT = ItemStackLoadable.REQUIRED_STACK_NBT.requiredField("output", ElectroplatingRecipe::getOutput);

    /** 加载器 */
    public static final RecordLoadable<ElectroplatingRecipe> LOADER = RecordLoadable.create(
            ContextKey.ID.requiredField(), FLUID, SIDE, ELECTRODE, OUTPUT, ElectroplatingRecipe::new);

    private final ResourceLocation id;
    private final FluidStack fluid;
    private final ElectrodeSide side;
    private final Ingredient electrode;
    private final ItemStack output;

    public ElectroplatingRecipe(ResourceLocation id, FluidStack fluid, ElectrodeSide side, Ingredient electrode, ItemStack output) {
        this.id = id;
        this.fluid = fluid;
        this.side = side;
        this.electrode = electrode;
        this.output = output;
    }

    public boolean matches(FluidStack tankFluid, ItemStack stack, ElectrodeSide side) {
        if (this.side != side || stack.isEmpty() || !electrode.test(stack)) return false;
        return !tankFluid.isEmpty() && tankFluid.isFluidEqual(fluid) && tankFluid.getAmount() >= fluid.getAmount();
    }

    public ItemStack getOutput() {
        return output;
    }

    public FluidStack getFluid() {
        return fluid;
    }

    public Ingredient getElectrode() {
        return electrode;
    }

    public ElectrodeSide getSide() {
        return side;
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
        return output.copy();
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
        return ctiRecipes.ELECTROPLATING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return CtiRecipeTypes.ELECTROPLATING.get();
    }
}

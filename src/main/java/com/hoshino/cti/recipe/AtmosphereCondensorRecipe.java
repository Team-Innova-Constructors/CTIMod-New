package com.hoshino.cti.recipe;

import com.google.gson.JsonObject;
import com.hoshino.cti.Cti;
import com.hoshino.cti.register.CtiRecipeTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidStack;
import slimeknights.mantle.data.loadable.common.FluidStackLoadable;

import javax.annotation.Nullable;

public class AtmosphereCondensorRecipe implements Recipe<SimpleContainer> {
    private final ResourceLocation id;
    private final FluidStack output;
    private final String BiomeString;

    public AtmosphereCondensorRecipe(ResourceLocation id, FluidStack output, String BiomeString) {
        this.id = id;
        this.output = output;
        this.BiomeString = BiomeString;
    }

    @Override
    public boolean matches(SimpleContainer pContainer, Level pLevel) {
        return false;
    }

    public String getBiome() {
        return BiomeString;
    }

    public FluidStack getFluid() {
        return output;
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
        return ctiRecipes.ATMOSPHERE_CONDENSE_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return CtiRecipeTypes.ATMOSPHERE_CONDENSE.get();
    }

    public static class Type implements RecipeType<AtmosphereCondensorRecipe> {
        private Type() {
        }

        public static final Type INSTANCE = new Type();
        public static final String ID = "atmosphere_condense";
    }

    public static class Serializer implements RecipeSerializer<AtmosphereCondensorRecipe> {
        public static final Serializer INSTANCE = new Serializer();
        public static final ResourceLocation ID =
                new ResourceLocation(Cti.MOD_ID, "atmosphere_condense");

        @Override
        public AtmosphereCondensorRecipe fromJson(ResourceLocation pRecipeId, JsonObject pSerializedRecipe) {
            FluidStack output = FluidStackLoadable.REQUIRED_STACK_NBT.getIfPresent(pSerializedRecipe, "output");
            String biome = GsonHelper.getAsString(pSerializedRecipe, "biome");

            return new AtmosphereCondensorRecipe(pRecipeId, output, biome);
        }

        @Override
        public @Nullable AtmosphereCondensorRecipe fromNetwork(ResourceLocation pRecipeId, FriendlyByteBuf pBuffer) {
            FluidStack output = pBuffer.readFluidStack();
            String biome = pBuffer.readUtf();
            return new AtmosphereCondensorRecipe(pRecipeId, output, biome);
        }

        @Override
        public void toNetwork(FriendlyByteBuf pBuffer, AtmosphereCondensorRecipe pRecipe) {
            pBuffer.writeFluidStack(pRecipe.getFluid());
            pBuffer.writeUtf(pRecipe.getBiome());
        }
    }
}

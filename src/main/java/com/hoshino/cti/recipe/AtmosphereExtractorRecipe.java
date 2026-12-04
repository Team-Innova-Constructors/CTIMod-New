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
import slimeknights.mantle.data.loadable.common.ItemStackLoadable;

import javax.annotation.Nullable;

public class AtmosphereExtractorRecipe implements Recipe<SimpleContainer> {
    private final ResourceLocation id;
    private final ItemStack output;
    private final String BiomeString;

    public AtmosphereExtractorRecipe(ResourceLocation id, ItemStack output, String BiomeString) {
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

    @Override
    public ItemStack assemble(SimpleContainer pContainer) {
        return output.copy();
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
        return ctiRecipes.ATMOSPHERE_EXTRACT_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return CtiRecipeTypes.ATMOSPHERE_EXTRACT.get();
    }

    public static class Type implements RecipeType<AtmosphereExtractorRecipe> {
        private Type() {
        }

        public static final Type INSTANCE = new Type();
        public static final String ID = "atmosphere_extract";
    }

    public static class Serializer implements RecipeSerializer<AtmosphereExtractorRecipe> {
        public static final Serializer INSTANCE = new Serializer();
        public static final ResourceLocation ID =
                new ResourceLocation(Cti.MOD_ID, "atmosphere_extract");

        @Override
        public AtmosphereExtractorRecipe fromJson(ResourceLocation pRecipeId, JsonObject pSerializedRecipe) {
            ItemStack output = ItemStackLoadable.REQUIRED_STACK_NBT.getIfPresent(pSerializedRecipe, "output");
            String biome = GsonHelper.getAsString(pSerializedRecipe, "biome");

            return new AtmosphereExtractorRecipe(pRecipeId, output, biome);
        }

        @Override
        public @Nullable AtmosphereExtractorRecipe fromNetwork(ResourceLocation pRecipeId, FriendlyByteBuf pBuffer) {
            ItemStack output = pBuffer.readItem();
            String biome = pBuffer.readUtf();
            return new AtmosphereExtractorRecipe(pRecipeId, output, biome);
        }

        @Override
        public void toNetwork(FriendlyByteBuf pBuffer, AtmosphereExtractorRecipe pRecipe) {
            pBuffer.writeItem(pRecipe.getResultItem());
            pBuffer.writeUtf(pRecipe.getBiome());
        }
    }
}

package com.hoshino.cti.recipe;

import com.google.gson.JsonObject;
import com.hoshino.cti.Cti;
import com.hoshino.cti.register.CtiRecipeTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import slimeknights.mantle.data.loadable.Loadables;

public class PlateSmashRecipe implements Recipe<SimpleContainer> {
    private final ResourceLocation id;
    public final Item outputPlate;
    public final Item input;
    private final boolean circuitCutting;
    public static final PlateSmashRecipe EMPTY = new PlateSmashRecipe(Cti.getResource("empty_plate_smash"), Items.AIR, Items.AIR);

    public PlateSmashRecipe(ResourceLocation id, Item outputPlate, Item input) {
        this(id, outputPlate, input, false);
    }

    public PlateSmashRecipe(ResourceLocation id, Item outputPlate, Item input, boolean circuitCutting) {
        this.id = id;
        this.outputPlate = outputPlate;
        this.input = input;
        this.circuitCutting = circuitCutting;
    }

    @Override
    public boolean matches(SimpleContainer pContainer, Level pLevel) {
        return false;
    }

    @Override
    public ItemStack assemble(SimpleContainer pContainer) {
        return new ItemStack(outputPlate.asItem(), 9);
    }

    @Override
    public boolean canCraftInDimensions(int pWidth, int pHeight) {
        return false;
    }

    @Override
    public ItemStack getResultItem() {
        return new ItemStack(outputPlate.asItem(), 9);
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
        return circuitCutting ? ctiRecipes.CIRCUIT_CUTTING_SERIALIZER.get() : ctiRecipes.PLATE_SMASH_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return circuitCutting ? CtiRecipeTypes.CIRCUIT_CUTTING.get() : CtiRecipeTypes.PLATE_SMASH.get();
    }

    public static class Type implements RecipeType<PlateSmashRecipe> {
        public static PlateSmashRecipe.Type type = new PlateSmashRecipe.Type();
        public static final String ID = "tool_plate_smash";
    }

    public static class Serializer implements RecipeSerializer<PlateSmashRecipe> {
        public static final Serializer INSTANCE = new Serializer(false);
        public static final Serializer CIRCUIT_CUTTING_INSTANCE = new Serializer(true);

        private final boolean circuitCutting;

        public Serializer(boolean circuitCutting) {
            this.circuitCutting = circuitCutting;
        }

        @Override
        public PlateSmashRecipe fromJson(ResourceLocation pRecipeId, JsonObject pSerializedRecipe) {
            Item input = Loadables.ITEM.getIfPresent(pSerializedRecipe, "input");
            Item output = Loadables.ITEM.getIfPresent(pSerializedRecipe, "output");
            return new PlateSmashRecipe(pRecipeId, output, input, circuitCutting);
        }

        @Override
        public @Nullable PlateSmashRecipe fromNetwork(ResourceLocation pRecipeId, FriendlyByteBuf pBuffer) {
            Item output = Loadables.ITEM.decode(pBuffer);
            Item input = Loadables.ITEM.decode(pBuffer);
            return new PlateSmashRecipe(pRecipeId, output, input, circuitCutting);
        }

        @Override
        public void toNetwork(FriendlyByteBuf pBuffer, PlateSmashRecipe pRecipe) {
            Loadables.ITEM.encode(pBuffer, pRecipe.outputPlate);
            Loadables.ITEM.encode(pBuffer, pRecipe.input);
        }
    }
}

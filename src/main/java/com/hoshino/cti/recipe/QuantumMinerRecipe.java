package com.hoshino.cti.recipe;

import com.google.gson.JsonObject;
import com.hoshino.cti.Cti;
import com.hoshino.cti.register.CtiRecipeTypes;
import lombok.Getter;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import slimeknights.mantle.data.loadable.common.ItemStackLoadable;

import javax.annotation.Nullable;

public class QuantumMinerRecipe implements Recipe<SimpleContainer> {
    private final ResourceLocation id;
    private final ItemStack output;
    @Getter
    private final float chance;
    @Getter
    private final boolean advanced;

    public QuantumMinerRecipe(ResourceLocation id, ItemStack output, float chance) {
        this(id, output, chance, false);
    }

    public QuantumMinerRecipe(ResourceLocation id, ItemStack output, float chance, boolean advanced) {
        this.id = id;
        this.output = output;
        this.chance = chance;
        this.advanced = advanced;
    }

    @Override
    public boolean matches(SimpleContainer pContainer, Level pLevel) {
        return false;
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
        return advanced ? ctiRecipes.QUANTUM_MINING_ADVANCED_SERIALIZER.get() : ctiRecipes.QUANTUM_MINING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return advanced ? CtiRecipeTypes.QUANTUM_MINING_ADVANCED.get() : CtiRecipeTypes.QUANTUM_MINING.get();
    }

    public static class Type implements RecipeType<QuantumMinerRecipe> {
        private Type() {
        }

        public static final QuantumMinerRecipe.Type INSTANCE = new QuantumMinerRecipe.Type();
        public static final String ID = "quantum_mining";
    }

    public static class Serializer implements RecipeSerializer<QuantumMinerRecipe> {
        public static final QuantumMinerRecipe.Serializer INSTANCE = new QuantumMinerRecipe.Serializer(false);
        public static final QuantumMinerRecipe.Serializer ADVANCED_INSTANCE = new QuantumMinerRecipe.Serializer(true);
        public static final ResourceLocation ID = new ResourceLocation(Cti.MOD_ID, "quantum_mining");

        private final boolean advanced;

        public Serializer(boolean advanced) {
            this.advanced = advanced;
        }

        @Override
        public QuantumMinerRecipe fromJson(@NotNull ResourceLocation pRecipeId, JsonObject pSerializedRecipe) {
            ItemStack output = ItemStackLoadable.REQUIRED_STACK_NBT.getIfPresent(pSerializedRecipe, "output");
            float chance = GsonHelper.getAsFloat(pSerializedRecipe, "chance");
            return new QuantumMinerRecipe(pRecipeId, output, chance, advanced);
        }

        @Override
        public @Nullable QuantumMinerRecipe fromNetwork(@NotNull ResourceLocation pRecipeId, FriendlyByteBuf pBuffer) {
            ItemStack output = pBuffer.readItem();
            float chance = pBuffer.readFloat();
            return new QuantumMinerRecipe(pRecipeId, output, chance, advanced);
        }

        @Override
        public void toNetwork(FriendlyByteBuf pBuffer, QuantumMinerRecipe pRecipe) {
            pBuffer.writeItem(pRecipe.getResultItem());
            pBuffer.writeFloat(pRecipe.chance);
        }
    }
}

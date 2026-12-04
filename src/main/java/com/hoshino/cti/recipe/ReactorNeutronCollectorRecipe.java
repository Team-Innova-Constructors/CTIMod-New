package com.hoshino.cti.recipe;

import com.google.gson.JsonObject;
import com.hoshino.cti.Cti;
import com.hoshino.cti.register.CtiRecipeTypes;
import committee.nova.mods.avaritia.init.registry.ModItems;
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
import slimeknights.mantle.data.loadable.common.ItemStackLoadable;

import javax.annotation.Nullable;

public class ReactorNeutronCollectorRecipe implements Recipe<SimpleContainer> {
    private final ResourceLocation id;
    private final ItemStack output;
    private final ItemStack catalyst;
    private final float consumption_rate;
    @Getter
    private final float efficiency;

    public ReactorNeutronCollectorRecipe(ResourceLocation id, ItemStack output, float efficiency, float consumption, ItemStack catalyst) {
        this.id = id;
        this.output = output;
        this.efficiency = efficiency;
        this.consumption_rate = consumption;
        this.catalyst = catalyst;
    }

    @Override
    public boolean matches(SimpleContainer pContainer, Level pLevel) {
        return false;
    }

    public float getConsumptionRate() {
        return consumption_rate;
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

    public ItemStack getCatalyst() {
        return catalyst.copy();
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ctiRecipes.REACTOR_NEUTRON_COLLECT_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return CtiRecipeTypes.REACTOR_NEUTRON_COLLECT.get();
    }

    public static class Type implements RecipeType<ReactorNeutronCollectorRecipe> {
        private Type() {
        }

        public static final Type INSTANCE = new Type();
        public static final String ID = "reactor_neutron_collect";
    }

    public static class Serializer implements RecipeSerializer<ReactorNeutronCollectorRecipe> {
        public static final Serializer INSTANCE = new Serializer();
        public static final ResourceLocation ID =
                new ResourceLocation(Cti.MOD_ID, "reactor_neutron_collect");

        @Override
        public ReactorNeutronCollectorRecipe fromJson(ResourceLocation pRecipeId, JsonObject pSerializedRecipe) {
            ItemStack output = pSerializedRecipe.has("output")
                    ? ItemStackLoadable.REQUIRED_STACK_NBT.getIfPresent(pSerializedRecipe, "output")
                    : new ItemStack(ModItems.neutron_pile.get());
            float efficiency = GsonHelper.getAsFloat(pSerializedRecipe, "efficiency");
            float consumption = GsonHelper.getAsFloat(pSerializedRecipe, "consumption_rate");
            ItemStack catalyst = ItemStackLoadable.REQUIRED_STACK_NBT.getIfPresent(pSerializedRecipe, "catalyst");
            return new ReactorNeutronCollectorRecipe(pRecipeId, output, efficiency, consumption, catalyst);
        }

        @Override
        public @Nullable ReactorNeutronCollectorRecipe fromNetwork(ResourceLocation pRecipeId, FriendlyByteBuf pBuffer) {
            ItemStack output = pBuffer.readItem();
            float efficiency = pBuffer.readFloat();
            float consumptionRate = pBuffer.readFloat();
            ItemStack catalyst = pBuffer.readItem();
            return new ReactorNeutronCollectorRecipe(pRecipeId, output, efficiency, consumptionRate, catalyst);
        }

        @Override
        public void toNetwork(FriendlyByteBuf pBuffer, ReactorNeutronCollectorRecipe pRecipe) {
            pBuffer.writeItem(pRecipe.getResultItem());
            pBuffer.writeFloat(pRecipe.efficiency);
            pBuffer.writeFloat(pRecipe.consumption_rate);
            pBuffer.writeItem(pRecipe.getCatalyst());
        }
    }
}

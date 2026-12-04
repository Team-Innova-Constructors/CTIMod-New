package com.hoshino.cti.integration.jei;

import com.hoshino.cti.Cti;
import com.hoshino.cti.Plugin.JEIPlugin;
import com.hoshino.cti.recipe.QuantumMinerRecipe;
import com.hoshino.cti.register.CtiItem;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class QuantumMinerAdvancedRecipeCategory extends QuantumMinerRecipeCategory {
    public static final ResourceLocation UID = new ResourceLocation(Cti.MOD_ID, "quantum_mining_advanced");

    public QuantumMinerAdvancedRecipeCategory(IGuiHelper helper) {
        super(helper, new ItemStack(CtiItem.quantum_miner_advanced.get()));
    }

    @Override
    public RecipeType<QuantumMinerRecipe> getRecipeType() {
        return JEIPlugin.QUANTUM_MINING_ADVANCED;
    }

    @Override
    public Component getTitle() {
        return Component.literal("高级量子开采");
    }
}

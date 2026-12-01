package com.hoshino.cti.register;

import com.hoshino.cti.Cti;
import com.hoshino.cti.recipe.ElectrodeWearRecipe;
import com.hoshino.cti.recipe.ElectrolyserRecipe;
import com.hoshino.cti.recipe.ElectroplatingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class CtiRecipeTypes {
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(ForgeRegistries.RECIPE_TYPES, Cti.MOD_ID);

    //电解炉工作配方(阴极/阳极两个类型)
    public static final RegistryObject<RecipeType<ElectrolyserRecipe>> ELECTROLYSER_CATHODE = RECIPE_TYPES.register("electrolyser_cathode", () -> new RecipeType<>() {
        @Override
        public String toString() {
            return Cti.MOD_ID + ":electrolyser_cathode";
        }
    });
    public static final RegistryObject<RecipeType<ElectrolyserRecipe>> ELECTROLYSER_ANODE = RECIPE_TYPES.register("electrolyser_anode", () -> new RecipeType<>() {
        @Override
        public String toString() {
            return Cti.MOD_ID + ":electrolyser_anode";
        }
    });
    //电极损耗配方
    public static final RegistryObject<RecipeType<ElectrodeWearRecipe>> ELECTRODE_WEAR = RECIPE_TYPES.register("electrolyser_electrode_wear", () -> new RecipeType<>() {
        @Override
        public String toString() {
            return Cti.MOD_ID + ":electrolyser_electrode_wear";
        }
    });
    //电镀配方
    public static final RegistryObject<RecipeType<ElectroplatingRecipe>> ELECTROPLATING = RECIPE_TYPES.register("electrolyser_electroplating", () -> new RecipeType<>() {
        @Override
        public String toString() {
            return Cti.MOD_ID + ":electrolyser_electroplating";
        }
    });
}

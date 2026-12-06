package com.hoshino.cti.register;

import com.hoshino.cti.Cti;
import com.hoshino.cti.recipe.*;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class CtiRecipeTypes {
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(ForgeRegistries.RECIPE_TYPES, Cti.MOD_ID);

    private static <T extends Recipe<?>> RegistryObject<RecipeType<T>> register(String name) {
        return RECIPE_TYPES.register(name, () -> new RecipeType<>() {
            @Override
            public String toString() {
                return Cti.MOD_ID + ":" + name;
            }
        });
    }

    //电解炉工作配方(阴极/阳极两个类型)
    public static final RegistryObject<RecipeType<ElectrolyserRecipe>> ELECTROLYSER_CATHODE = register("electrolyser_cathode");
    public static final RegistryObject<RecipeType<ElectrolyserRecipe>> ELECTROLYSER_ANODE = register("electrolyser_anode");
    //电极损耗配方
    public static final RegistryObject<RecipeType<ElectrodeWearRecipe>> ELECTRODE_WEAR = register("electrolyser_electrode_wear");
    //电镀配方
    public static final RegistryObject<RecipeType<ElectroplatingRecipe>> ELECTROPLATING = register("electrolyser_electroplating");
    //铸造炉冷却剂
    public static final RegistryObject<RecipeType<CasterCoolantRecipe>> CASTER_COOLANT = register("caster_coolant");

    //机器/工具自定义配方
    public static final RegistryObject<RecipeType<AtmosphereCondensorRecipe>> ATMOSPHERE_CONDENSE = register("atmosphere_condense");
    public static final RegistryObject<RecipeType<AtmosphereExtractorRecipe>> ATMOSPHERE_EXTRACT = register("atmosphere_extract");
    public static final RegistryObject<RecipeType<QuantumMinerRecipe>> QUANTUM_MINING = register("quantum_mining");
    public static final RegistryObject<RecipeType<QuantumMinerRecipe>> QUANTUM_MINING_ADVANCED = register("quantum_mining_advanced");
    public static final RegistryObject<RecipeType<ReactorNeutronCollectorRecipe>> REACTOR_NEUTRON_COLLECT = register("reactor_neutron_collect");
    public static final RegistryObject<RecipeType<AnnihilationPanelRecipe>> PANEL_RECIPE = register("panel_recipe");
    public static final RegistryObject<RecipeType<ReactiveFlowerRecipe>> REACTIVE_FLOWER = register("reactive_flower");
    public static final RegistryObject<RecipeType<PlateSmashRecipe>> PLATE_SMASH = register("tool_plate_smash");
    public static final RegistryObject<RecipeType<PlateSmashRecipe>> CIRCUIT_CUTTING = register("tool_circuit_cut");
}

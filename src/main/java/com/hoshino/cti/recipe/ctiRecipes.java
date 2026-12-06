package com.hoshino.cti.recipe;

import com.hoshino.cti.Cti;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import slimeknights.mantle.recipe.helper.LoadableRecipeSerializer;
import slimeknights.mantle.registration.deferred.SynchronizedDeferredRegister;
import slimeknights.tconstruct.common.recipe.RecipeCacheInvalidator;

import java.util.concurrent.atomic.AtomicLong;


public class ctiRecipes {
    private static final AtomicLong RELOAD_VERSION = new AtomicLong(0L);

    static {
        RecipeCacheInvalidator.addReloadListener(client -> RELOAD_VERSION.incrementAndGet());
    }

    public static long getReloadVersion() {
        return RELOAD_VERSION.get();
    }

    public static void invalidateCaches() {
        RELOAD_VERSION.incrementAndGet();
    }

    public static final SynchronizedDeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = SynchronizedDeferredRegister
            .create(ForgeRegistries.RECIPE_SERIALIZERS, Cti.MOD_ID);

    public static final RegistryObject<RecipeSerializer<EtchingRecipe>> ETCHING_RECIPE_SERIALIZER = RECIPE_SERIALIZERS
            .register("modifier_etching",() -> LoadableRecipeSerializer.of(EtchingRecipe.LOADER));

    public static final RegistryObject<RecipeSerializer<ElectrolyserRecipe>> ELECTROLYSER_CATHODE_SERIALIZER = RECIPE_SERIALIZERS
            .register("electrolyser_cathode",() -> LoadableRecipeSerializer.of(ElectrolyserRecipe.CATHODE_LOADER));
    public static final RegistryObject<RecipeSerializer<ElectrolyserRecipe>> ELECTROLYSER_ANODE_SERIALIZER = RECIPE_SERIALIZERS
            .register("electrolyser_anode",() -> LoadableRecipeSerializer.of(ElectrolyserRecipe.ANODE_LOADER));
    public static final RegistryObject<RecipeSerializer<ElectrodeWearRecipe>> ELECTRODE_WEAR_SERIALIZER = RECIPE_SERIALIZERS
            .register("electrolyser_electrode_wear",() -> LoadableRecipeSerializer.of(ElectrodeWearRecipe.LOADER));
    public static final RegistryObject<RecipeSerializer<ElectroplatingRecipe>> ELECTROPLATING_SERIALIZER = RECIPE_SERIALIZERS
            .register("electrolyser_electroplating",() -> LoadableRecipeSerializer.of(ElectroplatingRecipe.LOADER));
    public static final RegistryObject<RecipeSerializer<CasterCoolantRecipe>> CASTER_COOLANT_SERIALIZER = RECIPE_SERIALIZERS
            .register("caster_coolant",() -> LoadableRecipeSerializer.of(CasterCoolantRecipe.LOADER));

    public static final RegistryObject<RecipeSerializer<AtmosphereCondensorRecipe>> ATMOSPHERE_CONDENSE_SERIALIZER = RECIPE_SERIALIZERS
            .register("atmosphere_condense", () -> AtmosphereCondensorRecipe.Serializer.INSTANCE);
    public static final RegistryObject<RecipeSerializer<AtmosphereExtractorRecipe>> ATMOSPHERE_EXTRACT_SERIALIZER = RECIPE_SERIALIZERS
            .register("atmosphere_extract", () -> AtmosphereExtractorRecipe.Serializer.INSTANCE);
    public static final RegistryObject<RecipeSerializer<QuantumMinerRecipe>> QUANTUM_MINING_SERIALIZER = RECIPE_SERIALIZERS
            .register("quantum_mining", () -> QuantumMinerRecipe.Serializer.INSTANCE);
    public static final RegistryObject<RecipeSerializer<QuantumMinerRecipe>> QUANTUM_MINING_ADVANCED_SERIALIZER = RECIPE_SERIALIZERS
            .register("quantum_mining_advanced", () -> QuantumMinerRecipe.Serializer.ADVANCED_INSTANCE);
    public static final RegistryObject<RecipeSerializer<ReactorNeutronCollectorRecipe>> REACTOR_NEUTRON_COLLECT_SERIALIZER = RECIPE_SERIALIZERS
            .register("reactor_neutron_collect", () -> ReactorNeutronCollectorRecipe.Serializer.INSTANCE);
    public static final RegistryObject<RecipeSerializer<AnnihilationPanelRecipe>> PANEL_RECIPE_SERIALIZER = RECIPE_SERIALIZERS
            .register("panel_recipe", () -> AnnihilationPanelRecipe.Serializer.INSTANCE);
    public static final RegistryObject<RecipeSerializer<ReactiveFlowerRecipe>> REACTIVE_FLOWER_SERIALIZER = RECIPE_SERIALIZERS
            .register("reactive_flower", () -> ReactiveFlowerRecipe.Serializer.INSTANCE);
    public static final RegistryObject<RecipeSerializer<PlateSmashRecipe>> PLATE_SMASH_SERIALIZER = RECIPE_SERIALIZERS
            .register("tool_plate_smash", () -> PlateSmashRecipe.Serializer.INSTANCE);
    public static final RegistryObject<RecipeSerializer<PlateSmashRecipe>> CIRCUIT_CUTTING_SERIALIZER = RECIPE_SERIALIZERS
            .register("tool_circuit_cut", () -> PlateSmashRecipe.Serializer.CIRCUIT_CUTTING_INSTANCE);


    public static void register(IEventBus eventBus) {
        RECIPE_SERIALIZERS.register(eventBus);
    }
}

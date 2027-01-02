package com.hoshino.cti.Plugin;

import appeng.core.definitions.AEParts;
import blusunrize.immersiveengineering.api.crafting.IERecipeTypes;
import blusunrize.immersiveengineering.api.excavator.MineralMix;
import blusunrize.immersiveengineering.common.items.EngineersBlueprintItem;
import blusunrize.immersiveengineering.common.register.IEBlocks;
import com.c2h6s.etshtinker.init.ItemReg.etshtinkerItems;
import com.c2h6s.etshtinker.tools.stats.PlasmaGeneratorMaterialStats;
import com.c2h6s.etshtinker.tools.stats.ionizerMaterialStats;
import com.hoshino.cti.Items.BiomeInfoItem;
import com.hoshino.cti.Cti;
import com.hoshino.cti.client.Screen.ElectrolyserScreen;
import com.hoshino.cti.integration.jei.*;
import com.hoshino.cti.recipe.*;
import com.hoshino.cti.register.CtiItem;
import com.hoshino.cti.register.CtiModifiers;
import com.hoshino.cti.util.BiomeUtil;
import com.hoshino.cti.util.CommonUtil;
import com.marth7th.solidarytinker.tools.Stats.PerceptionCoreStats;
import com.marth7th.solidarytinker.tools.Stats.SoulGeHeartMaterialStats;
import com.xiaoyue.tinkers_ingenuity.content.library.tools.TIMaterialStats;
import com.xiaoyue.tinkers_ingenuity.content.tools.stats.BatteryMaterialStats;
import com.xiaoyue.tinkers_ingenuity.content.tools.stats.CurioMainMaterialStats;
import com.xiaoyue.tinkers_ingenuity.content.tools.stats.LaserMediumMaterialStats;
import com.xiaoyue.tinkers_ingenuity.content.tools.stats.TIExtraMaterialStats;
import me.paypur.tconjei.Utils;
import me.paypur.tconjei.jei.MaterialStatsWrapper;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.recipe.TinkerRecipeTypes;
import slimeknights.tconstruct.library.recipe.fuel.MeltingFuel;
import slimeknights.tconstruct.library.tools.item.IModifiableDisplay;
import slimeknights.tconstruct.plugin.jei.TConstructJEIConstants;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;
import slimeknights.tconstruct.smeltery.client.screen.MelterScreen;
import slimeknights.tconstruct.tables.TinkerTables;
import slimeknights.tconstruct.tools.TinkerTools;

import java.util.List;

@JeiPlugin
public class JEIPlugin implements IModPlugin {
    public static RecipeType<AtmosphereExtractorRecipe> ATMOSPHERE_EXTRACT = new RecipeType<>(AtmosphereExtractRecipeCategory.UID, AtmosphereExtractorRecipe.class);
    public static RecipeType<AtmosphereCondensorRecipe> ATMOSPHERE_CONDENSE = new RecipeType<>(AtmosphereCondenseRecipeCategory.UID, AtmosphereCondensorRecipe.class);
    public static RecipeType<QuantumMinerRecipe> QUANTUM_MINING = new RecipeType<>(QuantumMinerRecipeCategory.UID, QuantumMinerRecipe.class);
    public static RecipeType<QuantumMinerRecipe> QUANTUM_MINING_ADVANCED = new RecipeType<>(QuantumMinerAdvancedRecipeCategory.UID, QuantumMinerRecipe.class);
    public static RecipeType<ReactorNeutronCollectorRecipe> NEUTRON_COLLECTING = new RecipeType<>(ReactorNeutronCollectorRecipeCategory.UID, ReactorNeutronCollectorRecipe.class);
    public static RecipeType<MineralMix> MINERAL_MIX = new RecipeType<>(ImmersiveMineRecipeCategory.UID, MineralMix.class);
    public static RecipeType<MeltingFuel> MELTING_FUEL = new RecipeType<>(MeltingFuelRecipeCategory.UID, MeltingFuel.class);
    public static RecipeType<AnnihilationPanelRecipe> PANEL_RECIPE = new RecipeType<>(AnnihilationPanelRecipeCategory.UID, AnnihilationPanelRecipe.class);
    public static RecipeType<ReactiveFlowerRecipe> REACTIVE_FLOWER = new RecipeType<>(ReactiveFlowerRecipeCategory.UID, ReactiveFlowerRecipe.class);
    public static RecipeType<CursedDropRecipe> CURSED_DROPS = new RecipeType<>(CursedDropRecipeCategory.UID, CursedDropRecipe.class);
    public static RecipeType<PlateSmashRecipe> PLATE_SMASH = new RecipeType<>(ToolPlateSmashRecipeCategory.UID, PlateSmashRecipe.class);
    public static RecipeType<PlateSmashRecipe> CIRCUIT_CUTTING = new RecipeType<>(ToolCircuitCuttingRecipeCategory.UID, PlateSmashRecipe.class);
    public static RecipeType<MaterialStatsWrapper> CURIO_STATS = RecipeType.create("cti", "curio_stats", MaterialStatsWrapper.class);
    public static RecipeType<MaterialStatsWrapper> ST_STATS = RecipeType.create("cti", "st_stats", MaterialStatsWrapper.class);
    public static RecipeType<MaterialStatsWrapper> ETST_STATS = RecipeType.create("cti", "etst_stats", MaterialStatsWrapper.class);
    public static RecipeType<MaterialStatsWrapper> LASER_GUN_STATS = RecipeType.create("cti", "laser_gun_stats", MaterialStatsWrapper.class);
    //电解炉相关
    public static final ResourceLocation ELECTROLYSER_CATHODE_UID = new ResourceLocation(Cti.MOD_ID, "electrolyser_cathode");
    public static final ResourceLocation ELECTROLYSER_ANODE_UID = new ResourceLocation(Cti.MOD_ID, "electrolyser_anode");
    public static final RecipeType<com.hoshino.cti.recipe.ElectrolyserRecipe> ELECTROLYSER_CATHODE = new RecipeType<>(ELECTROLYSER_CATHODE_UID, com.hoshino.cti.recipe.ElectrolyserRecipe.class);
    public static final RecipeType<com.hoshino.cti.recipe.ElectrolyserRecipe> ELECTROLYSER_ANODE = new RecipeType<>(ELECTROLYSER_ANODE_UID, com.hoshino.cti.recipe.ElectrolyserRecipe.class);
    public static final RecipeType<com.hoshino.cti.recipe.ElectrodeWearRecipe> ELECTRODE_WEAR = new RecipeType<>(com.hoshino.cti.integration.jei.ElectrodeWearRecipeCategory.UID, com.hoshino.cti.recipe.ElectrodeWearRecipe.class);
    public static final RecipeType<com.hoshino.cti.recipe.ElectroplatingRecipe> ELECTROPLATING = new RecipeType<>(com.hoshino.cti.integration.jei.ElectroplatingRecipeCategory.UID, com.hoshino.cti.recipe.ElectroplatingRecipe.class);
    //铸造炉冷却剂
    public static final RecipeType<CasterCoolantRecipe> CASTER_COOLANT = new RecipeType<>(CasterCoolantRecipeCategory.UID, CasterCoolantRecipe.class);

    @Override
    public ResourceLocation getPluginUid() {
        return new ResourceLocation(Cti.MOD_ID, "jei");
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        //自动化蓝图: 按蓝图category区分JEI子类型, 与IE普通蓝图行为一致
        registration.registerSubtypeInterpreter(
                VanillaTypes.ITEM_STACK,
                CtiItem.auto_blueprint.get(),
                (stack, $) -> EngineersBlueprintItem.getCategory(stack)
        );
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new AtmosphereExtractRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new AtmosphereCondenseRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new QuantumMinerRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new QuantumMinerAdvancedRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new ReactorNeutronCollectorRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new ImmersiveMineRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new MeltingFuelRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new AnnihilationPanelRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new ReactiveFlowerRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new CursedDropRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new ToolPlateSmashRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new ToolCircuitCuttingRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new TinkerCurioStatsCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new TinkerEtSTStatsCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new TinkerSTStatsCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new com.hoshino.cti.integration.jei.ElectrolyserRecipeCategory(registration.getJeiHelpers().getGuiHelper(), ELECTROLYSER_CATHODE, Component.literal("阴极电解"), new ItemStack(CtiItem.ELECTROLYSER_CATHODE_CONTROLLER.get())));
        registration.addRecipeCategories(new com.hoshino.cti.integration.jei.ElectrolyserRecipeCategory(registration.getJeiHelpers().getGuiHelper(), ELECTROLYSER_ANODE, Component.literal("阳极电解"), new ItemStack(CtiItem.ELECTROLYSER_ANODE_CONTROLLER.get())));
        registration.addRecipeCategories(new com.hoshino.cti.integration.jei.ElectrodeWearRecipeCategory(registration.getJeiHelpers().getGuiHelper(), new ItemStack(CtiItem.ELECTROLYSER_CATHODE_CONTROLLER.get())));
        registration.addRecipeCategories(new com.hoshino.cti.integration.jei.ElectroplatingRecipeCategory(registration.getJeiHelpers().getGuiHelper(), new ItemStack(CtiItem.ELECTROLYSER_ANODE_CONTROLLER.get())));
        registration.addRecipeCategories(new CasterCoolantRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new TinkerLaserGunStatsCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        List<AtmosphereExtractorRecipe> recipesExtract = List.copyOf(RecipeMap.ExtractorRecipeList);
        List<AtmosphereCondensorRecipe> recipesCondense = List.copyOf(RecipeMap.CondensorRecipeList);
        List<QuantumMinerRecipe> quantumMining = List.copyOf(RecipeMap.MinerRecipeList);
        List<QuantumMinerRecipe> quantumMiningAdvanced = List.copyOf(RecipeMap.AdvancedMinerRecipeList);
        List<ReactorNeutronCollectorRecipe> neutronCollecting = List.copyOf(RecipeMap.NeutronRecipeList);
        List<AnnihilationPanelRecipe> panelRecipes = List.copyOf(RecipeMap.ANNIHILATION_PANEL_RECIPES);
        List<ReactiveFlowerRecipe> reactiveFlowerRecipes = List.copyOf(RecipeMap.getReactiveFlowerRecipes().values());

        registration.addRecipes(ATMOSPHERE_EXTRACT, recipesExtract);
        registration.addRecipes(ATMOSPHERE_CONDENSE, recipesCondense);
        registration.addRecipes(QUANTUM_MINING, quantumMining);
        registration.addRecipes(QUANTUM_MINING_ADVANCED, quantumMiningAdvanced);
        registration.addRecipes(NEUTRON_COLLECTING, neutronCollecting);
        registration.addRecipes(PANEL_RECIPE,panelRecipes);
        registration.addRecipes(REACTIVE_FLOWER,reactiveFlowerRecipes);
        registration.addRecipes(CURSED_DROPS,CursedDropRecipe.createAll());
        registration.addRecipes(PLATE_SMASH,List.copyOf(RecipeMap.getPlateSmashRecipes().values()));
        registration.addRecipes(CIRCUIT_CUTTING,List.copyOf(RecipeMap.getCircuitCuttingRecipes().values()));

        if (Minecraft.getInstance().level != null) {
            var recipeManager = Minecraft.getInstance().level.getRecipeManager();
            List<MineralMix> mineralMixes = recipeManager.getAllRecipesFor(IERecipeTypes.MINERAL_MIX.get());
            List<MeltingFuel> meltingFuels = recipeManager.getAllRecipesFor(TinkerRecipeTypes.FUEL.get());

            registration.addRecipes(MINERAL_MIX, mineralMixes);
            registration.addRecipes(MELTING_FUEL, meltingFuels);
            // 数据包/KJS注册的机器与工具配方
            registration.addRecipes(ATMOSPHERE_EXTRACT, recipeManager.getAllRecipesFor(com.hoshino.cti.register.CtiRecipeTypes.ATMOSPHERE_EXTRACT.get()));
            registration.addRecipes(ATMOSPHERE_CONDENSE, recipeManager.getAllRecipesFor(com.hoshino.cti.register.CtiRecipeTypes.ATMOSPHERE_CONDENSE.get()));
            registration.addRecipes(QUANTUM_MINING, recipeManager.getAllRecipesFor(com.hoshino.cti.register.CtiRecipeTypes.QUANTUM_MINING.get()));
            registration.addRecipes(QUANTUM_MINING_ADVANCED, recipeManager.getAllRecipesFor(com.hoshino.cti.register.CtiRecipeTypes.QUANTUM_MINING_ADVANCED.get()));
            registration.addRecipes(NEUTRON_COLLECTING, recipeManager.getAllRecipesFor(com.hoshino.cti.register.CtiRecipeTypes.REACTOR_NEUTRON_COLLECT.get()));
            registration.addRecipes(PANEL_RECIPE, recipeManager.getAllRecipesFor(com.hoshino.cti.register.CtiRecipeTypes.PANEL_RECIPE.get()));
            registration.addRecipes(REACTIVE_FLOWER, recipeManager.getAllRecipesFor(com.hoshino.cti.register.CtiRecipeTypes.REACTIVE_FLOWER.get()));
            registration.addRecipes(PLATE_SMASH, recipeManager.getAllRecipesFor(com.hoshino.cti.register.CtiRecipeTypes.PLATE_SMASH.get()));
            registration.addRecipes(CIRCUIT_CUTTING, recipeManager.getAllRecipesFor(com.hoshino.cti.register.CtiRecipeTypes.CIRCUIT_CUTTING.get()));
            // 电解炉配方
            registration.addRecipes(ELECTROLYSER_CATHODE, recipeManager.getAllRecipesFor(com.hoshino.cti.register.CtiRecipeTypes.ELECTROLYSER_CATHODE.get()));
            registration.addRecipes(ELECTROLYSER_ANODE, recipeManager.getAllRecipesFor(com.hoshino.cti.register.CtiRecipeTypes.ELECTROLYSER_ANODE.get()));
            registration.addRecipes(ELECTRODE_WEAR, recipeManager.getAllRecipesFor(com.hoshino.cti.register.CtiRecipeTypes.ELECTRODE_WEAR.get()));
            registration.addRecipes(ELECTROPLATING, recipeManager.getAllRecipesFor(com.hoshino.cti.register.CtiRecipeTypes.ELECTROPLATING.get()));
            // 铸造炉冷却剂
            registration.addRecipes(CASTER_COOLANT, recipeManager.getAllRecipesFor(com.hoshino.cti.register.CtiRecipeTypes.CASTER_COOLANT.get()));
        }

        BiomeUtil.INFO_LIST.forEach(string -> {
            ResourceLocation location = new ResourceLocation(string);
            ItemStack stack = new ItemStack(CtiItem.BIOMES_ITEM.get());
            stack.getOrCreateTag().putString(BiomeInfoItem.KEY_BIOMES,string);
            registration.addIngredientInfo(stack, VanillaTypes.ITEM_STACK, Component.translatable("info.biomes."+location.toLanguageKey()));
        });

        List<MaterialStatsWrapper> statsWrappers = Utils.getMaterialWrappers();
        registration.addRecipes(CURIO_STATS, statsWrappers.stream().filter((w) ->
                w.hasStats(List.of(TIExtraMaterialStats.CURIO_EXTRA.getIdentifier(), CurioMainMaterialStats.ID))).toList());
        registration.addRecipes(ETST_STATS, statsWrappers.stream().filter((w) ->
                w.hasStats(List.of(PlasmaGeneratorMaterialStats.ID, ionizerMaterialStats.ID))).toList());
        registration.addRecipes(ST_STATS, statsWrappers.stream().filter((w) ->
                w.hasStats(List.of(SoulGeHeartMaterialStats.ID, PerceptionCoreStats.ID))).toList());
        registration.addRecipes(LASER_GUN_STATS, statsWrappers.stream().filter((w) ->
                w.hasStats(List.of(LaserMediumMaterialStats.ID, BatteryMaterialStats.ID))).toList());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(CtiItem.atmosphere_extractor.get()), ATMOSPHERE_EXTRACT);
        registration.addRecipeCatalyst(new ItemStack(CtiItem.atmosphere_condensator.get()), ATMOSPHERE_CONDENSE);
        registration.addRecipeCatalyst(new ItemStack(CtiItem.quantum_miner.get()), QUANTUM_MINING);
        registration.addRecipeCatalyst(new ItemStack(CtiItem.quantum_miner_advanced.get()), QUANTUM_MINING_ADVANCED);
        registration.addRecipeCatalyst(new ItemStack(CtiItem.reactor_neutron_collector.get()), NEUTRON_COLLECTING);
        registration.addRecipeCatalyst(new ItemStack(IEBlocks.Multiblocks.EXCAVATOR), MINERAL_MIX);
        registration.addRecipeCatalyst(new ItemStack(CtiItem.REACTIVE_FLOWER.get()),REACTIVE_FLOWER);
        registration.addRecipeCatalyst(new ItemStack(CtiItem.FLOATING_REACTIVE_FLOWER.get()),REACTIVE_FLOWER);

        registration.addRecipeCatalyst(new ItemStack(TinkerSmeltery.smelteryController), MELTING_FUEL);
        registration.addRecipeCatalyst(new ItemStack(TinkerSmeltery.scorchedAlloyer), MELTING_FUEL);
        registration.addRecipeCatalyst(new ItemStack(TinkerSmeltery.searedMelter), MELTING_FUEL);
        registration.addRecipeCatalyst(new ItemStack(TinkerSmeltery.foundryController), MELTING_FUEL);
        registration.addRecipeCatalyst(new ItemStack(etshtinkerItems.constrained_plasma_saber.get()), MELTING_FUEL);
        registration.addRecipeCatalyst(new ItemStack(CtiItem.meteorium_plane.get()), PANEL_RECIPE);
        registration.addRecipeCatalyst(new ItemStack(AEParts.ANNIHILATION_PLANE.asItem()), PANEL_RECIPE);
        Item cursedRing = CommonUtil.itemFromId("enigmaticlegacy:cursed_ring");
        if (cursedRing != null) {
            registration.addRecipeCatalyst(new ItemStack(cursedRing), CURSED_DROPS);
        }
        registration.addRecipeCatalyst(new ItemStack(CtiItem.REFINER_CONTROLLER.get()),MELTING_FUEL);
        registration.addRecipeCatalyst(new ItemStack(CtiItem.REFINER_CONTROLLER.get()), TConstructJEIConstants.FOUNDRY);
        registration.addRecipeCatalyst(IModifiableDisplay.getDisplayStack(TinkerTools.sledgeHammer.asItem()),PLATE_SMASH);
        registration.addRecipeCatalyst(TConstructJEIConstants.MODIFIER_TYPE,new ModifierEntry(CtiModifiers.PLATE_SMASHING,1),PLATE_SMASH);
        registration.addRecipeCatalyst(IModifiableDisplay.getDisplayStack(etshtinkerItems.constrained_plasma_saber.get()),CIRCUIT_CUTTING);
        registration.addRecipeCatalyst(TConstructJEIConstants.MODIFIER_TYPE,new ModifierEntry(CtiModifiers.CIRCUIT_CUTTING,1),CIRCUIT_CUTTING);

        registration.addRecipeCatalyst(new ItemStack(TinkerTables.tinkerStation.asItem()), new RecipeType[]{CURIO_STATS,ETST_STATS,ST_STATS,LASER_GUN_STATS});
        registration.addRecipeCatalyst(new ItemStack(TinkerTables.tinkersAnvil.asItem()), new RecipeType[]{CURIO_STATS,ETST_STATS,ST_STATS,LASER_GUN_STATS});
        registration.addRecipeCatalyst(new ItemStack(TinkerTables.scorchedAnvil.asItem()), new RecipeType[]{CURIO_STATS,ETST_STATS,ST_STATS,LASER_GUN_STATS});
        // 电解炉配方催化剂
        registration.addRecipeCatalyst(new ItemStack(CtiItem.ELECTROLYSER_CATHODE_CONTROLLER.get()), new RecipeType[]{ELECTROLYSER_CATHODE, ELECTRODE_WEAR, ELECTROPLATING});
        registration.addRecipeCatalyst(new ItemStack(CtiItem.ELECTROLYSER_ANODE_CONTROLLER.get()), new RecipeType[]{ELECTROLYSER_ANODE, ELECTRODE_WEAR, ELECTROPLATING});
        registration.addRecipeCatalyst(new ItemStack(CtiItem.SILICATED_ELECTRON_PORT.get()), new RecipeType[]{ELECTROLYSER_CATHODE, ELECTROLYSER_ANODE});
        registration.addRecipeCatalyst(new ItemStack(CtiItem.SILICATED_ENERGY_STORAGE.get()), new RecipeType[]{ELECTROLYSER_CATHODE, ELECTROLYSER_ANODE});
        registration.addRecipeCatalyst(new ItemStack(CtiItem.REINFORCED_SILICATED_ENERGY_STORAGE.get()), new RecipeType[]{ELECTROLYSER_CATHODE, ELECTROLYSER_ANODE});
        registration.addRecipeCatalyst(new ItemStack(CtiItem.ELECTRON_P2P_TUNNEL.get()), new RecipeType[]{ELECTROLYSER_CATHODE, ELECTROLYSER_ANODE});
        // 铸造炉:冷却剂与匠魂浇筑配方
        registration.addRecipeCatalyst(new ItemStack(CtiItem.BATCHED_CASTER_CONTROLLER.get()), new RecipeType[]{CASTER_COOLANT, TConstructJEIConstants.CASTING_TABLE, TConstructJEIConstants.CASTING_BASIN});
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGenericGuiContainerHandler(ElectrolyserScreen.class, new slimeknights.tconstruct.plugin.jei.JEIPlugin.GuiContainerTankHandler<>());
    }
}

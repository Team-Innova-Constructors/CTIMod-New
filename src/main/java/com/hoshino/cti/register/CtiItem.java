package com.hoshino.cti.register;

import appeng.api.parts.PartModels;
import appeng.items.parts.PartItem;
import appeng.items.parts.PartModelsHelper;
import cofh.core.util.helpers.AugmentDataHelper;
import cofh.thermal.lib.common.ThermalAugmentRules;
import cofh.thermal.lib.common.ThermalFlags;
import cofh.thermal.lib.item.AugmentItem;
import com.c2h6s.etshtinker.Items.StoriedMaterial;
import com.hollingsworth.arsnouveau.common.items.RitualTablet;
import com.hoshino.cti.Blocks.AEParts.ElectronP2PTunnelPart;
import com.hoshino.cti.Blocks.AEParts.MeteoriumAnnihilationPlanePart;
import com.hoshino.cti.Blocks.AEParts.QuantumizePlanePart;
import com.hoshino.cti.Entity.vehicles.rocketTier5;
import com.hoshino.cti.Items.*;
import com.hoshino.cti.Items.MekUpgrades.AdvancedUpgrade;
import com.hoshino.cti.Items.Vehicle.RocketItemTier5;
import com.hoshino.cti.Items.ingots.uriel_ingot;
import com.hoshino.cti.Items.pncMinigunAmmo.ElectroniumAmmo;
import com.hoshino.cti.Items.pncMinigunAmmo.ProtoniumAmmo;
import com.hoshino.cti.Items.pncMinigunAmmo.UltraDenseAmmo;
import com.hoshino.cti.integration.ArsNouveau.ElementalSummonRitual;
import com.hoshino.cti.integration.ArsNouveau.MeteorShowerRitual;
import com.hoshino.cti.integration.botania.tool.DummyToolManaLens;
import com.marth7th.solidarytinker.Util.Compound.DynamicComponentUtil;
import com.teamresourceful.resourcefullib.common.registry.RegistryEntry;
import com.teamresourceful.resourcefullib.common.registry.ResourcefulRegistries;
import com.teamresourceful.resourcefullib.common.registry.ResourcefulRegistry;
import mekanism.api.Upgrade;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static cofh.core.init.CoreFlags.getFlag;
import static cofh.lib.util.constants.NBTTags.*;
import static cofh.thermal.lib.common.ThermalFlags.FLAG_UPGRADE_AUGMENTS;
import static com.hoshino.cti.util.CommonUtil.TAG_MACHINE_PARALLEL;
import static earth.terrarium.ad_astra.common.registry.ModItems.ITEM_GROUP;

public class CtiItem {
    public static String FLAG_MACHINE_AUGMENTS = "machine_augments";
    public static String FLAG_DYNAMO_AUGMENTS = "dynamo_augments";
    public static String FLAG_AREA_AUGMENTS = "area_augments";

    public static RegistryObject<BlockItem> registerBlockItem(RegistryObject<? extends Block> block) {
        RegistryObject<BlockItem> object = ITEMS.register(block.getId().getPath(), () -> new BlockItem(block.get(), new Item.Properties().tab(CtiTab.MACHINE)));
        return object;
    }

    public CtiItem() {
    }

    public static void registerPartModels() {
        PartModels.registerModels(PartModelsHelper.createModels(MeteoriumAnnihilationPlanePart.class));
        PartModels.registerModels(PartModelsHelper.createModels(QuantumizePlanePart.class));
        PartModels.registerModels(PartModelsHelper.createModels(ElectronP2PTunnelPart.class));
    }
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, "cti");
    public static final ResourcefulRegistry<Item> ASTRAITEM = ResourcefulRegistries.create(Registry.ITEM, "cti");
    public static final ResourcefulRegistry<Item> VEHICLES = ResourcefulRegistries.create(ASTRAITEM);
    public static final RegistryObject<Item> test = ITEMS.register("test", () -> new Item(new Item.Properties().tab(CtiTab.MATERIALS)));
    public static final RegistryObject<Item> ultradense_ammo = ITEMS.register("ultradense_ammo", UltraDenseAmmo::new);
    public static final RegistryObject<Item> protonium_ammo = ITEMS.register("protonium_ammo", ProtoniumAmmo::new);
    public static final RegistryObject<Item> star_dragon_ammo = ITEMS.register("star_dragon_ammo",() -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> magic_crystal = ITEMS.register("magic_crystal", () -> new Item(new Item.Properties().tab(CtiTab.MATERIALS)));
    public static final RegistryObject<Item> enriched_mana = ITEMS.register("enriched_mana", () -> new Item(new Item.Properties().tab(CtiTab.MATERIALS)));
    public static final RegistryObject<Item> fox_ingot = ITEMS.register("fox_ingot", () -> new Item(new Item.Properties().tab(CtiTab.MATERIALS)));
    public static final RegistryObject<Item> uriel_ingot = ITEMS.register("uriel_ingot", () -> new uriel_ingot(new Item.Properties().tab(CtiTab.MATERIALS)));
    public static final RegistryObject<Item> feima_ingot = ITEMS.register("feima_ingot", () -> new Item(new Item.Properties().tab(CtiTab.MATERIALS)));
    public static final RegistryObject<Item> quantum_scrap = ITEMS.register("quantum_scrap", () -> new Item(new Item.Properties().tab(CtiTab.MIXC)));
    public static final RegistryObject<DummyToolManaLens> DUMMY_TOOL_MANA_LENS = ITEMS.register("dummy_tool_mana_lens", DummyToolManaLens::new);


    public static final RegistryObject<Item> stellar_manyullyn = ITEMS.register("stellar_manyullyn", () -> new TooltipedItem(new Item.Properties().tab(CtiTab.MATERIALS), List.of(Component.translatable("cti.tooltip.item.etsh").withStyle(ChatFormatting.LIGHT_PURPLE))));
    public static final RegistryObject<Item> invert_hoshino = ITEMS.register("invert_hoshino", () -> new TooltipedItem(new Item.Properties().tab(CtiTab.MATERIALS), List.of(Component.translatable("cti.tooltip.item.invert_hoshino").withStyle(ChatFormatting.DARK_PURPLE))));
    public static final RegistryObject<Item> roxy_ingot = ITEMS.register("roxy_ingot", () -> new TooltipedItem(new Item.Properties().tab(CtiTab.MATERIALS), List.of(Component.translatable("cti.tooltip.item.roxy_ingot").withStyle(ChatFormatting.BLUE))));

    public static final RegistryObject<Item> electronium_ammo = ITEMS.register("electronium_ammo", ElectroniumAmmo::new);
    public static final RegistryEntry<RocketItemTier5<rocketTier5>> TIER_5_ROCKET = VEHICLES.register("tier_5_rocket", () -> new RocketItemTier5<>(CtiEntity.TIER_5_ROCKET.get(), 5, new Item.Properties().tab(ITEM_GROUP).stacksTo(1).fireResistant().tab(CtiTab.MIXC)));
    public static final RegistryObject<Item> astra_tablet_5 = ITEMS.register("astra_tablet_5", () -> new PlanetGuiItem(new Item.Properties().tab(ITEM_GROUP).stacksTo(1).fireResistant().tab(CtiTab.MIXC), 5));
    public static final RegistryObject<Item> compressed_singularity = ITEMS.register("compressed_singularity", () -> new compressedSingularityItem(new Item.Properties().tab(ITEM_GROUP).stacksTo(64).fireResistant().tab(CtiTab.MIXC)));
    public static final RegistryObject<Item> recipe_test_item = ITEMS.register("recipe_test_item", RecipeTestItem::new);
    public static final RegistryObject<Item> flat_tablet = ITEMS.register("flat_tablet", FlatWorldTabletItem::new);
    public static final RegistryObject<Item> flat_tablet_day = ITEMS.register("flat_tablet_day", FlatWorldDayTabletItem::new);
    public static final RegistryObject<Item> STRANGE_ICE_CRYSTAL = ITEMS.register("strange_ice_crystal", StrangeIceCrystalItem::new);
    public static final RegistryObject<FieryJavelinItem> FIERY_JAVELIN = ITEMS.register("fiery_javelin", FieryJavelinItem::new);
    public static final RegistryObject<Item> ORB_OF_CURSE = ITEMS.register("orb_of_curse", OrbOfCurse::new);

    public static final RegistryObject<BlockItem> unipolar_magnet = ITEMS.register("unipolar_magnet", () -> new BlockItem(CtiBlock.unipolar_magnet.get(), new Item.Properties().tab(CtiTab.MIXC)));
    public static final RegistryObject<BlockItem> unipolar_magnet_budding = ITEMS.register("unipolar_magnet_budding", () -> new BlockItem(CtiBlock.unipolar_magnet_budding.get(), new Item.Properties().tab(CtiTab.MIXC)));
    public static final RegistryObject<BlockItem> overdense_glacio_stone = ITEMS.register("overdense_glacio_stone", () -> new BlockItem(CtiBlock.overdense_glacio_stone.get(), new Item.Properties().tab(CtiTab.MIXC)));
    public static final RegistryObject<BlockItem> ultra_dense_hydride_ore = ITEMS.register("ultra_dense_hydride_ore", () -> new BlockItem(CtiBlock.ultra_dense_hydride_ore.get(), new Item.Properties().tab(CtiTab.MIXC)));
    public static final RegistryObject<BlockItem> fracture_silicon = ITEMS.register("fracture_silicon", () -> new BlockItem(CtiBlock.fracture_silicon.get(), new Item.Properties().tab(CtiTab.MIXC)));
    public static final RegistryObject<BlockItem> fracture_silicon_budding = ITEMS.register("fracture_silicon_budding", () -> new BlockItem(CtiBlock.fracture_silicon_budding.get(), new Item.Properties().tab(CtiTab.MIXC)));
    public static final RegistryObject<BlockItem> rasterite = ITEMS.register("rasterite", () -> new BlockItem(CtiBlock.rasterite.get(), new Item.Properties().tab(CtiTab.MIXC)));
    public static final RegistryObject<BlockItem> rasterite_budding = ITEMS.register("rasterite_budding", () -> new BlockItem(CtiBlock.rasterite_budding.get(), new Item.Properties().tab(CtiTab.MIXC)));
    public static final RegistryObject<BlockItem> meteorite_ore = ITEMS.register("meteorite_ore", () -> new BlockItem(CtiBlock.meteorite_ore.get(), new Item.Properties().tab(CtiTab.MIXC)));
    public static final RegistryObject<BlockItem> quantum_meteorite_ore = ITEMS.register("quantum_meteorite_ore", () -> new BlockItem(CtiBlock.quantum_meteorite_ore.get(), new Item.Properties().tab(CtiTab.MIXC)));
    public static final RegistryObject<StoriedMaterial> xenoglarium_ingot = ITEMS.register("xenoglarium_ingot", () -> new StoriedMaterial(new Item.Properties().tab(CtiTab.MATERIALS), List.of(
            Component.translatable("cti.tooltip.item.xenoglarium_ingot").withStyle(ChatFormatting.AQUA),
            Component.translatable("cti.tooltip.item.xenoglarium_ingot2").withStyle(ChatFormatting.DARK_AQUA),
            Component.translatable("cti.tooltip.item.xenoglarium_ingot3").withStyle(ChatFormatting.AQUA),
            Component.translatable("etshtinker.item.tooltip.special").withStyle(ChatFormatting.LIGHT_PURPLE),
            Component.translatable("etshtinker.item.tooltip.special2").withStyle(ChatFormatting.YELLOW),
            Component.translatable("etshtinker.item.tooltip.special3").withStyle(ChatFormatting.GOLD)
    )));
    public static final RegistryObject<BlockItem> qi_yao_matrix = ITEMS.register("qi_yao_matrix", () -> new BlockItem(CtiBlock.qi_yao_matrix.get(), new Item.Properties().tab(CtiTab.MIXC)){
        @Override
        public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
            pTooltip.add(Component.literal("这块名为七曜矩阵其中蕴含着神秘的力量,据说可以用对应的七种溯时之匙来破开他---来自前人的刻痕").withStyle(style -> style.withColor(0xffaaff)));
            pTooltip.add(Component.literal("如果破不开不必担心,你可以把他带回去慢慢研究,将来有一天你会破解开的...").withStyle(style -> style.withColor(0xffaaff)));
            pTooltip.add(Component.literal("七种溯时之匙对应的奖励各不相同").withStyle(style -> style.withColor(0xff557f)));
        }
    });
    public static final RegistryObject<Item> red_soyokey = ITEMS.register("red_soyokey",()->new SoyoKey(
            SoyoKeyCategory.red,
            List.of(Component.literal("一把红色的溯时之匙,可能开出来离心相关原件"))
    ));

    public static final RegistryObject<PartItem<MeteoriumAnnihilationPlanePart>> meteorium_plane = ITEMS.register("meteorium_plane", () -> new PartItem<>(new Item.Properties().tab(CtiTab.MIXC), MeteoriumAnnihilationPlanePart.class, MeteoriumAnnihilationPlanePart::new));
    public static final RegistryObject<PartItem<QuantumizePlanePart>> QUANTUMIZE_PLANE = ITEMS.register("quantumize_plane", () -> new PartItem<>(new Item.Properties().tab(CtiTab.MIXC), QuantumizePlanePart.class, QuantumizePlanePart::new));
    public static final RegistryObject<PartItem<ElectronP2PTunnelPart>> ELECTRON_P2P_TUNNEL = ITEMS.register("electron_p2p_tunnel", () -> new PartItem<>(new Item.Properties().tab(CtiTab.MACHINE), ElectronP2PTunnelPart.class, ElectronP2PTunnelPart::new));

    public static final RegistryObject<RitualTablet> meteor_shower_tablet = ITEMS.register("meteor_shower_tablet", () -> {
        RitualTablet tablet = new RitualTablet(new Item.Properties().tab(CtiTab.MIXC));
        tablet.ritual = new MeteorShowerRitual();
        return tablet;
    });
    public static final RegistryObject<RitualTablet> ritual_elemental_summon = ITEMS.register("ritual_elemental_summon", () -> {
        RitualTablet tablet = new RitualTablet(new Item.Properties().tab(CtiTab.MIXC));
        tablet.ritual = new ElementalSummonRitual();
        return tablet;
    });

    public static final RegistryObject<Item> NANOMACHINE = ITEMS.register("nanomachine",()->new TooltipedItem(new Item.Properties().tab(CtiTab.MACHINE),List.of(
            Component.literal("纳米机器，小子！"),
            Component.literal("与反应堆纳米修复端口搭配可以自动修复损坏的裂变反应堆").withStyle(ChatFormatting.AQUA)
    )));

    public static final RegistryObject<BlockItem> alloy_centrifuge = ITEMS.register("alloy_centrifuge", () -> new TooltipedBlockItem(CtiBlock.alloy_centrifuge_block.get(), new Item.Properties().tab(CtiTab.MACHINE), List.of(
            Component.translatable("cti.tooltip.item.alloy_centrifuge").withStyle(ChatFormatting.AQUA),
            Component.translatable("cti.tooltip.item.alloy_centrifuge2").withStyle(ChatFormatting.GOLD),
            Component.translatable("cti.tooltip.item.alloy_centrifuge3").withStyle(ChatFormatting.RED)
    )));
    public static final RegistryObject<BlockItem> atmosphere_extractor = ITEMS.register("atmosphere_extractor", () -> new TooltipedBlockItem(CtiBlock.atmosphere_extractor.get(), new Item.Properties().tab(CtiTab.MACHINE), List.of(
            Component.translatable("cti.tooltip.item.atmosphere_extractor").withStyle(ChatFormatting.AQUA),
            Component.translatable("cti.tooltip.item.fe_max").append(": 75 MFE").withStyle(ChatFormatting.RED),
            Component.translatable("cti.tooltip.item.fe_consumption").append(": 750 kFE/t").withStyle(ChatFormatting.RED)
    )));
    public static final RegistryObject<BlockItem> atmosphere_condensator = ITEMS.register("atmosphere_condensator", () -> new TooltipedBlockItem(CtiBlock.atmosphere_condensator.get(), new Item.Properties().tab(CtiTab.MACHINE), List.of(
            Component.translatable("cti.tooltip.item.atmosphere_condensator").withStyle(ChatFormatting.AQUA),
            Component.translatable("cti.tooltip.item.fe_max").append(": 75 MFE").withStyle(ChatFormatting.RED),
            Component.translatable("cti.tooltip.item.fe_consumption").append(": 750 kFE/t").withStyle(ChatFormatting.RED)
    )));
    public static final RegistryObject<BlockItem> quantum_miner = ITEMS.register("quantum_miner", () -> new TooltipedBlockItem(CtiBlock.quantum_miner.get(), new Item.Properties().tab(CtiTab.MACHINE), List.of(
            Component.translatable("cti.tooltip.item.quantum_miner").withStyle(ChatFormatting.AQUA),
            Component.translatable("cti.tooltip.item.fe_max").append(": 2.14 GFE").withStyle(ChatFormatting.RED),
            Component.translatable("cti.tooltip.item.fe_consumption").append(": 134 MFE/t").withStyle(ChatFormatting.RED)
    )));
    public static final RegistryObject<BlockItem> quantum_miner_advanced = ITEMS.register("quantum_miner_advanced", () -> new TooltipedBlockItem(CtiBlock.quantum_miner_advanced.get(), new Item.Properties().tab(CtiTab.MACHINE), List.of(
            Component.translatable("cti.tooltip.item.quantum_miner").withStyle(ChatFormatting.AQUA),
            Component.translatable("cti.tooltip.item.quantum_miner_advanced").withStyle(ChatFormatting.LIGHT_PURPLE),
            Component.translatable("cti.tooltip.item.fe_max").append(": 2.14 GFE").withStyle(ChatFormatting.RED),
            Component.translatable("cti.tooltip.item.fe_consumption").append(": 536 MFE/t").withStyle(ChatFormatting.RED)
    )));
    public static final RegistryObject<BlockItem> reactor_neutron_collector = ITEMS.register("reactor_neutron_collector", () -> new TooltipedBlockItem(CtiBlock.reactor_neutron_collector.get(), new Item.Properties().tab(CtiTab.MACHINE), List.of(
            Component.translatable("cti.tooltip.item.reactor_neutron_collector").withStyle(ChatFormatting.AQUA),
            Component.translatable("cti.tooltip.item.reactor_neutron_collector2").withStyle(ChatFormatting.AQUA),
            Component.translatable("cti.tooltip.item.reactor_neutron_collector3").withStyle(ChatFormatting.AQUA),
            Component.translatable("cti.tooltip.item.reactor_neutron_collector4").withStyle(ChatFormatting.YELLOW),
            Component.translatable("cti.tooltip.item.fe_max").append(": 500 MFE").withStyle(ChatFormatting.RED),
            Component.translatable("cti.tooltip.item.fe_generate").append(": 100 kFE/t").withStyle(ChatFormatting.RED)
    )));
    public static final RegistryObject<BlockItem> sodium_cooler = ITEMS.register("sodium_cooler", () -> new TooltipedBlockItem(CtiBlock.sodium_cooler_block.get(), new Item.Properties().tab(CtiTab.MACHINE), List.of(
            Component.translatable("cti.tooltip.item.sodium_cooler").withStyle(ChatFormatting.AQUA),
            Component.translatable("cti.tooltip.item.sodium_cooler2").withStyle(ChatFormatting.AQUA),
            Component.translatable("cti.tooltip.item.sodium_cooler3").withStyle(ChatFormatting.AQUA),
            Component.translatable("cti.tooltip.item.fe_max").append(": 2 GFE").withStyle(ChatFormatting.RED),
            Component.translatable("cti.tooltip.item.fe_generate").append(": 50 MFE/t").withStyle(ChatFormatting.RED)
    )));
    public static final RegistryObject<BlockItem> MANA_INTERFACE = ITEMS.register("mana_interface", () -> new BlockItem(CtiBlock.MANA_INTERFACE.get(), new Item.Properties().tab(CtiTab.MACHINE)));
    public static final RegistryObject<BlockItem> REACTIVE_FLOWER = ITEMS.register("reactive_flower", () -> new BlockItem(CtiBlock.REACTIVE_FLOWER.get(), new Item.Properties().tab(CtiTab.MACHINE)));
    public static final RegistryObject<BlockItem> FLOATING_REACTIVE_FLOWER = ITEMS.register("floating_reactive_flower", () -> new BlockItem(CtiBlock.FLOATING_REACTIVE_FLOWER.get(), new Item.Properties().tab(CtiTab.MACHINE)));
    public static final RegistryObject<BlockItem> CREATIVE_ENERGY_CELL_16K = ITEMS.register("creative_energy_cell_16k", () -> new BlockItem(CtiBlock.CREATIVE_ENERGY_CELL_16K.get(), new Item.Properties().tab(CtiTab.MACHINE)){
        @Override
        public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
            pTooltip.add(
                    Component.translatable("info.cti.creative_energy_cell_16k")
            );
        }
    });
    public static final RegistryObject<BlockItem> li_co_battery = ITEMS.register("li_co_battery", () -> new BlockItem(CtiBlock.LI_CO_BATTERY.get(), new Item.Properties().tab(CtiTab.MACHINE)));
    public static final RegistryObject<BlockItem> li_co_battery_used = ITEMS.register("li_co_battery_used", () -> new BlockItem(CtiBlock.LI_CO_BATTERY_USED.get(), new Item.Properties().tab(CtiTab.MACHINE)));



    public static final RegistryObject<Item> advanced_speed_augment = ITEMS.register("advanced_speed_augment", () -> new ThermalAugment(new Item.Properties().tab(CtiTab.MIXC), AugmentDataHelper.builder()
            .type(TAG_AUGMENT_TYPE_MACHINE)
            .mod(TAG_AUGMENT_MACHINE_POWER, 15F)
            .mod(TAG_AUGMENT_MACHINE_ENERGY, 1.3F)
            .mod(TAG_AUGMENT_RF_STORAGE, 2.5F)
            .mod(TAG_AUGMENT_RF_XFER, 12.5F)
            .mod(TAG_MACHINE_PARALLEL,1)
            .build()).setShowInGroups(getFlag(FLAG_MACHINE_AUGMENTS)));
    public static final RegistryObject<Item> advanced_catalyst_augment = ITEMS.register("advanced_catalyst_augment", () -> new ThermalAugment(new Item.Properties().tab(CtiTab.MIXC), AugmentDataHelper.builder()
            .type(TAG_AUGMENT_TYPE_MACHINE)
            .mod(TAG_AUGMENT_MACHINE_CATALYST, 0.18F)
            .mod(TAG_AUGMENT_MACHINE_ENERGY, 2F)
            .mod(TAG_MACHINE_PARALLEL,1)
            .build()).setShowInGroups(getFlag(FLAG_MACHINE_AUGMENTS)));

    public static final RegistryObject<Item> advanced_dyano_augment = ITEMS.register("advanced_dyano_augment", () -> new ThermalAugment(new Item.Properties().tab(CtiTab.MIXC), AugmentDataHelper.builder()
            .type(TAG_AUGMENT_TYPE_DYNAMO)
            .mod(TAG_AUGMENT_FLUID_STORAGE, 4)
            .mod(TAG_AUGMENT_DYNAMO_THROTTLE, 1)
            .mod(TAG_AUGMENT_DYNAMO_POWER, 25.0F)
            .mod(TAG_AUGMENT_DYNAMO_ENERGY, 1.5F)
            .build()).setShowInGroups(getFlag(FLAG_DYNAMO_AUGMENTS)));
    public static final RegistryObject<Item> Secondary_dyano_augment = ITEMS.register("secondary_dyano_augment", () -> new ThermalAugment(new Item.Properties().tab(CtiTab.MIXC), AugmentDataHelper.builder()
            .type(TAG_AUGMENT_TYPE_DYNAMO)
            .mod(TAG_AUGMENT_FLUID_STORAGE, 2)
            .mod(TAG_AUGMENT_DYNAMO_THROTTLE, 1)
            .mod(TAG_AUGMENT_DYNAMO_POWER, 10.0F)
            .mod(TAG_AUGMENT_DYNAMO_ENERGY, 1.25F)
            .build()).setShowInGroups(getFlag(FLAG_DYNAMO_AUGMENTS)));

    public static final RegistryObject<Item> advanced_range_augment = ITEMS.register("advanced_range_augment", () -> new ThermalAugment(new Item.Properties().tab(CtiTab.MIXC), AugmentDataHelper.builder()
            .type(TAG_AUGMENT_TYPE_AREA_EFFECT)
            .mod(TAG_AUGMENT_RADIUS, 3.0F)
            .build()).setShowInGroups(getFlag(FLAG_AREA_AUGMENTS)));

    public static final RegistryObject<Item> advanced_output_augment = ITEMS.register("advanced_output_augment", () -> new ThermalAugment(new Item.Properties().tab(CtiTab.MIXC), AugmentDataHelper.builder()
            .type(TAG_AUGMENT_TYPE_MACHINE)
            .mod(TAG_AUGMENT_MACHINE_PRIMARY, 0.4F)
            .mod(TAG_AUGMENT_MACHINE_SECONDARY, 0.4F)
            .mod(TAG_AUGMENT_MACHINE_ENERGY, 1.75F)
            .mod(TAG_MACHINE_PARALLEL,1)
            .build()).setShowInGroups(getFlag(FLAG_MACHINE_AUGMENTS)));
    public static final RegistryObject<Item> advanced_fluid_tank_augment = ITEMS.register("advanced_fluid_tank_augment", () -> (new AugmentItem((new Item.Properties()).tab(CtiTab.MIXC), AugmentDataHelper.builder()
            .type(TAG_FLUID)
            .mod(TAG_AUGMENT_FLUID_STORAGE, 16.0F)
            .build())).setShowInGroups(ThermalFlags.getFlag(ThermalFlags.FLAG_STORAGE_AUGMENTS)));



    //4级-硬铅组件-6x
    //5级-彩钢组件-8x
    //6级-钛锆组件-10x
    //7级-极寒组件-13x
    //8级-活彩组件-15x
   public static void setUp() {
        ThermalAugmentRules.flagUniqueAugment(CtiItem.UPGRADE_AUGMENTS_4.get());
        ThermalAugmentRules.flagUniqueAugment(CtiItem.UPGRADE_AUGMENTS_5.get());
        ThermalAugmentRules.flagUniqueAugment(CtiItem.UPGRADE_AUGMENTS_6.get());
        ThermalAugmentRules.flagUniqueAugment(CtiItem.UPGRADE_AUGMENTS_7.get());
        ThermalAugmentRules.flagUniqueAugment(CtiItem.UPGRADE_AUGMENTS_8.get());
        ThermalAugmentRules.flagUniqueAugment(CtiItem.UPGRADE_AUGMENTS_9.get());
    }
    public static final RegistryObject<Item> UPGRADE_AUGMENTS_4 = ITEMS.register("upgrade_augment_4", () -> new AugmentItem(new Item.Properties().tab(CtiTab.MIXC), AugmentDataHelper.builder()
            .type(TAG_AUGMENT_TYPE_UPGRADE)
            .mod(TAG_AUGMENT_BASE_MOD, 5)
            .mod(TAG_MACHINE_PARALLEL,2)
            .build()).setShowInGroups(getFlag(FLAG_UPGRADE_AUGMENTS)));
    public static final RegistryObject<Item> UPGRADE_AUGMENTS_5 = ITEMS.register("upgrade_augment_5", () -> new AugmentItem(new Item.Properties().tab(CtiTab.MIXC), AugmentDataHelper.builder()
            .type(TAG_AUGMENT_TYPE_UPGRADE)
            .mod(TAG_AUGMENT_BASE_MOD, 7)
            .mod(TAG_MACHINE_PARALLEL,3)
            .build()).setShowInGroups(getFlag(FLAG_UPGRADE_AUGMENTS)));
    public static final RegistryObject<Item> UPGRADE_AUGMENTS_6 = ITEMS.register("upgrade_augment_6", () -> new AugmentItem(new Item.Properties().tab(CtiTab.MIXC), AugmentDataHelper.builder()
            .type(TAG_AUGMENT_TYPE_UPGRADE)
            .mod(TAG_AUGMENT_BASE_MOD, 9)
            .mod(TAG_MACHINE_PARALLEL,4)
            .build()).setShowInGroups(getFlag(FLAG_UPGRADE_AUGMENTS)));
    public static final RegistryObject<Item> UPGRADE_AUGMENTS_7 = ITEMS.register("upgrade_augment_7", () -> new AugmentItem(new Item.Properties().tab(CtiTab.MIXC), AugmentDataHelper.builder()
            .type(TAG_AUGMENT_TYPE_UPGRADE)
            .mod(TAG_AUGMENT_BASE_MOD, 11)
            .mod(TAG_MACHINE_PARALLEL,5)
            .build()).setShowInGroups(getFlag(FLAG_UPGRADE_AUGMENTS)));
    public static final RegistryObject<Item> UPGRADE_AUGMENTS_8 = ITEMS.register("upgrade_augment_8", () -> new AugmentItem(new Item.Properties().tab(CtiTab.MIXC), AugmentDataHelper.builder()
            .type(TAG_AUGMENT_TYPE_UPGRADE)
            .mod(TAG_AUGMENT_BASE_MOD, 13)
            .mod(TAG_MACHINE_PARALLEL,6)
            .build()).setShowInGroups(getFlag(FLAG_UPGRADE_AUGMENTS)));
    public static final RegistryObject<Item> UPGRADE_AUGMENTS_9 = ITEMS.register("upgrade_augment_9", () -> new AugmentItem(new Item.Properties().tab(CtiTab.MIXC), AugmentDataHelper.builder()
            .type(TAG_AUGMENT_TYPE_UPGRADE)
            .mod(TAG_AUGMENT_BASE_MOD, 20)
            .mod(TAG_MACHINE_PARALLEL,8)
            .build()).setShowInGroups(getFlag(FLAG_UPGRADE_AUGMENTS)));

    //黑雾级别
    //黑雾能源炉插件
    public static final RegistryObject<Item> extereme_dyano_augment = ITEMS.register("extereme_dyano_augment", () -> new ThermalAugment(new Item.Properties().tab(CtiTab.MIXC), AugmentDataHelper.builder()
            .type(TAG_AUGMENT_TYPE_DYNAMO)
            .mod(TAG_AUGMENT_FLUID_STORAGE, 8)
            .mod(TAG_AUGMENT_DYNAMO_THROTTLE, 1)
            .mod(TAG_AUGMENT_DYNAMO_POWER, 30.0F)
            .mod(TAG_AUGMENT_DYNAMO_ENERGY, 2.1F)
            .build()).setShowInGroups(getFlag(FLAG_DYNAMO_AUGMENTS)));
    //黑雾速度插件
    public static final RegistryObject<Item> extereme_speed_augment = ITEMS.register("extereme_speed_augment", () -> new ThermalAugment(new Item.Properties().tab(CtiTab.MIXC), AugmentDataHelper.builder()
            .type(TAG_AUGMENT_TYPE_MACHINE)
            .mod(TAG_AUGMENT_MACHINE_POWER, 40F)
            .mod(TAG_AUGMENT_MACHINE_ENERGY, 1.1F)
            .mod(TAG_AUGMENT_RF_STORAGE, 10F)
            .mod(TAG_AUGMENT_RF_XFER, 40.0F)
            .mod(TAG_MACHINE_PARALLEL,2)
            .build()).setShowInGroups(getFlag(FLAG_MACHINE_AUGMENTS)));
    //黑雾深度催化
    public static final RegistryObject<Item> extereme_output_augment = ITEMS.register("extereme_output_augment", () -> new ThermalAugment(new Item.Properties().tab(CtiTab.MIXC), AugmentDataHelper.builder()
            .type(TAG_AUGMENT_TYPE_MACHINE)
            .mod(TAG_AUGMENT_MACHINE_PRIMARY, 1F)
            .mod(TAG_AUGMENT_MACHINE_SECONDARY, 1F)
            .mod(TAG_AUGMENT_MACHINE_ENERGY, 1.25F)
            .mod(TAG_MACHINE_PARALLEL,2)
            .build()).setShowInGroups(getFlag(FLAG_MACHINE_AUGMENTS)));


    public static final RegistryObject<Item> upgrade_electronium = ITEMS.register("upgrade_electronium", () -> new AtmosphereUpgradeItem(3f, 1.75f));
    public static final RegistryObject<Item> upgrade_violium = ITEMS.register("upgrade_violium", () -> new AtmosphereUpgradeItem(4.5f, 0.5f));
    public static final RegistryObject<Item> upgrade_aetherium = ITEMS.register("upgrade_aetherium", () -> new AtmosphereUpgradeItem(10.5f, 2f));
    public static final RegistryObject<Item> test_tool = ITEMS.register("test_tool", () -> new TestTool(new Item.Properties().tab(CtiTab.MIXC)));

    public static final RegistryObject<Item> IE_Vein_Remove_Tool = ITEMS.register("ie_vein_remove_tool", IEVeinRemoveTool::new);
    public static final RegistryObject<Item> IE_Vein_Completely_Remove_Tool = ITEMS.register("ie_vein_completely_remove_tool", IEVeinCompletelyRemoveTool::new);
    public static final RegistryObject<Item> COE_Vein_Remove_Tool = ITEMS.register("coe_vein_remove_tool", COEVeinRemoveTool::new);
    //收藏品
    public static final RegistryObject<Item> heart_of_africa = ITEMS.register("heart_of_africa", () -> new CollectionItem(new Item.Properties().tab(CtiTab.MIXC).stacksTo(1),List.of(
            Component.literal("世界上最大的钻石,象征着永恒的爱").withStyle(style -> style.withColor(0xe0f6ff)),
            Component.literal("在真玩家在主世界挖掘钻石矿时候概率产出,也可能在某些高级战利品箱子中").withStyle(style -> style.withColor(0x11ff00)),
            Component.literal("隐藏收集品").withStyle(style -> style.withColor(0xff0000))
    ),Component.literal("非洲之心").withStyle(style -> style.withColor(0xca3c37))));
    public static final RegistryObject<Item> tear_of_sea = ITEMS.register("tear_of_sea", () -> new CollectionItem(new Item.Properties().tab(CtiTab.MIXC).stacksTo(1),List.of(
            Component.literal("混元天成,珠圆玉润的巨大天然珍珠,其通体散发镭射光泽,令人目眩神迷").withStyle(style -> style.withColor(0x4d828a)),
            Component.literal("在海洋中击杀鲑鱼大帝获得,冰雪迷阵的宝箱中也可能开到").withStyle(style -> style.withColor(0x11ff00)),
            Component.literal("隐藏收集品").withStyle(style -> style.withColor(0xff0000))
    ),Component.literal("海洋之泪").withStyle(style -> style.withColor(0x5161ca))));

    //饰品
    public static final RegistryObject<Item> gossip_of_ratatoskr = ITEMS.register("gossip_of_ratatoskr", () -> new GossipOfRatatoskr(new Item.Properties().tab(CtiTab.MIXC)));
    public static final RegistryObject<Item> ring_of_nibelungen = ITEMS.register("ring_of_nibelungen", () -> new RingOfNibelungen(new Item.Properties().tab(CtiTab.MIXC)));

    //材料
    public static final RegistryObject<Item> nitro_supersteel = ITEMS.register("nitro_supersteel", () -> new Item(new Item.Properties().tab(CtiTab.MATERIALS)));
    public static final RegistryObject<Item> hot_supersteel = ITEMS.register("hot_supersteel", () -> new Item(new Item.Properties().tab(CtiTab.MIXC)));
    public static final RegistryObject<Item> awakesaintchef_ingot = ITEMS.register("awakesaintchef_ingot", () -> new TooltipedItem(new Item.Properties().tab(CtiTab.MATERIALS), List.of(Component.translatable("cti.tooltip.item.awakesaintchef_ingot.desc1").withStyle(ChatFormatting.DARK_PURPLE), Component.translatable("cti.tooltip.item.awakesaintchef_ingot.desc2").withStyle(ChatFormatting.DARK_PURPLE))));
    public static final RegistryObject<Item> omniscient_gold_ingot = ITEMS.register("omniscient_gold_ingot", () -> new TooltipedItem(new Item.Properties().tab(CtiTab.MATERIALS), List.of(Component.translatable("cti.tooltip.item.omniscient_gold_ingot.desc1").withStyle(ChatFormatting.DARK_PURPLE), Component.translatable("cti.tooltip.item.omniscient_gold_ingot.desc2").withStyle(ChatFormatting.DARK_PURPLE))));
    public static final RegistryObject<Item> xinian_ingot = ITEMS.register("xinian_ingot", () -> new TooltipedItem(new Item.Properties().tab(CtiTab.MATERIALS), List.of(Component.translatable("cti.tooltip.item.xinian_ingot.desc1").withStyle(ChatFormatting.DARK_PURPLE), Component.translatable("cti.tooltip.item.xinian_ingot.desc2").withStyle(ChatFormatting.DARK_PURPLE))));
    public static final RegistryObject<Item> lsmz_ingot = ITEMS.register("lsmz_ingot", () -> new TooltipedItem(new Item.Properties().tab(CtiTab.MATERIALS), List.of(Component.translatable("cti.tooltip.item.lsmz_ingot.desc1").withStyle(ChatFormatting.DARK_PURPLE), Component.translatable("cti.tooltip.item.lsmz_ingot.desc2").withStyle(ChatFormatting.DARK_PURPLE))));
    public static final RegistryObject<Item> bloodgod_ingot = ITEMS.register("bloodgod_ingot", () -> new TooltipedItem(new Item.Properties().tab(CtiTab.MATERIALS), List.of(Component.translatable("cti.tooltip.item.bloodgod_ingot.desc1").withStyle(ChatFormatting.DARK_PURPLE), Component.translatable("cti.tooltip.item.bloodgod_ingot.desc2").withStyle(ChatFormatting.DARK_PURPLE))));
    public static final RegistryObject<Item> holographic_zero_ingot = ITEMS.register("holographic_zero_ingot", () -> new TooltipedItem(new Item.Properties().tab(CtiTab.MATERIALS), List.of(Component.translatable("cti.tooltip.item.holographic_zero_ingot.desc1").withStyle(ChatFormatting.DARK_PURPLE), Component.translatable("cti.tooltip.item.holographic_zero_ingot.desc2").withStyle(ChatFormatting.DARK_PURPLE))));
    public static final RegistryObject<Item> heart_of_steel_ingot = ITEMS.register("heart_of_steel_ingot", () -> new TooltipedItem(new Item.Properties().tab(CtiTab.MATERIALS), List.of(Component.translatable("cti.tooltip.item.heart_of_steel_ingot.desc1").withStyle(ChatFormatting.DARK_PURPLE), Component.translatable("cti.tooltip.item.heart_of_steel_ingot.desc2").withStyle(ChatFormatting.DARK_PURPLE))));
    //弹射物物品
    public static final RegistryObject<Item> star_blaze = ITEMS.register("star_blaze", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> star_frozen = ITEMS.register("star_frozen", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> star_ionize = ITEMS.register("star_ionize", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> star_pressure = ITEMS.register("star_pressure", () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> refined_stone = ITEMS.register("refined_stone", () -> new TooltipedItem(new Item.Properties().tab(CtiTab.MIXC),List.of(Component.literal("更高能量的精炼红石,可在powah反应堆提供120点红石能量").withStyle(style -> style.withColor(0xffaaff)))));

    //佛糖
    public static final RegistryObject<Item> heng_sugar = ITEMS.register("heng_sugar", () -> new FoSugar(new Item.Properties().tab(CtiTab.MIXC),CtiEffects.heng.get()));
    public static final RegistryObject<Item> ha_sugar = ITEMS.register("ha_sugar", () -> new FoSugar(new Item.Properties().tab(CtiTab.MIXC),CtiEffects.ha.get()));
    public static final RegistryObject<Item> strong_sugar = ITEMS.register("strong_sugar", () -> new FoSugar(new Item.Properties().tab(CtiTab.MIXC),CtiEffects.strong.get()));
    public static final RegistryObject<Item> covert_sugar = ITEMS.register("covert_sugar", () -> new FoSugar(new Item.Properties().tab(CtiTab.MIXC),CtiEffects.covert.get()));
    public static final RegistryObject<Item> nakshatra_sugar = ITEMS.register("nakshatra_sugar", () -> new FoSugar(new Item.Properties().tab(CtiTab.MIXC),CtiEffects.nakshatra.get()));
    public static final RegistryObject<Item> soul_spell = ITEMS.register("soul_spell", () -> new SoulSpell(new Item.Properties().tab(CtiTab.MIXC).stacksTo(1)));

    public static final RegistryObject<Item> mixer_generator = ITEMS.register("refinery_generator", () -> new IEMultiblockGenerator("immersiveengineering:multiblocks/refinery"));
    public static final RegistryObject<Item> arcfurnace_generator = ITEMS.register("arcfurnace_generator", () -> new IEMultiblockGenerator("immersiveengineering:multiblocks/arcfurnace"));
    public static final RegistryObject<Item> cokerunit_generator = ITEMS.register("cokerunit_generator", () -> new IEMultiblockGenerator("immersivepetroleum:multiblocks/cokerunit"));
    public static final RegistryObject<Item> distillationtower_generator = ITEMS.register("distillationtower_generator", () -> new IEMultiblockGenerator("immersivepetroleum:multiblocks/distillationtower"));
    public static final RegistryObject<Item> hydrotreater_generator = ITEMS.register("hydrotreater_generator", () -> new IEMultiblockGenerator("immersivepetroleum:multiblocks/hydrotreater"));

    //自动化工程师装配台专用蓝图
    public static final RegistryObject<AutoBlueprintItem> auto_blueprint = ITEMS.register("auto_blueprint", AutoBlueprintItem::new);

    //矿脉生成
    public static final RegistryObject<Item> IE_VEIN_SEED = ITEMS.register("ie_vein_seed", IEVeinGeneratorItem::new);

    public static final RegistryObject<Item> COE_VEIN_SEED = ITEMS.register("coe_vein_seed", COEVeinGeneratorItem::new);


    //mek高级升级
    public static final RegistryObject<Item> chroma_upgrade_speed_kit = ITEMS.register("chroma_upgrade_speed_kit", () -> new AdvancedUpgrade(10, true, List.of(Upgrade.SPEED)));
    public static final RegistryObject<Item> aetherium_upgrade_speed_kit = ITEMS.register("aetherium_upgrade_speed_kit", () -> new AdvancedUpgrade(14, true, List.of(Upgrade.SPEED)));
    //public static final RegistryObject<Item> anti_upgrade_speed_kit = ITEMS.register("anti_upgrade_speed_kit", () -> new AdvancedUpgrade(20,true,List.of(Upgrade.SPEED)));
    public static final RegistryObject<Item> upgrade_double_kit = ITEMS.register("upgrade_double_kit", () -> new AdvancedUpgrade(8, false, List.of(Upgrade.SPEED, Upgrade.ENERGY)));
    public static final RegistryObject<Item> upgrade_energy_kit = ITEMS.register("upgrade_energy_kit", () -> new AdvancedUpgrade(8, false, List.of(Upgrade.ENERGY)));
    public static final RegistryObject<Item> upgrade_gas_kit = ITEMS.register("upgrade_gas_kit", () -> new AdvancedUpgrade(8, false, List.of(Upgrade.GAS)));
    public static final RegistryObject<Item> upgrade_speed_kit = ITEMS.register("upgrade_speed_kit", () -> new AdvancedUpgrade(8, false, List.of(Upgrade.SPEED)));
    public static final RegistryObject<Item> upgrade_energy_kit_2 = ITEMS.register("upgrade_energy_kit_2", () -> new AdvancedUpgrade(16, false, List.of(Upgrade.ENERGY)));
    public static final RegistryObject<Item> upgrade_energy_kit_3 = ITEMS.register("upgrade_energy_kit_3", () -> new AdvancedUpgrade(32, false, List.of(Upgrade.ENERGY)));
    public static final RegistryObject<Item> upgrade_speed_kit_1 = ITEMS.register("upgrade_speed_kit_1", () -> new AdvancedUpgrade(12, false, List.of(Upgrade.SPEED)));
    public static final RegistryObject<Item> upgrade_speed_kit_2 = ITEMS.register("upgrade_speed_kit_2", () -> new AdvancedUpgrade(16, false, List.of(Upgrade.SPEED)));

    public static final RegistryObject<BlockItem> aluminium_glass = ITEMS.register("aluminium_glass", () -> new BlockItem(CtiBlock.aluminium_glass.get(), new Item.Properties().tab(CtiTab.MIXC)){
        @Override
        public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
            pTooltip.add(Component.literal("高强度的铝玻璃,他会弱化周围生物的攻击,半径4格内每多一块就会降低1%伤害,至多降低40%").withStyle(style -> style.withColor(0xffaaff)));
            pTooltip.add(Component.literal("同时会压制半径6格内生物的传送和诸神黄昏词条").withStyle(style -> style.withColor(0xff557f)));
        }
    });
    public static final RegistryObject<Item> star_dragon_ingot = ITEMS.register("star_dragon_ingot", () -> new TooltipedItem(new Item.Properties().tab(CtiTab.MATERIALS),List.of(
            Component.literal("游荡于星界之龙").withStyle(style -> style.withColor(0x5500ff))
    )));

    public static final RegistryObject<Item> BIOMES_ITEM = ITEMS.register("biomes_item",BiomeInfoItem::new);


    //匠魂物品
    public static final RegistryObject<BlockItem> HEPATIZON_FAUCET = registerBlockItem(CtiBlock.HEPATIZON_FAUCET);
    public static final RegistryObject<BlockItem> HEPATIZON_TABLE = registerBlockItem(CtiBlock.HEPATIZON_TABLE);
    public static final RegistryObject<BlockItem> HEPATIZON_BASIN = registerBlockItem(CtiBlock.HEPATIZON_BASIN);

    public static final RegistryObject<BlockItem> ZR_ALLOY_FAUCET = registerBlockItem(CtiBlock.ZR_ALLOY_FAUCET);
    public static final RegistryObject<BlockItem> ZR_ALLOY_TABLE = registerBlockItem(CtiBlock.ZR_ALLOY_TABLE);
    public static final RegistryObject<BlockItem> ZR_ALLOY_BASIN = registerBlockItem(CtiBlock.ZR_ALLOY_BASIN);

    public static final RegistryObject<BlockItem> ADVANCED_ALLOYER = registerBlockItem(CtiBlock.ADVANCED_ALLOYER);

    public static final RegistryObject<BlockItem> SILICATED_BRICKS = registerBlockItem(CtiBlock.SILICATED_BRICK);
    public static final RegistryObject<BlockItem> SILICATED_CHUTE = registerBlockItem(CtiBlock.SILICATED_CHUTE);
    public static final RegistryObject<BlockItem> SILICATED_DRAIN = registerBlockItem(CtiBlock.SILICATED_DRAIN);
    public static final RegistryObject<BlockItem> CONSTRAINED_SILICATED_DRAIN = registerBlockItem(CtiBlock.CONSTRAINED_SILICATED_DRAIN);
    public static final RegistryObject<BlockItem> SILICATED_GLASS = registerBlockItem(CtiBlock.SILICATED_GLASS);
    public static final RegistryObject<BlockItem> SILICATED_DUCT = registerBlockItem(CtiBlock.SILICATED_DUCT);
    public static final RegistryObject<BlockItem> REFINER_CONTROLLER = registerBlockItem(CtiBlock.REFINERY);
    public static final RegistryObject<BlockItem> SOUL_FORGE_CONTROLLER = registerBlockItem(CtiBlock.SOUL_FORGE);
    public static final RegistryObject<BlockItem> SILICATED_VAULT = registerBlockItem(CtiBlock.SILICATED_VALVE);
    public static final RegistryObject<BlockItem> BATCHED_CASTER_CONTROLLER = registerBlockItem(CtiBlock.BATCHED_CASTER_CONTROLLER);
    public static final RegistryObject<BlockItem> SILICATED_ITEM_OUTPUT = registerBlockItem(CtiBlock.SILICATED_ITEM_OUTPUT);
    public static final RegistryObject<BlockItem> HEPATIZON_COOLING_UNIT = registerBlockItem(CtiBlock.HEPATIZON_COOLING_UNIT);
    public static final RegistryObject<BlockItem> ZIRCONIUM_COOLING_UNIT = registerBlockItem(CtiBlock.ZIRCONIUM_COOLING_UNIT);
    public static final RegistryObject<BlockItem> ELECTROLYSER_CATHODE_CONTROLLER = registerBlockItem(CtiBlock.ELECTROLYSER_CATHODE_CONTROLLER);
    public static final RegistryObject<BlockItem> ELECTROLYSER_ANODE_CONTROLLER = registerBlockItem(CtiBlock.ELECTROLYSER_ANODE_CONTROLLER);
    public static final RegistryObject<BlockItem> SILICATED_ELECTRON_PORT = registerBlockItem(CtiBlock.SILICATED_ELECTRON_PORT);
    public static final RegistryObject<BlockItem> SILICATED_ENERGY_STORAGE = registerBlockItem(CtiBlock.SILICATED_ENERGY_STORAGE);
    public static final RegistryObject<BlockItem> REINFORCED_SILICATED_ENERGY_STORAGE = registerBlockItem(CtiBlock.REINFORCED_SILICATED_ENERGY_STORAGE);
    public static final RegistryObject<BlockItem> SOUL_BRICK_HEAT_CONDUCTOR = registerBlockItem(CtiBlock.SOUL_BRICK_HEAT_CONDUCTOR);
    public static final RegistryObject<BlockItem> SOUL_VALVE = registerBlockItem(CtiBlock.SOUL_VALVE);
    public static final RegistryObject<BlockItem> SOUL_FORGE_BRICKS = registerBlockItem(CtiBlock.SOUL_FORGE_BRICK);
    public static final RegistryObject<BlockItem> SOUL_FORGE_GLASS = registerBlockItem(CtiBlock.SOUL_FORGE_GLASS);
    public static final RegistryObject<BlockItem> SOUL_FORGE_DRAIN = registerBlockItem(CtiBlock.SOUL_FORGE_DRAIN);
    public static final RegistryObject<BlockItem> SOUL_FORGE_DUCT = registerBlockItem(CtiBlock.SOUL_FORGE_DUCT);
    public static final RegistryObject<BlockItem> SOUL_FORGE_CHUTE = registerBlockItem(CtiBlock.SOUL_FORGE_CHUTE);

    public static final RegistryObject<SlimeCanItem> SLIME_CAN = ITEMS.register("slime_can",SlimeCanItem::new);

}

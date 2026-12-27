package com.hoshino.cti.register;

import appeng.api.config.Actionable;
import com.hoshino.cti.Blocks.BlockEntity.*;
import com.hoshino.cti.Blocks.BlockEntity.ae2.CreativeEnergyCell16kBE;
import com.hoshino.cti.Blocks.BlockEntity.botania.ReactiveFLowerBE;
import com.hoshino.cti.Blocks.BlockEntity.mek.FissionNanoFixPortBlockEntity;
import com.hoshino.cti.Blocks.BlockEntity.tinker.*;
import com.hoshino.cti.Blocks.BlockEntity.tinker.caster.BatchedCasterControllerBlockEntity;
import com.hoshino.cti.Blocks.BlockEntity.tinker.caster.SilicatedItemOutputBlockEntity;
import com.hoshino.cti.Blocks.BlockEntity.tinker.electrolyser.ElectrolyserControllerBlockEntity;
import com.hoshino.cti.Blocks.BlockEntity.tinker.electrolyser.ElectronPortBlockEntity;
import com.hoshino.cti.Blocks.BlockEntity.tinker.electrolyser.ReinforcedSilicatedEnergyStorageBlockEntity;
import com.hoshino.cti.Blocks.BlockEntity.tinker.electrolyser.SilicatedEnergyStorageBlockEntity;
import com.hoshino.cti.Blocks.BlockEntity.tinker.refinery.RefineryControllerBlockEntity;
import com.hoshino.cti.recipe.ElectrodeSide;
import com.hoshino.cti.Blocks.BlockEntity.tinker.soulforge.SoulBrickHeatConductorBlockEntity;
import com.hoshino.cti.Blocks.BlockEntity.tinker.soulforge.SoulForgeControllerBlockEntity;
import com.hoshino.cti.Blocks.BlockEntity.tinker.soulforge.SoulValveBlockEntity;
import com.hoshino.cti.Cti;
import mekanism.common.block.interfaces.IHasDescription;
import mekanism.common.block.prefab.BlockBasicMultiblock;
import mekanism.common.content.blocktype.BlockTypeTile;
import mekanism.common.item.block.ItemBlockTooltip;
import mekanism.common.registration.impl.BlockDeferredRegister;
import mekanism.common.registration.impl.BlockRegistryObject;
import mekanism.common.registration.impl.TileEntityTypeDeferredRegister;
import mekanism.common.registration.impl.TileEntityTypeRegistryObject;
import mekanism.generators.common.GeneratorsLang;
import mekanism.generators.common.registries.GeneratorsContainerTypes;
import mekanism.generators.common.registries.GeneratorsSounds;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import slimeknights.tconstruct.smeltery.block.component.SearedTankBlock;

import java.util.function.Supplier;

public class CtiBlockEntityType {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Cti.MOD_ID);

    public static final RegistryObject<BlockEntityType<AtmosphereExtractorEntity>> Atmosphere_extractor = BLOCK_ENTITIES.register("atmosphere_extractor", () -> BlockEntityType.Builder.of(AtmosphereExtractorEntity::new, CtiBlock.atmosphere_extractor.get()).build(null));
    public static final RegistryObject<BlockEntityType<AtmosphereCondensatorEntity>> Atmosphere_condensator = BLOCK_ENTITIES.register("atmosphere_condensator", () -> BlockEntityType.Builder.of(AtmosphereCondensatorEntity::new, CtiBlock.atmosphere_condensator.get()).build(null));
    public static final RegistryObject<BlockEntityType<QuantumMinerEntity>> QUANTUM_MINER_ENTITY = BLOCK_ENTITIES.register("quantum_miner", () -> BlockEntityType.Builder.of(QuantumMinerEntity::new, CtiBlock.quantum_miner.get()).build(null));
    public static final RegistryObject<BlockEntityType<QuantumMinerAdvancedEntity>> QUANTUM_MINER_ADVANCED_ENTITY = BLOCK_ENTITIES.register("quantum_miner_advanced", () -> BlockEntityType.Builder.of(QuantumMinerAdvancedEntity::new, CtiBlock.quantum_miner_advanced.get()).build(null));
    public static final RegistryObject<BlockEntityType<ReactorNeutronCollectorEntity>> REACTOR_NEUTRON_COLLECTOR = BLOCK_ENTITIES.register("reactor_neutron_collector", () -> BlockEntityType.Builder.of(ReactorNeutronCollectorEntity::new, CtiBlock.reactor_neutron_collector.get()).build(null));
    public static final RegistryObject<BlockEntityType<AlloyCentrifugeEntity>> ALLOY_CENTRIFUGE = BLOCK_ENTITIES.register("alloy_centrifuge", () -> BlockEntityType.Builder.of(AlloyCentrifugeEntity::new, CtiBlock.alloy_centrifuge_block.get()).build(null));
    public static final RegistryObject<BlockEntityType<SodiumCoolerEntity>> SODIUM_COOLER = BLOCK_ENTITIES.register("sodium_cooler", () -> BlockEntityType.Builder.of(SodiumCoolerEntity::new, CtiBlock.sodium_cooler_block.get()).build(null));


    public static final RegistryObject<BlockEntityType<HepatizonCastingBlockEntity.Table>> HEPATIZON_TABLE =
            BLOCK_ENTITIES.register("hepatizon_casting_table_be",()->
                    BlockEntityType.Builder.of(HepatizonCastingBlockEntity.Table::new, CtiBlock.HEPATIZON_TABLE.get())
                            .build(null));
    public static final RegistryObject<BlockEntityType<HepatizonCastingBlockEntity.Basin>> HEPATIZON_BASIN =
            BLOCK_ENTITIES.register("hepatizon_casting_basin_be",()->
                    BlockEntityType.Builder.of(HepatizonCastingBlockEntity.Basin::new, CtiBlock.HEPATIZON_BASIN.get())
                            .build(null));
    public static final RegistryObject<BlockEntityType<HepatizonFaucetBlockEntity>> HEPATIZON_FAUCET =
            BLOCK_ENTITIES.register("hepatizon_faucet_be",()->
                    BlockEntityType.Builder.of(HepatizonFaucetBlockEntity::new, CtiBlock.HEPATIZON_FAUCET.get())
                            .build(null));

    public static final RegistryObject<BlockEntityType<ZirconiumCastingBlockEntity.Table>> ZR_ALLOY_TABLE =
            BLOCK_ENTITIES.register("zirconium_alloy_table_be",()->
                    BlockEntityType.Builder.of(ZirconiumCastingBlockEntity.Table::new, CtiBlock.ZR_ALLOY_TABLE.get())
                            .build(null));
    public static final RegistryObject<BlockEntityType<ZirconiumCastingBlockEntity.Basin>> ZR_ALLOY_BASIN =
            BLOCK_ENTITIES.register("zirconium_alloy_basin_be",()->
                    BlockEntityType.Builder.of(ZirconiumCastingBlockEntity.Basin::new, CtiBlock.ZR_ALLOY_BASIN.get())
                            .build(null));
    public static final RegistryObject<BlockEntityType<ZirconiumFaucetBlockEntity>> ZR_ALLOY_FAUCET =
            BLOCK_ENTITIES.register("zirconium_alloy_faucet_be",()->
                    BlockEntityType.Builder.of(ZirconiumFaucetBlockEntity::new, CtiBlock.ZR_ALLOY_FAUCET.get())
                            .build(null));


    public static final RegistryObject<BlockEntityType<AdvancedAlloyerBlockEntity>> ADVANCED_ALLOYER =
            BLOCK_ENTITIES.register("advanced_alloyer_be",()->
                    BlockEntityType.Builder.of(AdvancedAlloyerBlockEntity::new, CtiBlock.ADVANCED_ALLOYER.get())
                            .build(null));

    public static final RegistryObject<BlockEntityType<RefineryControllerBlockEntity>> REFINERY =
            BLOCK_ENTITIES.register("refinery_be",()->
                    BlockEntityType.Builder.of(RefineryControllerBlockEntity::new, CtiBlock.REFINERY.get())
                            .build(null));

    public static final RegistryObject<BlockEntityType<ElectrolyserControllerBlockEntity>> ELECTROLYSER_CATHODE =
            BLOCK_ENTITIES.register("electrolyser_cathode_controller_be", () ->
                    BlockEntityType.Builder.of((pos, state) -> new ElectrolyserControllerBlockEntity(pos, state, ElectrodeSide.CATHODE), CtiBlock.ELECTROLYSER_CATHODE_CONTROLLER.get())
                            .build(null));
    public static final RegistryObject<BlockEntityType<ElectrolyserControllerBlockEntity>> ELECTROLYSER_ANODE =
            BLOCK_ENTITIES.register("electrolyser_anode_controller_be", () ->
                    BlockEntityType.Builder.of((pos, state) -> new ElectrolyserControllerBlockEntity(pos, state, ElectrodeSide.ANODE), CtiBlock.ELECTROLYSER_ANODE_CONTROLLER.get())
                            .build(null));
    public static final RegistryObject<BlockEntityType<ElectronPortBlockEntity>> ELECTRON_PORT =
            BLOCK_ENTITIES.register("silicated_electron_port_be", () ->
                    BlockEntityType.Builder.of(ElectronPortBlockEntity::new, CtiBlock.SILICATED_ELECTRON_PORT.get())
                            .build(null));
    public static final RegistryObject<BlockEntityType<SilicatedEnergyStorageBlockEntity>> SILICATED_ENERGY_STORAGE =
            BLOCK_ENTITIES.register("silicated_energy_storage_be", () ->
                    BlockEntityType.Builder.of(SilicatedEnergyStorageBlockEntity::new, CtiBlock.SILICATED_ENERGY_STORAGE.get())
                            .build(null));
    public static final RegistryObject<BlockEntityType<ReinforcedSilicatedEnergyStorageBlockEntity>> REINFORCED_SILICATED_ENERGY_STORAGE =
            BLOCK_ENTITIES.register("reinforced_silicated_energy_storage_be", () ->
                    BlockEntityType.Builder.of(ReinforcedSilicatedEnergyStorageBlockEntity::new, CtiBlock.REINFORCED_SILICATED_ENERGY_STORAGE.get())
                            .build(null));

    public static final RegistryObject<BlockEntityType<BatchedCasterControllerBlockEntity>> BATCHED_CASTER =
            BLOCK_ENTITIES.register("batched_caster_controller_be", () ->
                    BlockEntityType.Builder.of(BatchedCasterControllerBlockEntity::new, CtiBlock.BATCHED_CASTER_CONTROLLER.get())
                            .build(null));
    public static final RegistryObject<BlockEntityType<SilicatedItemOutputBlockEntity>> SILICATED_ITEM_OUTPUT =
            BLOCK_ENTITIES.register("silicated_item_output_be", () ->
                    BlockEntityType.Builder.of(SilicatedItemOutputBlockEntity::new, CtiBlock.SILICATED_ITEM_OUTPUT.get())
                            .build(null));

    public static final RegistryObject<BlockEntityType<SoulForgeControllerBlockEntity>> SOUL_FORGE =
            BLOCK_ENTITIES.register("soul_forge_be",()->
                    BlockEntityType.Builder.of(SoulForgeControllerBlockEntity::new, CtiBlock.SOUL_FORGE.get())
                            .build(null));

    public static final RegistryObject<BlockEntityType<SoulBrickHeatConductorBlockEntity>> SOUL_BRICK_HEAT_CONDUCTOR =
            BLOCK_ENTITIES.register("soul_brick_heat_conductor_be", () ->
                    BlockEntityType.Builder.of(SoulBrickHeatConductorBlockEntity::new,
                                    CtiBlock.SOUL_BRICK_HEAT_CONDUCTOR.get())
                            .build(null));

    public static final RegistryObject<BlockEntityType<SoulValveBlockEntity>> SOUL_VALVE =
            BLOCK_ENTITIES.register("soul_valve", () ->
                    BlockEntityType.Builder.of(SoulValveBlockEntity::new,
                                    CtiBlock.SOUL_VALVE.get())
                            .build(null));

    public static final RegistryObject<BlockEntityType<CtiTankBlockEntity>> TANK =
            BLOCK_ENTITIES.register("tank",()->
                    BlockEntityType.Builder.of(CtiTankBlockEntity::new, CtiBlock.SILICATED_TANK.get(SearedTankBlock.TankType.FUEL_GAUGE),
                                    CtiBlock.SILICATED_TANK.get(SearedTankBlock.TankType.INGOT_GAUGE),
                                    CtiBlock.SOUL_FORGE_TANK.get(SearedTankBlock.TankType.FUEL_GAUGE),
                                    CtiBlock.SOUL_FORGE_TANK.get(SearedTankBlock.TankType.INGOT_GAUGE))
                            .build(null));
    public static final RegistryObject<BlockEntityType<ValveBlockEntity>> VAULT =
            BLOCK_ENTITIES.register("vault", () ->
                    BlockEntityType.Builder.of(ValveBlockEntity::new, CtiBlock.SILICATED_VALVE.get())
                            .build(null));

    public static final RegistryObject<BlockEntityType<ConstrainedDrainBlockEntity>> CONSTRAINED_SILICATED_DRAIN =
            BLOCK_ENTITIES.register("constrained_silicated_drain_be", () ->
                    BlockEntityType.Builder.of(ConstrainedDrainBlockEntity::new, CtiBlock.CONSTRAINED_SILICATED_DRAIN.get())
                            .build(null));
    // 硅碳/熔魂的排液孔、疏导孔、滑槽使用CTI自己的方块实体类型,使结构破坏/重成型时方块实体能被保留
    public static final RegistryObject<BlockEntityType<CtiDrainBlockEntity>> DRAIN =
            BLOCK_ENTITIES.register("drain", () ->
                    BlockEntityType.Builder.of(CtiDrainBlockEntity::new, CtiBlock.SILICATED_DRAIN.get(), CtiBlock.SOUL_FORGE_DRAIN.get())
                            .build(null));
    public static final RegistryObject<BlockEntityType<CtiDuctBlockEntity>> DUCT =
            BLOCK_ENTITIES.register("duct", () ->
                    BlockEntityType.Builder.of(CtiDuctBlockEntity::new, CtiBlock.SILICATED_DUCT.get(), CtiBlock.SOUL_FORGE_DUCT.get())
                            .build(null));
    public static final RegistryObject<BlockEntityType<CtiChuteBlockEntity>> CHUTE =
            BLOCK_ENTITIES.register("chute", () ->
                    BlockEntityType.Builder.of(CtiChuteBlockEntity::new, CtiBlock.SILICATED_CHUTE.get(), CtiBlock.SOUL_FORGE_CHUTE.get())
                            .build(null));

    public static final RegistryObject<BlockEntityType<ManaInterfaceBE>> MANA_INTERFACE =
            BLOCK_ENTITIES.register("mana_interface",()-> {
                        var type = BlockEntityType.Builder.of(ManaInterfaceBE::new, CtiBlock.MANA_INTERFACE.get())
                                .build(null);
                        CtiBlock.MANA_INTERFACE.get().setBlockEntity(ManaInterfaceBE.class, type, null, null);
                        return type;
                    });

    public static final RegistryObject<BlockEntityType<CreativeEnergyCell16kBE>> CREATIVE_ENERGY_CELL_16K_BE =
            BLOCK_ENTITIES.register("creative_energy_cell_16k",()-> {
                var type = BlockEntityType.Builder.of(CreativeEnergyCell16kBE::new, CtiBlock.CREATIVE_ENERGY_CELL_16K.get())
                        .build(null);
                CtiBlock.CREATIVE_ENERGY_CELL_16K.get().setBlockEntity(CreativeEnergyCell16kBE.class, type, null, (pLevel, pPos, pState, pBlockEntity) ->
                {
                    var grid = pBlockEntity.getGridNode();
                    if (grid!=null&&grid.getGrid()!=null&&grid.getGrid().getEnergyService()!=null){
                        grid.getGrid().getEnergyService().injectPower(pBlockEntity.getAEMaxPower(), Actionable.MODULATE);
                    }
                });
                return type;
            });

    public static final RegistryObject<BlockEntityType<LiCoBatteryBlockEntity>> LI_CO_BATTERY =
            BLOCK_ENTITIES.register("li_co_battery_be", () ->
                    BlockEntityType.Builder.of(LiCoBatteryBlockEntity::new, CtiBlock.LI_CO_BATTERY.get())
                            .build(null));

    public static final RegistryObject<BlockEntityType<ReactiveFLowerBE>> REACTIVE_FLOWER =
            BLOCK_ENTITIES.register("reactive_flower",()-> BlockEntityType.Builder.of(ReactiveFLowerBE::new, CtiBlock.REACTIVE_FLOWER.get(),CtiBlock.FLOATING_REACTIVE_FLOWER.get())
                    .build(null));
    public static class MekBE{
        public static final TileEntityTypeDeferredRegister TILE_ENTITY_TYPES = new TileEntityTypeDeferredRegister(Cti.MOD_ID);
        public static final TileEntityTypeRegistryObject<FissionNanoFixPortBlockEntity> FISSION_NANO_FIX_PORT = TILE_ENTITY_TYPES.register(MekBlock.FISSION_NANO_FIX_PORT_BLOCK, FissionNanoFixPortBlockEntity::new);

    }
    public static class MekBlock{
        public static final BlockDeferredRegister MEKANISM_BLOCKS = new BlockDeferredRegister(Cti.MOD_ID);
        private static <BLOCK extends Block & IHasDescription> BlockRegistryObject<BLOCK, ItemBlockTooltip<BLOCK>> registerTooltipBlock(String name, Supplier<BLOCK> blockCreator) {
            return MEKANISM_BLOCKS.registerDefaultProperties(name, blockCreator, ItemBlockTooltip::new);
        }
        public static final BlockRegistryObject<BlockBasicMultiblock<FissionNanoFixPortBlockEntity>,ItemBlockTooltip<BlockBasicMultiblock<FissionNanoFixPortBlockEntity>>> FISSION_NANO_FIX_PORT_BLOCK = registerTooltipBlock("fission_nano_fix_port",()->new BlockBasicMultiblock<>(MekBEType.FISSION_NANO_FIX_PORT_BE_TYPE));
    }
    public static class MekBEType{
        public static final BlockTypeTile<FissionNanoFixPortBlockEntity> FISSION_NANO_FIX_PORT_BE_TYPE = BlockTypeTile.BlockTileBuilder
                .createBlock(() -> MekBE.FISSION_NANO_FIX_PORT, () -> "cti.tooltip.fission_nano_fix_port")
                .withGui(() -> GeneratorsContainerTypes.FISSION_REACTOR, GeneratorsLang.FISSION_REACTOR)
                .withSound(GeneratorsSounds.FISSION_REACTOR)
                .externalMultiblock()
                .build();
    }



}

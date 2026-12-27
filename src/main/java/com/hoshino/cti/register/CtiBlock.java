package com.hoshino.cti.register;

import com.hoshino.cti.Blocks.*;
import com.hoshino.cti.Blocks.BlockEntity.tinker.*;
import com.hoshino.cti.Blocks.BlockEntity.tinker.electrolyser.ElectronPortBlockEntity;
import com.hoshino.cti.Blocks.BlockEntity.tinker.electrolyser.ReinforcedSilicatedEnergyStorageBlockEntity;
import com.hoshino.cti.Blocks.BlockEntity.tinker.electrolyser.SilicatedEnergyStorageBlockEntity;
import com.hoshino.cti.Blocks.Machine.*;
import com.hoshino.cti.Cti;
import com.hoshino.cti.Screen.menu.ConstrainedDrainMenu;
import com.hoshino.cti.recipe.ElectrodeSide;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import slimeknights.mantle.registration.object.EnumObject;
import slimeknights.mantle.fluid.FluidTransferHelper;
import slimeknights.tconstruct.common.registration.BlockDeferredRegisterExtension;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;
import slimeknights.tconstruct.smeltery.block.CastingBasinBlock;
import slimeknights.tconstruct.smeltery.block.CastingTableBlock;
import slimeknights.tconstruct.smeltery.block.component.*;
import slimeknights.tconstruct.smeltery.block.controller.AlloyerBlock;
import com.hoshino.cti.Blocks.BlockEntity.tinker.soulforge.SoulBrickHeatConductorBlockEntity;
import com.hoshino.cti.Blocks.BlockEntity.tinker.soulforge.SoulValveBlockEntity;
import com.hoshino.cti.Blocks.BlockEntity.tinker.ValveBlockEntity;
import slimeknights.tconstruct.smeltery.item.TankItem;
import slimeknights.tconstruct.world.block.CrystalClusterBlock;
import vazkii.botania.api.block_entity.SpecialFlowerBlockEntity;
import vazkii.botania.common.block.BotaniaBlocks;
import vazkii.botania.common.block.FloatingSpecialFlowerBlock;
import vazkii.botania.forge.block.ForgeSpecialFlowerBlock;

import java.util.List;
import java.util.function.Supplier;


public class CtiBlock {
    public static final DeferredRegister<Block> BLOCK = DeferredRegister.create(ForgeRegistries.BLOCKS, "cti");
    private static final BlockBehaviour.Properties FLOWER_PROPS = BlockBehaviour.Properties.copy(Blocks.POPPY);
    private static final BlockBehaviour.Properties FLOATING_PROPS = BotaniaBlocks.FLOATING_PROPS;
    public static final BlockDeferredRegisterExtension BLOCK_EXT = new BlockDeferredRegisterExtension(Cti.MOD_ID);
    public static final RegistryObject<Block> unipolar_magnet_budding = BLOCK.register("unipolar_magnet_budding", () -> new unipolarBudding(BlockBehaviour.Properties.of(Material.AMETHYST).lightLevel((BlockStateBase) -> 15).sound(SoundType.AMETHYST).randomTicks().destroyTime(1)));
    public static final RegistryObject<Block> unipolar_magnet = BLOCK.register("unipolar_magnet", () -> new CrystalClusterBlock(SoundEvents.AMETHYST_BLOCK_CHIME, 7, 3, BlockBehaviour.Properties.of(Material.AMETHYST).noOcclusion().sound(SoundType.AMETHYST_CLUSTER).strength(5.5F).lightLevel((BlockStateBase) -> 5).destroyTime(1)));
    public static final RegistryObject<Block> overdense_glacio_stone = BLOCK.register("overdense_glacio_stone", () -> new OverdenseGlacioStone(BlockBehaviour.Properties.of(Material.METAL).sound(SoundType.ANCIENT_DEBRIS).randomTicks().destroyTime(3)));
    public static final RegistryObject<Block> ultra_dense_hydride_ore = BLOCK.register("ultra_dense_hydride_ore", () -> new Block(BlockBehaviour.Properties.of(Material.AMETHYST).sound(SoundType.AMETHYST).lightLevel((BlockStateBase) -> 10)));
    public static final RegistryObject<Block> fracture_silicon = BLOCK.register("fracture_silicon", () -> new CrystalClusterBlock(SoundEvents.AMETHYST_BLOCK_CHIME, 7, 3, BlockBehaviour.Properties.of(Material.AMETHYST).noOcclusion().sound(SoundType.AMETHYST_CLUSTER).strength(2.5F).lightLevel((BlockStateBase) -> 5).destroyTime(1)));
    public static final RegistryObject<Block> rasterite = BLOCK.register("rasterite", () -> new CrystalClusterBlock(SoundEvents.AMETHYST_BLOCK_CHIME, 7, 3, BlockBehaviour.Properties.of(Material.AMETHYST).noOcclusion().sound(SoundType.AMETHYST_CLUSTER).strength(2.5F).lightLevel((BlockStateBase) -> 5).destroyTime(1)));
    public static final RegistryObject<Block> rasterite_budding = BLOCK.register("rasterite_budding", () -> new RasteriteBudding(BlockBehaviour.Properties.of(Material.AMETHYST).lightLevel((BlockStateBase) -> 5).sound(SoundType.AMETHYST).randomTicks()));
    public static final RegistryObject<Block> fracture_silicon_budding = BLOCK.register("fracture_silicon_budding", () -> new FractureSiliconBudding(BlockBehaviour.Properties.of(Material.AMETHYST).lightLevel((BlockStateBase) -> 15).sound(SoundType.AMETHYST).randomTicks()));
    public static final RegistryObject<Block> meteorite_ore = BLOCK.register("meteorite_ore", () -> new Block(BlockBehaviour.Properties.of(Material.METAL).sound(SoundType.ANCIENT_DEBRIS).lightLevel((BlockStateBase) -> 3)));
    public static final RegistryObject<Block> quantum_meteorite_ore = BLOCK.register("quantum_meteorite_ore", () -> new Block(BlockBehaviour.Properties.of(Material.METAL).sound(SoundType.ANCIENT_DEBRIS).lightLevel((BlockStateBase) -> 15)){
        @Override
        public List<ItemStack> getDrops(BlockState pState, LootContext.Builder pBuilder) {
            return List.of( new ItemStack(this.asItem()));
        }
    });
    public static final RegistryObject<GlassBlock> aluminium_glass = BLOCK.register("aluminium_glass", () -> new GlassBlock(BlockBehaviour.Properties.of(Material.GLASS,MaterialColor.COLOR_YELLOW)
            .sound(SoundType.GLASS).strength(5)
            .noOcclusion()
            .destroyTime(6)
            .requiresCorrectToolForDrops()
            .isValidSpawn((a,b,c,d)->false)
            .lightLevel((a)->15)
            .isViewBlocking((a,b,c)->false)
            .isSuffocating((a,b,c)->false)
            .isRedstoneConductor((a,b,c)->true)
    ){
        @Override
        public float getEnchantPowerBonus(BlockState state, LevelReader level, BlockPos pos) {
            return 7355608;
        }
    });
    public static final RegistryObject<Block> qi_yao_matrix = BLOCK.register("qi_yao_matrix", () -> new Block(BlockBehaviour.Properties.of(Material.METAL,MaterialColor.COLOR_BLUE)
            .sound(SoundType.GLASS).strength(5)
            .noOcclusion()
            .requiresCorrectToolForDrops()
            .isValidSpawn((a,b,c,d)->false)
            .lightLevel((a)->0)
            .isViewBlocking((a,b,c)->false)
            .isSuffocating((a,b,c)->false)
            .isRedstoneConductor((a,b,c)->true)
    ){
        @Override
        public float getEnchantPowerBonus(BlockState state, LevelReader level, BlockPos pos) {
            return 7;
        }
    });
    public static final RegistryObject<BaseEntityBlock> atmosphere_extractor = BLOCK.register("atmosphere_extractor", () -> new AtmosphereExtractorBlock(BlockBehaviour.Properties.of(Material.METAL).sound(SoundType.METAL).destroyTime(2).requiresCorrectToolForDrops()));
    public static final RegistryObject<BaseEntityBlock> atmosphere_condensator = BLOCK.register("atmosphere_condensator", () -> new AtmosphereCondensatorBlock(BlockBehaviour.Properties.of(Material.METAL).sound(SoundType.METAL).destroyTime(2).requiresCorrectToolForDrops()));
    public static final RegistryObject<BaseEntityBlock> quantum_miner = BLOCK.register("quantum_miner", () -> new QuantumMinerBlock(BlockBehaviour.Properties.of(Material.METAL).sound(SoundType.METAL).destroyTime(2).requiresCorrectToolForDrops()));
    public static final RegistryObject<BaseEntityBlock> quantum_miner_advanced = BLOCK.register("quantum_miner_advanced", () -> new QuantumMinerAdvancdBlock(BlockBehaviour.Properties.of(Material.METAL).sound(SoundType.METAL).destroyTime(2).requiresCorrectToolForDrops()));
    public static final RegistryObject<BaseEntityBlock> reactor_neutron_collector = BLOCK.register("reactor_neutron_collector", () -> new ReactorNeutronCollectorBlock(BlockBehaviour.Properties.of(Material.METAL).sound(SoundType.METAL).destroyTime(2).requiresCorrectToolForDrops()));
    public static final RegistryObject<BaseEntityBlock> alloy_centrifuge_block = BLOCK.register("alloy_centrifuge", () -> new AlloyCentrifugeBlock(BlockBehaviour.Properties.of(Material.METAL).sound(SoundType.METAL).destroyTime(2).requiresCorrectToolForDrops()));
    public static final RegistryObject<BaseEntityBlock> sodium_cooler_block = BLOCK.register("sodium_cooler", () -> new SodiumCooler(BlockBehaviour.Properties.of(Material.METAL).sound(SoundType.METAL).destroyTime(2).requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> HEPATIZON_FAUCET = BLOCK.register("hepatizon_faucet", () ->
            new HepatizonFaucetBlock(BlockBehaviour.Properties.copy(TinkerSmeltery.searedFaucet.get()).sound(SoundType.NETHERITE_BLOCK)));
    public static final RegistryObject<Block> HEPATIZON_TABLE = BLOCK.register("hepatizon_casting_table", () ->
            new CastingTableBlock(BlockBehaviour.Properties.copy(TinkerSmeltery.searedTable.get())
                    .sound(SoundType.NETHERITE_BLOCK),true) {
                @Override
                public List<ItemStack> getDrops(BlockState p_60537_, LootContext.Builder p_60538_) {
                    return List.of( new ItemStack(this.asItem()));
                }
                @Override
                public @NotNull BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
                    return new HepatizonCastingBlockEntity.Table(pPos,pState);
                }

                @Override
                public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, BlockState pState, BlockEntityType<T> check) {
                    return HepatizonCastingBlockEntity.getTicker(pLevel,check, CtiBlockEntityType.HEPATIZON_TABLE.get());
                }
                @Override
                public void appendHoverText(ItemStack pStack, @Nullable BlockGetter pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
                    pTooltip.add(Component.translatable("tooltip.cti.hepatizon_casting",4).withStyle(ChatFormatting.GRAY));
                }
            });
    public static final RegistryObject<Block> HEPATIZON_BASIN = BLOCK.register("hepatizon_casting_basin", () ->
            new CastingBasinBlock(BlockBehaviour.Properties.copy(TinkerSmeltery.searedTable.get())
                    .sound(SoundType.NETHERITE_BLOCK),true) {
                @Override
                public List<ItemStack> getDrops(BlockState p_60537_, LootContext.Builder p_60538_) {
                    return List.of( new ItemStack(this.asItem()));
                }
                @Override
                public @NotNull BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
                    return new HepatizonCastingBlockEntity.Basin(pPos,pState);
                }

                @Override
                public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, BlockState pState, BlockEntityType<T> check) {
                    return HepatizonCastingBlockEntity.getTicker(pLevel,check, CtiBlockEntityType.HEPATIZON_BASIN.get());
                }
                @Override
                public void appendHoverText(ItemStack pStack, @Nullable BlockGetter pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
                    pTooltip.add(Component.translatable("tooltip.cti.hepatizon_casting",4).withStyle(ChatFormatting.GRAY));
                }
            });


    public static final RegistryObject<Block> ZR_ALLOY_FAUCET = BLOCK.register("zirconium_alloy_faucet", () ->
            new ZirconiumFaucetBlock(BlockBehaviour.Properties.copy(TinkerSmeltery.searedFaucet.get()).sound(SoundType.NETHERITE_BLOCK)));
    public static final RegistryObject<Block> ZR_ALLOY_TABLE = BLOCK.register("zirconium_alloy_casting_table", () ->
            new ZirconiumTableBlock(BlockBehaviour.Properties.copy(TinkerSmeltery.searedTable.get())
                    .sound(SoundType.NETHERITE_BLOCK),true) {
                @Override
                public List<ItemStack> getDrops(BlockState p_60537_, LootContext.Builder p_60538_) {
                    return List.of( new ItemStack(this.asItem()));
                }
                @Override
                public @NotNull BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
                    return new ZirconiumCastingBlockEntity.Table(pPos,pState);
                }

                @Override
                public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, BlockState pState, BlockEntityType<T> check) {
                    return ZirconiumCastingBlockEntity.getTicker(pLevel,check, CtiBlockEntityType.ZR_ALLOY_TABLE.get());
                }
                @Override
                public void appendHoverText(ItemStack pStack, @Nullable BlockGetter pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
                    pTooltip.add(Component.translatable("tooltip.cti.zirconium_alloy_casting").withStyle(ChatFormatting.GRAY));
                    pTooltip.add(Component.translatable("tooltip.cti.zirconium_alloy_casting2").withStyle(ChatFormatting.GRAY));
                    pTooltip.add(Component.translatable("tooltip.cti.zirconium_alloy_casting3").withStyle(ChatFormatting.DARK_AQUA));
                }
            });
    public static final RegistryObject<Block> ZR_ALLOY_BASIN = BLOCK.register("zirconium_alloy_casting_basin", () ->
            new ZirconiumBasinBlock(BlockBehaviour.Properties.copy(TinkerSmeltery.searedTable.get())
                    .sound(SoundType.NETHERITE_BLOCK),true) {
                @Override
                public List<ItemStack> getDrops(BlockState p_60537_, LootContext.Builder p_60538_) {
                    return List.of( new ItemStack(this.asItem()));
                }
                @Override
                public @NotNull BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
                    return new ZirconiumCastingBlockEntity.Basin(pPos,pState);
                }

                @Override
                public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, BlockState pState, BlockEntityType<T> check) {
                    return ZirconiumCastingBlockEntity.getTicker(pLevel,check, CtiBlockEntityType.ZR_ALLOY_BASIN.get());
                }
                @Override
                public void appendHoverText(ItemStack pStack, @Nullable BlockGetter pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
                    pTooltip.add(Component.translatable("tooltip.cti.zirconium_alloy_casting").withStyle(ChatFormatting.GRAY));
                    pTooltip.add(Component.translatable("tooltip.cti.zirconium_alloy_casting2").withStyle(ChatFormatting.GRAY));
                    pTooltip.add(Component.translatable("tooltip.cti.zirconium_alloy_casting3").withStyle(ChatFormatting.DARK_AQUA));
                }
            });


    public static final RegistryObject<Block> ADVANCED_ALLOYER = BLOCK.register("advanced_alloyer", () ->
            new AlloyerBlock(BlockBehaviour.Properties.copy(TinkerSmeltery.scorchedFaucet.get()).sound(SoundType.NETHERITE_BLOCK)){
                @Override
                public @NotNull BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
                    return new AdvancedAlloyerBlockEntity(pPos,pState);
                }
                @Override
                public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, BlockState pState, BlockEntityType<T> wanted) {
                    return AdvancedAlloyerBlockEntity.getTicker(pLevel,wanted,CtiBlockEntityType.ADVANCED_ALLOYER.get());
                }

                @Override
                public List<ItemStack> getDrops(BlockState p_60537_, LootContext.Builder p_60538_) {
                    return List.of(new ItemStack(this.asItem()));
                }

                @Override
                public void appendHoverText(ItemStack p_49816_, @Nullable BlockGetter p_49817_, List<Component> list, TooltipFlag p_49819_) {
                    list.add(Component.translatable("tooltip.cti.advanced_alloyer1")
                            .withStyle(ChatFormatting.GRAY));
                    list.add(Component.translatable("tooltip.cti.advanced_alloyer2")
                            .withStyle(ChatFormatting.GRAY));
                }
            });

    public static final RegistryObject<Block> REFINERY = BLOCK.register("refinery_controller", () ->
            new RefineryControllerBlock(BlockBehaviour.Properties.copy(TinkerSmeltery.scorchedBricks.get()).sound(SoundType.AMETHYST)));
    public static final RegistryObject<Block> SOUL_FORGE = BLOCK.register("soul_forge_controller", () ->
            new SoulForgeControllerBlock(BlockBehaviour.Properties.copy(TinkerSmeltery.scorchedBricks.get()).sound(SoundType.SOUL_SAND).lightLevel(s -> 7)));
    public static final RegistryObject<Block> SOUL_BRICK_HEAT_CONDUCTOR = BLOCK.register("soul_brick_heat_conductor", () ->
            new RetexturedOrientableSmelteryBlock(BlockBehaviour.Properties.copy(TinkerSmeltery.scorchedBricks.get()).sound(SoundType.SOUL_SAND), SoulBrickHeatConductorBlockEntity::new) {
                @Override
                public List<ItemStack> getDrops(BlockState p_60537_, LootContext.Builder p_60538_) {
                    return List.of(new ItemStack(this.asItem()));
                }

                @Override
                public void appendHoverText(ItemStack pStack, @Nullable BlockGetter pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
                    pTooltip.add(Component.translatable("tooltip.cti.soul_brick_heat_conductor").withStyle(ChatFormatting.GRAY));
                }

                @Override
                public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, BlockState pState, BlockEntityType<T> pBlockEntityType) {
                    return SoulBrickHeatConductorBlockEntity.getTicker(pLevel,pBlockEntityType,CtiBlockEntityType.SOUL_BRICK_HEAT_CONDUCTOR.get());
                }

                @Override
                public void neighborChanged(BlockState pState, Level pLevel, BlockPos pPos, Block pBlock, BlockPos pFromPos, boolean pIsMoving) {
                    super.neighborChanged(pState, pLevel, pPos, pBlock, pFromPos, pIsMoving);
                    var be = pLevel.getBlockEntity(pPos);
                    if (be instanceof SoulBrickHeatConductorBlockEntity entity&&!pLevel.isClientSide)
                        entity.initializeHeatExchangers(pLevel,pPos);
                }
            });
    public static final RegistryObject<Block> SOUL_VALVE = BLOCK.register("soul_valve", () ->
            new RetexturedOrientableSmelteryBlock(BlockBehaviour.Properties.copy(TinkerSmeltery.scorchedDrain.get()).sound(SoundType.SOUL_SAND), SoulValveBlockEntity::new) {
                @Override
                public List<ItemStack> getDrops(BlockState p_60537_, LootContext.Builder p_60538_) {
                    return List.of(new ItemStack(this.asItem()));
                }

                @Override
                public void appendHoverText(ItemStack pStack, @Nullable BlockGetter pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
                    pTooltip.add(Component.translatable("tooltip.cti.soul_valve").withStyle(ChatFormatting.GRAY));
                }

                @Override
                public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
                    return ValveBlockEntity.getTicker(level, type, CtiBlockEntityType.SOUL_VALVE.get());
                }
            });
    public static final RegistryObject<Block> SOUL_FORGE_BRICK = BLOCK.register("soul_forge_bricks", () ->
            new SearedBlock(BlockBehaviour.Properties.copy(TinkerSmeltery.scorchedBricks.get()).sound(SoundType.SOUL_SAND), false) {
                @Override
                public List<ItemStack> getDrops(BlockState p_60537_, LootContext.Builder p_60538_) {
                    return List.of(new ItemStack(this.asItem()));
                }

                @Override
                public void appendHoverText(ItemStack pStack, @Nullable BlockGetter pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
                    pTooltip.add(Component.translatable("tooltip.cti.soul_forge_brick").withStyle(ChatFormatting.GRAY));
                }
            });
    public static final RegistryObject<Block> SOUL_FORGE_GLASS = BLOCK.register("soul_forge_glass", () ->
            new SearedGlassBlock(BlockBehaviour.Properties.copy(TinkerSmeltery.scorchedGlass.get()).sound(SoundType.SOUL_SAND)) {
                @Override
                public List<ItemStack> getDrops(BlockState p_60537_, LootContext.Builder p_60538_) {
                    return List.of(new ItemStack(this.asItem()));
                }

                @Override
                public void appendHoverText(ItemStack pStack, @Nullable BlockGetter pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
                    pTooltip.add(Component.translatable("tooltip.cti.soul_forge_brick").withStyle(ChatFormatting.GRAY));
                }
            });
    public static final EnumObject<SearedTankBlock.TankType, SearedTankBlock> SOUL_FORGE_TANK = BLOCK_EXT
            .registerEnum("soul_forge", new SearedTankBlock.TankType[]{SearedTankBlock.TankType.FUEL_GAUGE, SearedTankBlock.TankType.INGOT_GAUGE}, tankType ->
                    new SearedTankBlock(BlockBehaviour.Properties.copy(TinkerSmeltery.scorchedGlass.get()).sound(SoundType.SOUL_SAND), tankType.getCapacity() * 4) {
                        @Override
                        public @Nullable BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
                            return new CtiTankBlockEntity(pPos, pState);
                        }

                        @Override
                        public List<ItemStack> getDrops(BlockState pState, LootContext.Builder pBuilder) {
                            return List.of(new ItemStack(this.asItem()));
                        }
                    }, searedTankBlock -> new TankItem(searedTankBlock, new Item.Properties().tab(CtiTab.MACHINE), true));
    public static final RegistryObject<Block> SOUL_FORGE_DRAIN = BLOCK.register("soul_forge_drain", () ->
            new SearedDrainBlock(BlockBehaviour.Properties.copy(TinkerSmeltery.scorchedDrain.get()).sound(SoundType.SOUL_SAND)) {
                @Override
                public @Nullable BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
                    return new CtiDrainBlockEntity(pPos, pState);
                }
                @Override
                public List<ItemStack> getDrops(BlockState p_60537_, LootContext.Builder p_60538_) {
                    return List.of(new ItemStack(this.asItem()));
                }

                @Override
                public void appendHoverText(ItemStack pStack, @Nullable BlockGetter pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
                    pTooltip.add(Component.translatable("tooltip.cti.soul_forge_brick").withStyle(ChatFormatting.GRAY));
                }
            });
    public static final RegistryObject<Block> SOUL_FORGE_DUCT = BLOCK.register("soul_forge_duct", () ->
            new SearedDuctBlock(BlockBehaviour.Properties.copy(TinkerSmeltery.scorchedDrain.get()).sound(SoundType.SOUL_SAND)) {
                @Override
                public @Nullable BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
                    return new CtiDuctBlockEntity(pPos, pState);
                }
                @Override
                public List<ItemStack> getDrops(BlockState p_60537_, LootContext.Builder p_60538_) {
                    return List.of(new ItemStack(this.asItem()));
                }

                @Override
                public void appendHoverText(ItemStack pStack, @Nullable BlockGetter pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
                    pTooltip.add(Component.translatable("tooltip.cti.soul_forge_brick").withStyle(ChatFormatting.GRAY));
                }
            });
    public static final RegistryObject<Block> SOUL_FORGE_CHUTE = BLOCK.register("soul_forge_chute", () ->
            new RetexturedOrientableSmelteryBlock(BlockBehaviour.Properties.copy(TinkerSmeltery.scorchedDrain.get()).sound(SoundType.SOUL_SAND), CtiChuteBlockEntity::new) {
                @Override
                public List<ItemStack> getDrops(BlockState p_60537_, LootContext.Builder p_60538_) {
                    return List.of(new ItemStack(this.asItem()));
                }

                @Override
                public void appendHoverText(ItemStack pStack, @Nullable BlockGetter pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
                    pTooltip.add(Component.translatable("tooltip.cti.soul_forge_brick").withStyle(ChatFormatting.GRAY));
                }
            });
    public static final RegistryObject<Block> SILICATED_BRICK = BLOCK.register("silicated_bricks", () ->
            new SearedBlock(BlockBehaviour.Properties.copy(TinkerSmeltery.scorchedBricks.get()).sound(SoundType.AMETHYST),false) {
                @Override
                public List<ItemStack> getDrops(BlockState p_60537_, LootContext.Builder p_60538_) {
                    return List.of( new ItemStack(this.asItem()));
                }
                @Override
                public void appendHoverText(ItemStack pStack, @Nullable BlockGetter pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
                    pTooltip.add(Component.translatable("tooltip.cti.silicated_brick").withStyle(ChatFormatting.GRAY));
                }
            });
    public static final RegistryObject<Block> SILICATED_GLASS = BLOCK.register("silicated_glass",()->
            new SearedGlassBlock(BlockBehaviour.Properties.copy(TinkerSmeltery.scorchedGlass.get()).sound(SoundType.AMETHYST)){
                @Override
                public List<ItemStack> getDrops(BlockState p_60537_, LootContext.Builder p_60538_) {
                    return List.of( new ItemStack(this.asItem()));
                }
                @Override
                public void appendHoverText(ItemStack pStack, @Nullable BlockGetter pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
                    pTooltip.add(Component.translatable("tooltip.cti.silicated_brick").withStyle(ChatFormatting.GRAY));
                }
            });
    public static final EnumObject<SearedTankBlock.TankType,SearedTankBlock> SILICATED_TANK = BLOCK_EXT
            .registerEnum("silicated",new SearedTankBlock.TankType[]{SearedTankBlock.TankType.FUEL_GAUGE, SearedTankBlock.TankType.INGOT_GAUGE},tankType ->
                    new SearedTankBlock(BlockBehaviour.Properties.copy(TinkerSmeltery.scorchedGlass.get()).sound(SoundType.AMETHYST),tankType.getCapacity()*4){
                        @Override
                        public @Nullable BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
                            return new CtiTankBlockEntity(pPos,pState);
                        }

                        @Override
                        public List<ItemStack> getDrops(BlockState pState, LootContext.Builder pBuilder) {
                            return List.of(new ItemStack(this.asItem()));
                        }
                    }, searedTankBlock -> new TankItem(searedTankBlock,new Item.Properties().tab(CtiTab.MACHINE),true));
    public static final RegistryObject<Block> SILICATED_DRAIN = BLOCK.register("silicated_drain",()->
            new SearedDrainBlock(BlockBehaviour.Properties.copy(TinkerSmeltery.scorchedDrain.get()).sound(SoundType.AMETHYST)){
                @Override
                public @Nullable BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
                    return new CtiDrainBlockEntity(pPos, pState);
                }
                @Override
                public List<ItemStack> getDrops(BlockState p_60537_, LootContext.Builder p_60538_) {
                    return List.of( new ItemStack(this.asItem()));
                }
                @Override
                public void appendHoverText(ItemStack pStack, @Nullable BlockGetter pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
                    pTooltip.add(Component.translatable("tooltip.cti.silicated_brick").withStyle(ChatFormatting.GRAY));
                }
            });
    public static final RegistryObject<Block> SILICATED_DUCT = BLOCK.register("silicated_duct",()->
            new SearedDuctBlock(BlockBehaviour.Properties.copy(TinkerSmeltery.scorchedDrain.get()).sound(SoundType.AMETHYST)){
                @Override
                public @Nullable BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
                    return new CtiDuctBlockEntity(pPos, pState);
                }
                @Override
                public List<ItemStack> getDrops(BlockState p_60537_, LootContext.Builder p_60538_) {
                    return List.of( new ItemStack(this.asItem()));
                }
                @Override
                public void appendHoverText(ItemStack pStack, @Nullable BlockGetter pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
                    pTooltip.add(Component.translatable("tooltip.cti.silicated_brick").withStyle(ChatFormatting.GRAY));
                }
            });
    public static final RegistryObject<Block> CONSTRAINED_SILICATED_DRAIN = BLOCK.register("constrained_silicated_drain",()->
            new RetexturedOrientableSmelteryBlock(BlockBehaviour.Properties.copy(TinkerSmeltery.scorchedDrain.get()).sound(SoundType.AMETHYST), ConstrainedDrainBlockEntity::new){
                @Override
                public List<ItemStack> getDrops(BlockState p_60537_, LootContext.Builder p_60538_) {
                    return List.of( new ItemStack(this.asItem()));
                }
                @Override
                public void appendHoverText(ItemStack pStack, @Nullable BlockGetter pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
                    pTooltip.add(Component.translatable("tooltip.cti.silicated_brick").withStyle(ChatFormatting.GRAY));
                    pTooltip.add(Component.translatable("tooltip.cti.constrained_silicated_drain").withStyle(ChatFormatting.GRAY));
                }
                @SuppressWarnings("deprecation")
                @Deprecated
                @Override
                public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
                    // 手持流体容器时保留普通排液孔的交互行为
                    if (FluidTransferHelper.interactWithFluidItem(world, pos, player, hand, hit)) {
                        return InteractionResult.SUCCESS;
                    } else if (FluidTransferHelper.interactWithBucket(world, pos, player, hand, hit.getDirection(), state.getValue(FACING).getOpposite())) {
                        return InteractionResult.SUCCESS;
                    } else if (world.getBlockEntity(pos) instanceof ConstrainedDrainBlockEntity drain) {
                        if (!world.isClientSide() && player instanceof ServerPlayer serverPlayer) {
                            // Forge 1.19.2没有openMenu(MenuProvider, Consumer)重载(1.20+才有), vanilla的openMenu不携带extraData,
                            // 客户端IContainerFactory会收到null buf导致NPE, 必须用NetworkHooks.openScreen把方块坐标写进extraData
                            NetworkHooks.openScreen(serverPlayer, new SimpleMenuProvider(
                                    (id, inventory, p) -> new ConstrainedDrainMenu(id, inventory, drain),
                                    Component.translatable("block.cti.constrained_silicated_drain")), pos);
                        }
                        return InteractionResult.SUCCESS;
                    }
                    return InteractionResult.PASS;
                }
            });
    public static final RegistryObject<Block> SILICATED_CHUTE = BLOCK.register("silicated_chute",()->
            new RetexturedOrientableSmelteryBlock(BlockBehaviour.Properties.copy(TinkerSmeltery.scorchedDrain.get()).sound(SoundType.AMETHYST), CtiChuteBlockEntity::new){
                @Override
                public List<ItemStack> getDrops(BlockState p_60537_, LootContext.Builder p_60538_) {
                    return List.of( new ItemStack(this.asItem()));
                }
                @Override
                public void appendHoverText(ItemStack pStack, @Nullable BlockGetter pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
                    pTooltip.add(Component.translatable("tooltip.cti.silicated_brick").withStyle(ChatFormatting.GRAY));
                }
            });
    public static final RegistryObject<Block> SILICATED_VALVE = BLOCK.register("silicated_valve",()->
            new RetexturedOrientableSmelteryBlock(BlockBehaviour.Properties.copy(TinkerSmeltery.scorchedDrain.get()).sound(SoundType.AMETHYST), ValveBlockEntity::new){
                @Override
                public List<ItemStack> getDrops(BlockState p_60537_, LootContext.Builder p_60538_) {
                    return List.of(new ItemStack(this.asItem()));
                }
                @Override
                public void appendHoverText(ItemStack pStack, @Nullable BlockGetter pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
                    pTooltip.add(Component.translatable("tooltip.cti.silicated_brick").withStyle(ChatFormatting.GRAY));
                }

                @Override
                public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
                    return ValveBlockEntity.getTicker(level,type,CtiBlockEntityType.VAULT.get());
                }
            });

    public static final RegistryObject<Block> BATCHED_CASTER_CONTROLLER = BLOCK.register("batched_caster_controller", () ->
            new BatchedCasterControllerBlock(BlockBehaviour.Properties.copy(TinkerSmeltery.scorchedBricks.get()).sound(SoundType.AMETHYST)));
    public static final RegistryObject<Block> SILICATED_ITEM_OUTPUT = BLOCK.register("silicated_item_output", () ->
            new SilicatedItemOutputBlock(BlockBehaviour.Properties.copy(TinkerSmeltery.scorchedDrain.get()).sound(SoundType.AMETHYST)));
    public static final RegistryObject<Block> HEPATIZON_COOLING_UNIT = BLOCK.register("hepatizon_cooling_unit", () ->
            new CoolingUnitBlock(BlockBehaviour.Properties.copy(TinkerSmeltery.scorchedBricks.get()).sound(SoundType.NETHERITE_BLOCK).noOcclusion(), 3.0f));
    public static final RegistryObject<Block> ZIRCONIUM_COOLING_UNIT = BLOCK.register("zirconium_cooling_unit", () ->
            new CoolingUnitBlock(BlockBehaviour.Properties.copy(TinkerSmeltery.scorchedBricks.get()).sound(SoundType.NETHERITE_BLOCK).noOcclusion(), 16.0f));

    public static final RegistryObject<Block> ELECTROLYSER_CATHODE_CONTROLLER = BLOCK.register("electrolyser_cathode_controller", () ->
            new ElectrolyserControllerBlock(BlockBehaviour.Properties.copy(TinkerSmeltery.scorchedBricks.get()).sound(SoundType.AMETHYST).lightLevel(s -> 3), ElectrodeSide.CATHODE) {
                @Override
                public void appendHoverText(ItemStack pStack, @Nullable BlockGetter pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
                    pTooltip.add(Component.translatable("tooltip.cti.electrolyser_cathode_controller").withStyle(ChatFormatting.GRAY));
                }
            });
    public static final RegistryObject<Block> ELECTROLYSER_ANODE_CONTROLLER = BLOCK.register("electrolyser_anode_controller", () ->
            new ElectrolyserControllerBlock(BlockBehaviour.Properties.copy(TinkerSmeltery.scorchedBricks.get()).sound(SoundType.AMETHYST).lightLevel(s -> 3), ElectrodeSide.ANODE) {
                @Override
                public void appendHoverText(ItemStack pStack, @Nullable BlockGetter pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
                    pTooltip.add(Component.translatable("tooltip.cti.electrolyser_anode_controller").withStyle(ChatFormatting.GRAY));
                }
            });
    public static final RegistryObject<Block> SILICATED_ELECTRON_PORT = BLOCK.register("silicated_electron_port", () ->
            new RetexturedOrientableSmelteryBlock(BlockBehaviour.Properties.copy(TinkerSmeltery.scorchedDrain.get()).sound(SoundType.AMETHYST), ElectronPortBlockEntity::new) {
                @Override
                public List<ItemStack> getDrops(BlockState p_60537_, LootContext.Builder p_60538_) {
                    return List.of(new ItemStack(this.asItem()));
                }
                @Override
                public void appendHoverText(ItemStack pStack, @Nullable BlockGetter pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
                    pTooltip.add(Component.translatable("tooltip.cti.silicated_electron_port").withStyle(ChatFormatting.GRAY));
                }
            });
    public static final RegistryObject<Block> SILICATED_ENERGY_STORAGE = BLOCK.register("silicated_energy_storage", () ->
            new SearedBlock(BlockBehaviour.Properties.copy(TinkerSmeltery.scorchedGlass.get()).sound(SoundType.AMETHYST), true) {
                @Override
                public @Nullable BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
                    return new SilicatedEnergyStorageBlockEntity(pPos, pState);
                }
                @Override
                public List<ItemStack> getDrops(BlockState p_60537_, LootContext.Builder p_60538_) {
                    return List.of(new ItemStack(this.asItem()));
                }
                @Override
                public void appendHoverText(ItemStack pStack, @Nullable BlockGetter pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
                    pTooltip.add(Component.translatable("tooltip.cti.silicated_energy_storage").withStyle(ChatFormatting.GRAY));
                }
            });
    public static final RegistryObject<Block> REINFORCED_SILICATED_ENERGY_STORAGE = BLOCK.register("reinforced_silicated_energy_storage", () ->
            new SearedBlock(BlockBehaviour.Properties.copy(TinkerSmeltery.scorchedGlass.get()).sound(SoundType.AMETHYST).lightLevel(s -> 5), true) {
                @Override
                public @Nullable BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
                    return new ReinforcedSilicatedEnergyStorageBlockEntity(pPos, pState);
                }
                @Override
                public List<ItemStack> getDrops(BlockState p_60537_, LootContext.Builder p_60538_) {
                    return List.of(new ItemStack(this.asItem()));
                }
                @Override
                public void appendHoverText(ItemStack pStack, @Nullable BlockGetter pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
                    pTooltip.add(Component.translatable("tooltip.cti.reinforced_silicated_energy_storage").withStyle(ChatFormatting.GRAY));
                }
            });


    public static final RegistryObject<ManaInterfaceBlock> MANA_INTERFACE = BLOCK.register("mana_interface", ManaInterfaceBlock::new);

    public static final RegistryObject<FlowerBlock> REACTIVE_FLOWER = BLOCK.register("reactive_flower", ()->createSpecialFlowerBlock(
            MobEffects.LUCK, 2400, CtiBlockEntityType.REACTIVE_FLOWER::get
    ));
    public static final RegistryObject<FloatingSpecialFlowerBlock> FLOATING_REACTIVE_FLOWER = BLOCK.register("floating_reactive_flower",
            ()->new FloatingSpecialFlowerBlock(FLOATING_PROPS,CtiBlockEntityType.REACTIVE_FLOWER::get){
                @Override
                public List<ItemStack> getDrops(BlockState pState, LootContext.Builder pBuilder) {
                    return List.of(new ItemStack(this.asItem()));
                }
            });

    public static final RegistryObject<CreativeEnergyCell16kBlock> CREATIVE_ENERGY_CELL_16K = BLOCK.register("creative_energy_cell_16k", CreativeEnergyCell16kBlock::new);

    public static final RegistryObject<LiCoBatteryBlock> LI_CO_BATTERY = BLOCK.register("li_co_battery", () ->
            new LiCoBatteryBlock(BlockBehaviour.Properties.of(Material.METAL).sound(SoundType.METAL).destroyTime(2).requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> LI_CO_BATTERY_USED = BLOCK.register("li_co_battery_used", () ->
            new Block(BlockBehaviour.Properties.of(Material.METAL).sound(SoundType.METAL).destroyTime(2).requiresCorrectToolForDrops()) {
                @Override
                public void appendHoverText(ItemStack pStack, @Nullable BlockGetter pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
                    pTooltip.add(Component.translatable("tooltip.cti.li_co_battery_used").withStyle(ChatFormatting.GRAY));
                }
            });





    private static FlowerBlock createSpecialFlowerBlock(
            MobEffect effect, int effectDuration,
            Supplier<BlockEntityType<? extends SpecialFlowerBlockEntity>> beType) {
        return new ForgeSpecialFlowerBlock(
                effect, effectDuration, CtiBlock.FLOWER_PROPS, beType
        ){
            @Override
            public List<ItemStack> getDrops(BlockState pState, LootContext.Builder pBuilder) {
                return List.of(new ItemStack(this.asItem()));
            }
        };
    }
}

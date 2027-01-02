package com.hoshino.cti;

import appeng.api.features.P2PTunnelAttunement;
import cofh.thermal.core.init.TCoreItems;
import com.hoshino.cti.Event.MobEffectEventHandler;
import com.hoshino.cti.Items.AutoBlueprintItem;
import com.hoshino.cti.Modifier.capability.*;
import com.hoshino.cti.Screen.menu.CtiMenu;
import com.hoshino.cti.client.CtiParticleType;
import com.hoshino.cti.netwrok.CtiPacketHandler;
import com.hoshino.cti.recipe.ctiRecipes;
import com.hoshino.cti.register.*;
import com.hoshino.cti.util.BiomeUtil;
import com.hoshino.cti.util.tier.Roxy;
import com.hoshino.cti.world.feature.ctiConfiguredFeature;
import com.hoshino.cti.world.feature.ctiPlacedFeature;
import dev.xkmc.l2library.base.tabs.contents.AttributeEntry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.TierSortingRegistry;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import org.jetbrains.annotations.NotNull;
import slimeknights.tconstruct.library.tools.capability.TinkerDataCapability;
import slimeknights.tconstruct.library.tools.capability.ToolCapabilityProvider;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.CuriosCapability;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.List;

@Mod(Cti.MOD_ID)
@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class Cti {
    public static boolean Mekenabled = ModList.get().isLoaded("mekanism");
    public static final String MOD_ID = "cti";

    public Cti() {
        IEventBus eventBus = FMLJavaModLoadingContext.get().getModEventBus();
        CtiEntity.register(eventBus);
        CtiAttributes.ATTRIBUTES.register(eventBus);
        CtiEffects.EFFECT.register(eventBus);
        CtiItem.ITEMS.register(eventBus);
        CtiModifiers.MODIFIERS.register(eventBus);
        CtiFluid.FLUIDS.register(eventBus);
        CtiBlock.BLOCK.register(eventBus);
        CtiBlock.BLOCK_EXT.register(eventBus);
        CtiBlockEntityType.BLOCK_ENTITIES.register(eventBus);
        CtiInfusetype.INFUSE.register(eventBus);
        CtiItem.ASTRAITEM.init();
        CtiItem.VEHICLES.init();
        CtiEntityTickers.ENTITY_TICKERS.register(eventBus);
        CtiHostilityTrait.register();
        CtiEntity.ENTITY_TYPES.init();
        MinecraftForge.EVENT_BUS.register(new MobEffectEventHandler());
        MinecraftForge.EVENT_BUS.addListener((OnDatapackSyncEvent event) -> ctiRecipes.invalidateCaches());
        CtiPacketHandler.init();
        CtiMenu.MENU_TYPE.register(eventBus);
        CtiPotions.POTIONS.register(eventBus);
        CtiParticleType.PARTICLES.register(eventBus);
        CtiItem.registerPartModels();
        CtiSounds.sound.register(eventBus);
        CtiLootCondition.LOOT_CONDITION_TYPES.register(eventBus);
        //ctiRecipes.register(eventBus);
        ctiConfiguredFeature.CONFIGURED_FEATURES.register(eventBus);
        ctiPlacedFeature.PLACED_FEATURES.register(eventBus);
        CtiRecipeTypes.RECIPE_TYPES.register(eventBus);
        if (Mekenabled) {
            CtiChemical.GAS.register(eventBus);
        }
        eventBus.addListener(this::commonSetup);
        ctiRecipes.register(eventBus);
        CtiBlockEntityType.MekBE.TILE_ENTITY_TYPES.register(eventBus);
        CtiBlockEntityType.MekBlock.MEKANISM_BLOCKS.register(eventBus);
    }

    public static ResourceLocation getResource(String id) {
        return new ResourceLocation("cti", id);
    }

    @SubscribeEvent
    public void commonSetup(FMLCommonSetupEvent event) {
        //环境抗性cap，别忘了在这注册上
        ToolCapabilityProvider.register(ElectricShieldToolCap::new);
        ToolCapabilityProvider.register(ScorchShieldToolCap::new);
        ToolCapabilityProvider.register(FreezeShieldToolCap::new);
        ToolCapabilityProvider.register(PressureShieldToolCap::new);
        ToolCapabilityProvider.register(PressurizableToolCap::new);
        event.enqueueWork(BiomeUtil::init);
        event.enqueueWork(CtiRailgunProjectile::register);
        event.enqueueWork(CtiRitual::init);
        event.enqueueWork(CtiItem::setUp);
        //机械动力土豆加农炮
        CtiPotatocannon.register();
        //powah反应堆冷却剂
        PowahSolid.init();
        CtiSlots.init();
        //药水配方
        CtiBrewing.init();


        TierSortingRegistry.registerTier(Roxy.instance, new ResourceLocation("cti:roxy"), List.of(Tiers.NETHERITE), List.of());

        event.enqueueWork(()-> {
            AttributeEntry.add(CtiAttributes.BURNT_INFLICT, false, 20000);
            AttributeEntry.add(CtiAttributes.BURNT_ATTACK_SPEED, false, 20000);
            AttributeEntry.add(CtiAttributes.MAX_INSATIABLE, false, 30000);
            AttributeEntry.add(CtiAttributes.MAX_RADIANCE, false, 30001);

            P2PTunnelAttunement.registerAttunementTag(CtiItem.ELECTRON_P2P_TUNNEL.get());

            AutoBlueprintItem.registerAutoOnlyCategory("high_efficiency");
        });
    }

    public static <T> TinkerDataCapability.TinkerDataKey<T> createKey(String name) {
        return TinkerDataCapability.TinkerDataKey.of(getResource(name));
    }

    public static String makeDescriptionId(String type, String name) {
        return type + ".cti." + name;
    }
}

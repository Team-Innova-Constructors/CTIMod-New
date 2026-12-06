package com.hoshino.cti.Screen.menu;

import com.hoshino.cti.Cti;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import slimeknights.tconstruct.smeltery.menu.HeatingStructureContainerMenu;

public class CtiMenu {
    public static final DeferredRegister<MenuType<?>> MENU_TYPE = DeferredRegister.create(ForgeRegistries.MENU_TYPES, Cti.MOD_ID);
    public static final RegistryObject<MenuType<AtmosphereExtractorMenu>> ATMOSPHERE_EXT_MENU = MENU_TYPE.register("atmosphere_extractor_menu", () -> IForgeMenuType.create(AtmosphereExtractorMenu::new));
    public static final RegistryObject<MenuType<AtmosphereCondensatorMenu>> ATMOSPHERE_CON_MENU = MENU_TYPE.register("atmosphere_condensator_menu", () -> IForgeMenuType.create(AtmosphereCondensatorMenu::new));
    public static final RegistryObject<MenuType<ReactorNeutronCollectorMenu>> NEUT_COL_MENU = MENU_TYPE.register("reactor_neutron_collector_menu", () -> IForgeMenuType.create(ReactorNeutronCollectorMenu::new));
    public static final RegistryObject<MenuType<HeatingStructureContainerMenu>> REFINERY_MENU = MENU_TYPE.register("refinery_menu", () -> IForgeMenuType.create(HeatingStructureContainerMenu::new));
    public static final RegistryObject<MenuType<SoulForgeMenu>> SOUL_FORGE_MENU = MENU_TYPE.register("soul_forge_menu", () -> IForgeMenuType.create(SoulForgeMenu::new));
    public static final RegistryObject<MenuType<ElectrolyserMenu>> ELECTROLYSER_MENU = MENU_TYPE.register("electrolyser_menu", () -> IForgeMenuType.create(ElectrolyserMenu::new));
    public static final RegistryObject<MenuType<BatchedCasterMenu>> BATCHED_CASTER_MENU = MENU_TYPE.register("batched_caster_menu", () -> IForgeMenuType.create(BatchedCasterMenu::new));
    public static final RegistryObject<MenuType<ConstrainedDrainMenu>> CONSTRAINED_DRAIN_MENU = MENU_TYPE.register("constrained_drain_menu", () -> IForgeMenuType.create(ConstrainedDrainMenu::fromNetwork));

    public static void register(IEventBus eventBus) {
        MENU_TYPE.register(eventBus);
    }
}

package com.bandybus.infwhat.ars.menu;

import com.bandybus.infwhat.ars.InfinityWhatArs;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Menu type registration. */
public final class ModMenus {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.CONTAINERS, InfinityWhatArs.MOD_ID);

    public static final RegistryObject<MenuType<SourceWellMenu>> SOURCE_WELL =
            MENUS.register("source_well", () -> IForgeMenuType.create(SourceWellMenu::new));

    public static final RegistryObject<MenuType<SourceEndpointMenu>> SOURCE_ENDPOINT =
            MENUS.register("source_endpoint", () -> IForgeMenuType.create(SourceEndpointMenu::new));

    public static final RegistryObject<MenuType<BetterRitualBrazierMenu>> BETTER_RITUAL_BRAZIER =
            MENUS.register("better_ritual_brazier",
                    () -> IForgeMenuType.create(BetterRitualBrazierMenu::new));

    public static final RegistryObject<MenuType<ArcaneAcceleratorMenu>> ARCANE_ACCELERATOR =
            MENUS.register("arcane_accelerator",
                    () -> IForgeMenuType.create(ArcaneAcceleratorMenu::new));

    private ModMenus() {
    }

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}

package com.bandybus.infwhat.ars.menu;

import com.bandybus.infwhat.ars.InfinityWhatArs;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Menu type registration. */
public final class ModMenus {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, InfinityWhatArs.MOD_ID);

    public static final DeferredHolder<MenuType<SourceWellMenu>, MenuType<SourceWellMenu>> SOURCE_WELL =
            MENUS.register("source_well", () -> IMenuTypeExtension.create(SourceWellMenu::new));

    public static final DeferredHolder<MenuType<SourceEndpointMenu>, MenuType<SourceEndpointMenu>> SOURCE_ENDPOINT =
            MENUS.register("source_endpoint", () -> IMenuTypeExtension.create(SourceEndpointMenu::new));

    public static final DeferredHolder<MenuType<BetterRitualBrazierMenu>, MenuType<BetterRitualBrazierMenu>> BETTER_RITUAL_BRAZIER =
            MENUS.register("better_ritual_brazier",
                    () -> IMenuTypeExtension.create(BetterRitualBrazierMenu::new));

    public static final DeferredHolder<MenuType<ArcaneAcceleratorMenu>, MenuType<ArcaneAcceleratorMenu>> ARCANE_ACCELERATOR =
            MENUS.register("arcane_accelerator",
                    () -> IMenuTypeExtension.create(ArcaneAcceleratorMenu::new));

    private ModMenus() {
    }

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}

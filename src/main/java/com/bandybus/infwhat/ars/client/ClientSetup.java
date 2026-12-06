package com.bandybus.infwhat.ars.client;

import com.bandybus.infwhat.ars.InfinityWhatArs;
import com.bandybus.infwhat.ars.block.entity.ModBlockEntities;
import com.bandybus.infwhat.ars.block.entity.SourceAnchorTile;
import com.bandybus.infwhat.ars.block.entity.SourceBeaconTile;
import com.bandybus.infwhat.ars.client.SourceEndpointRenderer;
import com.bandybus.infwhat.ars.client.screen.ArcaneAcceleratorScreen;
import com.bandybus.infwhat.ars.client.screen.BetterRitualBrazierScreen;
import com.bandybus.infwhat.ars.client.screen.SourceEndpointScreen;
import com.bandybus.infwhat.ars.client.screen.SourceWellScreen;
import com.bandybus.infwhat.ars.menu.ModMenus;
import net.minecraft.client.gui.screens.MenuScreens;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/** Client-only registrations: the well renderer and its menu screen. */
@EventBusSubscriber(modid = InfinityWhatArs.MOD_ID,
        bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {

    private ClientSetup() {
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.SOURCE_WELL.get(),
                context -> new SourceWellRenderer());
        event.registerBlockEntityRenderer(ModBlockEntities.SOURCE_BEACON.get(),
                context -> new SourceEndpointRenderer<SourceBeaconTile>(context));
        event.registerBlockEntityRenderer(ModBlockEntities.SOURCE_ANCHOR.get(),
                context -> new SourceEndpointRenderer<SourceAnchorTile>(context));
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(ModMenus.SOURCE_WELL.get(), SourceWellScreen::new);
            MenuScreens.register(ModMenus.SOURCE_ENDPOINT.get(), SourceEndpointScreen::new);
            MenuScreens.register(ModMenus.BETTER_RITUAL_BRAZIER.get(), BetterRitualBrazierScreen::new);
            MenuScreens.register(ModMenus.ARCANE_ACCELERATOR.get(), ArcaneAcceleratorScreen::new);
        });
    }
}

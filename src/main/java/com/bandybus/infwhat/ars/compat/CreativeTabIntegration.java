package com.bandybus.infwhat.ars.compat;

import com.bandybus.infwhat.ars.InfinityWhatArs;
import com.bandybus.infwhat.ars.block.ModBlocks;
import com.bandybus.infwhat.ars.item.ModItems;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;

/**
 * Puts the add-on's items into the Infinity What core mod's creative tab instead of registering
 * a separate tab.
 */
@EventBusSubscriber(modid = InfinityWhatArs.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class CreativeTabIntegration {

    private static final String CORE_MOD_ID = "infwhat";

    private CreativeTabIntegration() {
    }

    @SubscribeEvent
    public static void onBuildTab(BuildCreativeModeTabContentsEvent event) {
        if (!CORE_MOD_ID.equals(event.getTabKey().location().getNamespace())) {
            return;
        }
        event.accept(new ItemStack(ModBlocks.SOURCE_WELL.get()),
                CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        event.accept(new ItemStack(ModBlocks.SOURCE_BEACON.get()),
                CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        event.accept(new ItemStack(ModBlocks.SOURCE_ANCHOR.get()),
                CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        event.accept(new ItemStack(ModItems.CHANNEL_LINKER.get()),
                CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        event.accept(new ItemStack(ModItems.OMNISCIENT_SPELLBOOK.get()),
                CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        event.accept(new ItemStack(ModBlocks.BETTER_RITUAL_BRAZIER.get()),
                CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        event.accept(new ItemStack(ModItems.RITUAL_BRAZIER_UPGRADE.get()),
                CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        event.accept(new ItemStack(ModBlocks.ARCANE_ACCELERATOR.get()),
                CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        event.accept(new ItemStack(ModItems.MANA_RING.get()),
                CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        event.accept(new ItemStack(ModItems.FAMILIAR_PACT.get()),
                CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
    }
}

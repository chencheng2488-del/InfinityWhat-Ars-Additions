package com.bandybus.infwhat.ars.item;

import com.bandybus.infwhat.ars.InfinityWhatArs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Item registration for the Ars Nouveau addition. */
public final class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, InfinityWhatArs.MOD_ID);

    public static final DeferredHolder<Item, Item> CHANNEL_LINKER = ITEMS.register("channel_linker",
            () -> new ChannelLinkerItem(new Item.Properties().stacksTo(1)));

    public static final DeferredHolder<Item, Item> OMNISCIENT_SPELLBOOK = ITEMS.register(
            "omniscient_spellbook",
            () -> new OmniscientSpellbookItem(new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.EPIC)));

    public static final DeferredHolder<Item, Item> RITUAL_BRAZIER_UPGRADE = ITEMS.register(
            "ritual_brazier_upgrade",
            () -> new RitualBrazierUpgradeItem(new Item.Properties().rarity(Rarity.UNCOMMON)));

    public static final DeferredHolder<Item, Item> MANA_RING = ITEMS.register(
            "mana_ring",
            () -> new ManaRingItem(new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.RARE)));

    public static final DeferredHolder<Item, Item> FAMILIAR_PACT = ITEMS.register(
            "familiar_pact",
            () -> new FamiliarPactItem(new Item.Properties()
                    .stacksTo(16)
                    .rarity(Rarity.RARE)));

    private ModItems() {
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}

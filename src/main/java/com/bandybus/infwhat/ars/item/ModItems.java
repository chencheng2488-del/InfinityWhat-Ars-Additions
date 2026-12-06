package com.bandybus.infwhat.ars.item;

import com.bandybus.infwhat.ars.InfinityWhatArs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.ForgeRegistries;
import net.neoforged.neoforge.registries.RegistryObject;

/** Item registration for the Ars Nouveau addition. */
public final class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, InfinityWhatArs.MOD_ID);

    public static final RegistryObject<Item> CHANNEL_LINKER = ITEMS.register("channel_linker",
            () -> new ChannelLinkerItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> OMNISCIENT_SPELLBOOK = ITEMS.register(
            "omniscient_spellbook",
            () -> new OmniscientSpellbookItem(new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> RITUAL_BRAZIER_UPGRADE = ITEMS.register(
            "ritual_brazier_upgrade",
            () -> new RitualBrazierUpgradeItem(new Item.Properties().rarity(Rarity.UNCOMMON)));

    public static final RegistryObject<Item> MANA_RING = ITEMS.register(
            "mana_ring",
            () -> new ManaRingItem(new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.RARE)));

    public static final RegistryObject<Item> FAMILIAR_PACT = ITEMS.register(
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

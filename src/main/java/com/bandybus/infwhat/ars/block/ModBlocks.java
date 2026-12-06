package com.bandybus.infwhat.ars.block;

import com.bandybus.infwhat.ars.InfinityWhatArs;
import com.bandybus.infwhat.ars.item.BetterRitualBrazierBlockItem;
import com.bandybus.infwhat.ars.item.ModItems;
import com.bandybus.infwhat.ars.item.SourceEndpointBlockItem;
import com.bandybus.infwhat.ars.item.SourceWellBlockItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Block and block-item registration for the Ars Nouveau addition. */
public final class ModBlocks {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(Registries.BLOCK, InfinityWhatArs.MOD_ID);

    public static final DeferredHolder<Block, Block> SOURCE_WELL = BLOCKS.register("source_well",
            () -> new SourceWellBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(2.5F, 6.0F)
                    .sound(SoundType.STONE)
                    .lightLevel(state -> state.getValue(SourceWellBlock.ENABLED) ? 15 : 6)
                    .noOcclusion()
                    .requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, Block> SOURCE_BEACON = BLOCKS.register("source_beacon",
            () -> new SourceBeaconBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(3.0F, 6.0F)
                    .sound(SoundType.STONE)
                    .lightLevel(state -> state.getValue(AbstractSourceEndpointBlock.ENABLED) ? 10 : 3)
                    .noOcclusion()
                    .requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, Block> SOURCE_ANCHOR = BLOCKS.register("source_anchor",
            () -> new SourceAnchorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(3.0F, 6.0F)
                    .sound(SoundType.STONE)
                    .lightLevel(state -> state.getValue(AbstractSourceEndpointBlock.ENABLED) ? 7 : 2)
                    .noOcclusion()
                    .requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, Block> BETTER_RITUAL_BRAZIER = BLOCKS.register(
            "better_ritual_brazier", BetterRitualBrazierBlock::new);

    public static final DeferredHolder<Block, Block> ARCANE_ACCELERATOR = BLOCKS.register(
            "arcane_accelerator", () -> new ArcaneAcceleratorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(2.5F, 6.0F)
                    .sound(SoundType.STONE)
                    .lightLevel(state -> 7)
                    .requiresCorrectToolForDrops()));

    static {
        ModItems.ITEMS.register("source_well",
                () -> new SourceWellBlockItem(SOURCE_WELL.get(), new Item.Properties()));
        ModItems.ITEMS.register("source_beacon",
                () -> new SourceEndpointBlockItem(SOURCE_BEACON.get(), new Item.Properties(),
                        "tooltip.infwhat_ars.source_beacon"));
        ModItems.ITEMS.register("source_anchor",
                () -> new SourceEndpointBlockItem(SOURCE_ANCHOR.get(), new Item.Properties(),
                        "tooltip.infwhat_ars.source_anchor"));
        ModItems.ITEMS.register("better_ritual_brazier",
                () -> new BetterRitualBrazierBlockItem(BETTER_RITUAL_BRAZIER.get(),
                        new Item.Properties()));
        ModItems.ITEMS.register("arcane_accelerator",
                () -> new BlockItem(ARCANE_ACCELERATOR.get(), new Item.Properties()));
    }

    private ModBlocks() {
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}

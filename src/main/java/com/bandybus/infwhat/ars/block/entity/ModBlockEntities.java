package com.bandybus.infwhat.ars.block.entity;

import com.bandybus.infwhat.ars.InfinityWhatArs;
import com.bandybus.infwhat.ars.block.ModBlocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Block-entity registration for the Ars Nouveau addition. */
public final class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, InfinityWhatArs.MOD_ID);

    public static final DeferredHolder<BlockEntityType<SourceWellTile>, BlockEntityType<SourceWellTile>> SOURCE_WELL =
            BLOCK_ENTITIES.register("source_well", () -> BlockEntityType.Builder.of(
                    SourceWellTile::new, ModBlocks.SOURCE_WELL.get()).build(null));

    public static final DeferredHolder<BlockEntityType<SourceBeaconTile>, BlockEntityType<SourceBeaconTile>> SOURCE_BEACON =
            BLOCK_ENTITIES.register("source_beacon", () -> BlockEntityType.Builder.of(
                    SourceBeaconTile::new, ModBlocks.SOURCE_BEACON.get()).build(null));

    public static final DeferredHolder<BlockEntityType<SourceAnchorTile>, BlockEntityType<SourceAnchorTile>> SOURCE_ANCHOR =
            BLOCK_ENTITIES.register("source_anchor", () -> BlockEntityType.Builder.of(
                    SourceAnchorTile::new, ModBlocks.SOURCE_ANCHOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<BetterRitualBrazierTile>, BlockEntityType<BetterRitualBrazierTile>> BETTER_RITUAL_BRAZIER =
            BLOCK_ENTITIES.register("better_ritual_brazier", () -> BlockEntityType.Builder.of(
                    BetterRitualBrazierTile::new, ModBlocks.BETTER_RITUAL_BRAZIER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<ArcaneAcceleratorTile>, BlockEntityType<ArcaneAcceleratorTile>> ARCANE_ACCELERATOR =
            BLOCK_ENTITIES.register("arcane_accelerator", () -> BlockEntityType.Builder.of(
                    ArcaneAcceleratorTile::new, ModBlocks.ARCANE_ACCELERATOR.get()).build(null));

    private ModBlockEntities() {
    }

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}

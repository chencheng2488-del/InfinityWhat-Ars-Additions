package com.bandybus.infwhat.ars.util;

import com.hollingsworth.arsnouveau.api.source.ISourceTile;
import com.hollingsworth.arsnouveau.common.block.tile.CreativeSourceJarTile;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/** Source containers the anchor may connect to automatically. */
public final class SourceAutoTargets {

    public static boolean isTarget(@Nullable BlockEntity blockEntity) {
        return blockEntity instanceof ISourceTile
                && !(blockEntity instanceof CreativeSourceJarTile);
    }

    private SourceAutoTargets() {
    }
}

package com.bandybus.infwhat.ars.util;

import com.hollingsworth.arsnouveau.api.source.ISourceTile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/** Block-entity lookup for Ars source containers. */
public final class SourceTileHelper {

    @Nullable
    public static ISourceTile find(Level level, BlockPos pos, @Nullable Direction side) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        return blockEntity instanceof ISourceTile tile ? tile : null;
    }

    private SourceTileHelper() {
    }
}

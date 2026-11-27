package com.bandybus.infwhat.ars.device;

import net.minecraft.core.BlockPos;

/**
 * One row of the device GUI's connection list.
 *
 * <p>{@code direction} is relative to the device that owns the list: it either pushes source towards
 * the neighbour ({@link #OUT}), pulls from it ({@link #IN}) or the link works both ways
 * ({@link #PEER}). {@code auto} marks a link created by the range scan instead of the linker.
 */
public record SourceLinkEntry(BlockPos pos, String label, int direction, boolean auto) {

    public static final int OUT = 1;
    public static final int IN = -1;
    public static final int PEER = 0;
}

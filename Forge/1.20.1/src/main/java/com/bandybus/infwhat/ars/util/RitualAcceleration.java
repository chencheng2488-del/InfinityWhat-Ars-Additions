package com.bandybus.infwhat.ars.util;

import com.hollingsworth.arsnouveau.api.ritual.AbstractRitual;
import com.hollingsworth.arsnouveau.api.util.SourceUtil;
import com.hollingsworth.arsnouveau.common.block.ITickable;
import com.hollingsworth.arsnouveau.common.block.tile.BrazierRelayTile;
import com.hollingsworth.arsnouveau.common.block.tile.RitualBrazierTile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

import java.lang.reflect.Field;

/**
 * Shared extra-tick driver for ritual braziers and Ars machines.
 *
 * <p>Several Ars devices gate their work on {@code level.getGameTime() % N}. Calling their tick
 * method twice in the same game tick would do nothing, so the level time is advanced temporarily
 * for the extra steps and restored afterwards. The source cost of rituals is still paid per step;
 * no resource is created.
 */
public final class RitualAcceleration {

    private static final Field LEVEL_GAME_TIME = findGameTimeField();

    private RitualAcceleration() {
    }

    private static Field findGameTimeField() {
        try {
            Field field = ObfuscationReflectionHelper.findField(Level.class, "gameTime");
            field.setAccessible(true);
            return field;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Advances an active ritual by {@code steps}; each step pays its own source cost. */
    public static void advanceRitual(RitualBrazierTile tile, int steps, boolean freeSource) {
        if (steps <= 0 || tile.getLevel() == null || tile.getLevel().isClientSide) {
            return;
        }
        Level level = tile.getLevel();
        long baseTime = level.getGameTime();
        try {
            for (int step = 1; step <= steps; step++) {
                AbstractRitual ritual = tile.ritual;
                if (ritual == null || !ritual.isRunning() || ritual.getContext().isDone) {
                    return;
                }
                setTime(level, baseTime + step);
                if (!paySource(tile, ritual, freeSource)) {
                    return;
                }
                ritual.tryTick(relayOrSelf(tile, level));
            }
        } catch (IllegalAccessException ignored) {
            // Reflection was blocked; the caller may still have advanced progress-based rituals.
        } finally {
            restoreTime(level, baseTime);
        }
    }

    /** Ticks an Ars machine (enchanting apparatus, imbuement chamber) extra times. */
    public static void advanceMachine(BlockEntity blockEntity, int steps) {
        if (steps <= 0 || blockEntity.getLevel() == null || blockEntity.getLevel().isClientSide
                || !(blockEntity instanceof ITickable tickable)) {
            return;
        }
        Level level = blockEntity.getLevel();
        long baseTime = level.getGameTime();
        try {
            for (int step = 1; step <= steps; step++) {
                setTime(level, baseTime + step);
                tickable.tick();
            }
        } catch (IllegalAccessException ignored) {
            // Reflection was blocked; nothing else to do.
        } finally {
            restoreTime(level, baseTime);
        }
    }

    private static boolean paySource(RitualBrazierTile tile, AbstractRitual ritual,
                                     boolean freeSource) {
        if (!ritual.consumesSource() || !ritual.needsSourceNow()) {
            return true;
        }
        if (freeSource) {
            ritual.setNeedsSource(false);
            return true;
        }
        if (SourceUtil.takeSource(tile.getBlockPos(), tile.getLevel(), 6,
                ritual.getSourceCost()) == null) {
            return false;
        }
        ritual.setNeedsSource(false);
        return true;
    }

    private static RitualBrazierTile relayOrSelf(RitualBrazierTile tile, Level level) {
        if (tile.relayPos != null && level.isLoaded(tile.relayPos)
                && level.getBlockEntity(tile.relayPos) instanceof BrazierRelayTile relay) {
            return relay;
        }
        return tile;
    }

    private static void setTime(Level level, long time) throws IllegalAccessException {
        if (LEVEL_GAME_TIME != null) {
            LEVEL_GAME_TIME.setLong(level, time);
        }
    }

    private static void restoreTime(Level level, long time) {
        if (LEVEL_GAME_TIME != null) {
            try {
                LEVEL_GAME_TIME.setLong(level, time);
            } catch (IllegalAccessException ignored) {
                // Nothing left to restore with.
            }
        }
    }
}

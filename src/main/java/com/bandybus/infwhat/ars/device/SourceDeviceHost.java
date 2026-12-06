package com.bandybus.infwhat.ars.device;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

import java.util.List;

/** Implemented by the block entities that expose the device GUI and draw network links. */
public interface SourceDeviceHost {

    SourceDeviceSettings settings();

    /** Called by the settings packets after they mutate {@link #settings()}. */
    default void settingsChanged() {
    }

    boolean isMasterEnabled();

    void setMasterEnabled(boolean enabled);

    /** Builds the current snapshot; called on the server when a client requests it. */
    SourceDeviceState createState(ServerLevel level);

    /** Neighbouring network node positions, synced to the client for the in-world link beams. */
    List<BlockPos> clientLinks();

    /** Nearby source containers that were auto-connected by the scan, synced to the client. */
    List<BlockPos> clientAutoTargets();

    int reachX();

    int reachY();

    int reachZ();

    int offsetX();

    int offsetY();

    int offsetZ();

    boolean showRange();
}

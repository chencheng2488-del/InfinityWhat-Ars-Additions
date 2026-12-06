package com.bandybus.infwhat.ars.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

/**
 * Per-block settings of the Source Well.
 *
 * <p>A value of {@code -1} means "use the configured default"; the GUI always writes absolute
 * values. Reach and offset describe the cube that is scanned for source containers and drawn as the
 * in-world range box.
 */
public final class SourceWellSettings {

    public static final int MAX_REACH = 8;
    public static final int MAX_OFFSET = 8;

    private static final String TAG_RATE = "Rate";
    private static final String TAG_REACH_X = "ReachX";
    private static final String TAG_REACH_Y = "ReachY";
    private static final String TAG_REACH_Z = "ReachZ";
    private static final String TAG_OFFSET_X = "OffsetX";
    private static final String TAG_OFFSET_Y = "OffsetY";
    private static final String TAG_OFFSET_Z = "OffsetZ";
    private static final String TAG_SHOW_RANGE = "ShowRange";

    private int rate = -1;
    private int reachX = -1;
    private int reachY = -1;
    private int reachZ = -1;
    private int offsetX;
    private int offsetY;
    private int offsetZ;
    private boolean showRange = true;

    public int rate() {
        return rate;
    }

    public int effectiveRate(int fallback) {
        return rate < 0 ? fallback : rate;
    }

    public void setRate(int value) {
        this.rate = Math.max(-1, value);
    }

    public int reachX(int fallback) {
        return clampLoadedReach(reachX) < 0 ? fallback : reachX;
    }

    public int reachY(int fallback) {
        return clampLoadedReach(reachY) < 0 ? fallback : reachY;
    }

    public int reachZ(int fallback) {
        return clampLoadedReach(reachZ) < 0 ? fallback : reachZ;
    }

    public int offsetX() {
        return offsetX;
    }

    public int offsetY() {
        return offsetY;
    }

    public int offsetZ() {
        return offsetZ;
    }

    public void setRange(int reachX, int reachY, int reachZ,
                         int offsetX, int offsetY, int offsetZ) {
        this.reachX = clampReach(reachX);
        this.reachY = clampReach(reachY);
        this.reachZ = clampReach(reachZ);
        this.offsetX = clampOffset(offsetX);
        this.offsetY = clampOffset(offsetY);
        this.offsetZ = clampOffset(offsetZ);
    }

    public boolean showRange() {
        return showRange;
    }

    public void setShowRange(boolean value) {
        this.showRange = value;
    }

    public void save(CompoundTag tag) {
        tag.putInt(TAG_RATE, rate);
        tag.putInt(TAG_REACH_X, reachX);
        tag.putInt(TAG_REACH_Y, reachY);
        tag.putInt(TAG_REACH_Z, reachZ);
        tag.putInt(TAG_OFFSET_X, offsetX);
        tag.putInt(TAG_OFFSET_Y, offsetY);
        tag.putInt(TAG_OFFSET_Z, offsetZ);
        tag.putBoolean(TAG_SHOW_RANGE, showRange);
    }

    public void load(CompoundTag tag) {
        rate = tag.contains(TAG_RATE) ? tag.getInt(TAG_RATE) : -1;
        reachX = tag.contains(TAG_REACH_X) ? clampLoadedReach(tag.getInt(TAG_REACH_X)) : -1;
        reachY = tag.contains(TAG_REACH_Y) ? clampLoadedReach(tag.getInt(TAG_REACH_Y)) : -1;
        reachZ = tag.contains(TAG_REACH_Z) ? clampLoadedReach(tag.getInt(TAG_REACH_Z)) : -1;
        offsetX = tag.contains(TAG_OFFSET_X) ? clampOffset(tag.getInt(TAG_OFFSET_X)) : 0;
        offsetY = tag.contains(TAG_OFFSET_Y) ? clampOffset(tag.getInt(TAG_OFFSET_Y)) : 0;
        offsetZ = tag.contains(TAG_OFFSET_Z) ? clampOffset(tag.getInt(TAG_OFFSET_Z)) : 0;
        showRange = !tag.contains(TAG_SHOW_RANGE) || tag.getBoolean(TAG_SHOW_RANGE);
    }

    private static int clampReach(int value) {
        return Math.max(0, Math.min(MAX_REACH, value));
    }

    private static int clampLoadedReach(int value) {
        return value < 0 ? -1 : clampReach(value);
    }

    private static int clampOffset(int value) {
        return Math.max(-MAX_OFFSET, Math.min(MAX_OFFSET, value));
    }
}

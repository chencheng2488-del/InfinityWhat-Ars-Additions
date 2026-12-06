package com.bandybus.infwhat.ars.block.entity;

import com.bandybus.infwhat.ars.config.ArsAdditionConfig;
import com.bandybus.infwhat.ars.util.RitualAcceleration;
import com.hollingsworth.arsnouveau.client.particle.ParticleUtil;
import com.hollingsworth.arsnouveau.common.block.tile.RitualBrazierTile;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Ritual brazier with a configurable speed multiplier.
 *
 * <p>It keeps the vanilla brazier behavior by delegating one step per game tick to
 * {@link RitualBrazierTile#tick()}, then advances the ritual a few more times. Source and item
 * handling stay in the vanilla path so the ritual conservation rules are untouched.
 *
 * <p>Free source clears the ritual's source request before the vanilla step; free items registers a
 * virtual consumed copy and leaves the offered stack untouched. Neither option changes the ritual's
 * output table.
 */
public class BetterRitualBrazierTile extends RitualBrazierTile {

    private static final String TAG_MULTIPLIER = "SpeedMultiplier";
    private static final String TAG_FREE_SOURCE = "FreeSource";
    private static final String TAG_FREE_ITEMS = "FreeItems";
    private static final String TAG_OPERATIONAL = "Operational";

    private int speedMultiplier = 1;
    private boolean freeSource;
    private boolean freeItems;
    private boolean syncedOperational = true;

    public BetterRitualBrazierTile(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public BetterRitualBrazierTile(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BETTER_RITUAL_BRAZIER.get(), pos, state);
    }

    // ---- settings ----

    /** Stored multiplier clamped to the configured hard cap; safe to read on the client. */
    public int storedMultiplier() {
        return Mth.clamp(speedMultiplier, 1, ArsAdditionConfig.betterBrazierMaxMultiplier());
    }

    public boolean storedFreeSource() {
        return freeSource;
    }

    public boolean storedFreeItems() {
        return freeItems;
    }

    public int maxMultiplier() {
        return ArsAdditionConfig.betterBrazierMaxMultiplier();
    }

    public boolean configAllowsFreeSource() {
        return ArsAdditionConfig.betterBrazierAllowFreeSource();
    }

    public boolean configAllowsFreeItems() {
        return ArsAdditionConfig.betterBrazierAllowFreeItems();
    }

    /** Whether the server currently allows the enhanced behavior. */
    public boolean displayEnabled() {
        if (level == null) {
            return ArsAdditionConfig.betterBrazierEnabled();
        }
        if (level.isClientSide) {
            return syncedOperational && ArsAdditionConfig.betterBrazierEnabled();
        }
        return ArsAdditionConfig.betterBrazierCanOperate(level);
    }

    public String ritualName() {
        return ritual == null ? null : ritual.getName();
    }

    public void applySettings(int multiplier, boolean freeSource, boolean freeItems) {
        this.speedMultiplier = Mth.clamp(multiplier, 1, ArsAdditionConfig.betterBrazierMaxMultiplier());
        this.freeSource = freeSource && ArsAdditionConfig.betterBrazierAllowFreeSource();
        this.freeItems = freeItems && ArsAdditionConfig.betterBrazierAllowFreeItems();
        if (level != null) {
            setChanged();
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    private int effectiveMultiplier() {
        if (level == null || !ArsAdditionConfig.betterBrazierCanOperate(level)) {
            return 1;
        }
        return storedMultiplier();
    }

    private boolean effectiveFreeSource() {
        return freeSource && level != null
                && ArsAdditionConfig.betterBrazierAllowFreeSource()
                && ArsAdditionConfig.betterBrazierCanOperate(level);
    }

    private boolean effectiveFreeItems() {
        return freeItems && level != null
                && ArsAdditionConfig.betterBrazierAllowFreeItems()
                && ArsAdditionConfig.betterBrazierCanOperate(level);
    }

    /** Speed factor already applied by this brazier; used by the external accelerator. */
    public int accelerationFactor() {
        return effectiveMultiplier();
    }

    /** Whether this brazier runs rituals without consuming source. */
    public boolean freeSourceActive() {
        return effectiveFreeSource();
    }

    // ---- tick ----

    @Override
    public void tick() {
        if (level == null) {
            return;
        }
        // Clear the request before the vanilla step so free source does not pay for it.
        if (!level.isClientSide && ritual != null && effectiveFreeSource() && ritual.needsSourceNow()) {
            ritual.setNeedsSource(false);
        }
        super.tick();
        if (level.isClientSide || ritual == null || isOff || ritual.getContext().isDone
                || !ritual.isRunning()) {
            return;
        }
        RitualAcceleration.advanceRitual(this, effectiveMultiplier() - 1, effectiveFreeSource());
    }

    @Override
    public boolean tryBurnStack(ItemStack stack) {
        if (effectiveFreeItems() && level != null && !level.isClientSide && ritual != null
                && !ritual.isRunning() && ritual.canConsumeItem(stack)) {
            ritual.onItemConsumed(stack.copy());
            ParticleUtil.spawnPoof((ServerLevel) level, getBlockPos());
            level.playSound(null, getBlockPos(), SoundEvents.FIRECHARGE_USE, SoundSource.NEUTRAL,
                    0.3F, 1.0F);
            return true;
        }
        return super.tryBurnStack(stack);
    }

    // ---- persistence ----

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt(TAG_MULTIPLIER, speedMultiplier);
        tag.putBoolean(TAG_FREE_SOURCE, freeSource);
        tag.putBoolean(TAG_FREE_ITEMS, freeItems);
        tag.putBoolean(TAG_OPERATIONAL, level != null
                && ArsAdditionConfig.betterBrazierCanOperate(level));
    }

    @Override
    public void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        speedMultiplier = Mth.clamp(tag.getInt(TAG_MULTIPLIER), 1,
                ArsAdditionConfig.betterBrazierMaxMultiplier());
        freeSource = tag.getBoolean(TAG_FREE_SOURCE);
        freeItems = tag.getBoolean(TAG_FREE_ITEMS);
        syncedOperational = !tag.contains(TAG_OPERATIONAL) || tag.getBoolean(TAG_OPERATIONAL);
    }
}

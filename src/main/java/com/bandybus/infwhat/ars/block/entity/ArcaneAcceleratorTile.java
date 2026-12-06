package com.bandybus.infwhat.ars.block.entity;

import com.bandybus.infwhat.ars.config.ArsAdditionConfig;
import com.bandybus.infwhat.ars.util.RitualAcceleration;
import com.hollingsworth.arsnouveau.common.block.tile.BrazierRelayTile;
import com.hollingsworth.arsnouveau.common.block.tile.EnchantingApparatusTile;
import com.hollingsworth.arsnouveau.common.block.tile.ImbuementTile;
import com.hollingsworth.arsnouveau.common.block.tile.RitualBrazierTile;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * Accelerates nearby Ars devices: ritual braziers (vanilla and enhanced), enchanting apparatus
 * and imbuement chambers.
 *
 * <p>Only one accelerator in a cluster acts; the one with the lowest block position wins, so
 * overlapping accelerators do not stack. The total speed of a target is capped by
 * {@code arcane_accelerator.maxSpeedMultiplier}.
 */
public class ArcaneAcceleratorTile extends BlockEntity {

    private static final String TAG_MULTIPLIER = "SpeedMultiplier";
    private static final String TAG_ENABLED = "Enabled";
    private static final String TAG_OPERATIONAL = "Operational";
    private static final int SCAN_INTERVAL = 20;

    private final List<BlockPos> targets = new ArrayList<>();
    private int speedMultiplier = 1;
    private boolean enabled = true;
    private boolean syncedOperational = true;
    private boolean leader = true;
    private int scanCooldown;

    public ArcaneAcceleratorTile(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ARCANE_ACCELERATOR.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state,
                                  ArcaneAcceleratorTile tile) {
        if (level.isClientSide) {
            return;
        }
        if (tile.scanCooldown-- <= 0) {
            tile.rescan(level);
            tile.scanCooldown = SCAN_INTERVAL;
        }
        if (!tile.leader || !tile.storedEnabled() || !tile.operational()
                || tile.storedMultiplier() <= 1 || tile.targets.isEmpty()) {
            return;
        }
        for (BlockPos target : tile.targets) {
            tile.accelerate(level, target);
        }
    }

    private void rescan(Level level) {
        targets.clear();
        leader = true;
        int radius = ArsAdditionConfig.arcaneAcceleratorRadius();
        BlockPos origin = getBlockPos();

        for (BlockPos candidate : BlockPos.betweenClosed(
                origin.offset(-radius, -radius, -radius),
                origin.offset(radius, radius, radius))) {
            BlockEntity blockEntity = level.getBlockEntity(candidate);
            if (blockEntity instanceof ArcaneAcceleratorTile other && other != this
                    && other.storedEnabled() && other.storedMultiplier() > 1 && other.operational()
                    && other.getBlockPos().asLong() < origin.asLong()) {
                leader = false;
            }
        }
        for (BlockPos candidate : BlockPos.betweenClosed(
                origin.offset(-radius, -radius, -radius),
                origin.offset(radius, radius, radius))) {
            BlockEntity blockEntity = level.getBlockEntity(candidate);
            if (blockEntity instanceof BrazierRelayTile) {
                continue;
            }
            if (blockEntity instanceof RitualBrazierTile
                    || blockEntity instanceof EnchantingApparatusTile
                    || blockEntity instanceof ImbuementTile) {
                targets.add(candidate.immutable());
            }
        }
    }

    private void accelerate(Level level, BlockPos target) {
        BlockEntity blockEntity = level.getBlockEntity(target);
        int cap = ArsAdditionConfig.arcaneAcceleratorMaxMultiplier();
        int multiplier = Math.min(storedMultiplier(), cap);

        if (blockEntity instanceof BetterRitualBrazierTile better) {
            int own = Math.max(1, better.accelerationFactor());
            int maxAccelerator = Math.max(1, cap / own);
            int effective = Math.min(multiplier, maxAccelerator);
            if (effective > 1) {
                RitualAcceleration.advanceRitual(better, (effective - 1) * own,
                        better.freeSourceActive());
            }
        } else if (blockEntity instanceof BrazierRelayTile) {
            // Relays are driven by their own brazier.
        } else if (blockEntity instanceof RitualBrazierTile brazier) {
            if (brazier.ritual != null && brazier.ritual.isRunning()) {
                RitualAcceleration.advanceRitual(brazier, multiplier - 1, false);
            }
        } else if (blockEntity instanceof EnchantingApparatusTile
                || blockEntity instanceof ImbuementTile) {
            RitualAcceleration.advanceMachine(blockEntity, multiplier - 1);
        }
    }

    private boolean operational() {
        return level != null && ArsAdditionConfig.arcaneAcceleratorCanOperate(level);
    }

    // ---- settings ----

    public int storedMultiplier() {
        return Mth.clamp(speedMultiplier, 1, ArsAdditionConfig.arcaneAcceleratorMaxMultiplier());
    }

    public boolean storedEnabled() {
        return enabled;
    }

    public int maxMultiplier() {
        return ArsAdditionConfig.arcaneAcceleratorMaxMultiplier();
    }

    public boolean displayEnabled() {
        if (level == null) {
            return ArsAdditionConfig.arcaneAcceleratorEnabled();
        }
        if (level.isClientSide) {
            return syncedOperational && ArsAdditionConfig.arcaneAcceleratorEnabled();
        }
        return operational();
    }

    public void applySettings(int multiplier, boolean enabled) {
        this.speedMultiplier = Mth.clamp(multiplier, 1,
                ArsAdditionConfig.arcaneAcceleratorMaxMultiplier());
        this.enabled = enabled;
        scanCooldown = 0;
        if (level != null) {
            setChanged();
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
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
        tag.putBoolean(TAG_ENABLED, enabled);
        tag.putBoolean(TAG_OPERATIONAL, level != null
                && ArsAdditionConfig.arcaneAcceleratorCanOperate(level));
    }

    @Override
    public void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        speedMultiplier = Mth.clamp(tag.getInt(TAG_MULTIPLIER), 1,
                ArsAdditionConfig.arcaneAcceleratorMaxMultiplier());
        enabled = !tag.contains(TAG_ENABLED) || tag.getBoolean(TAG_ENABLED);
        syncedOperational = !tag.contains(TAG_OPERATIONAL) || tag.getBoolean(TAG_OPERATIONAL);
    }
}

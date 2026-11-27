package com.bandybus.infwhat.ars.block.entity;

import com.bandybus.infwhat.ars.config.ArsAdditionConfig;
import com.bandybus.infwhat.ars.device.DeviceRanges;
import com.bandybus.infwhat.ars.device.SourceDeviceState;
import com.bandybus.infwhat.ars.device.SourceNodeKind;
import com.bandybus.infwhat.ars.grid.SourceNetworkData;
import com.bandybus.infwhat.ars.util.SourceAutoTargets;
import com.bandybus.infwhat.ars.util.SourceTileHelper;
import com.hollingsworth.arsnouveau.api.source.ISourceTile;
import com.hollingsworth.arsnouveau.common.block.tile.CreativeSourceJarTile;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * Withdraws source from the network buffer and pushes it into linked containers and into the
 * containers inside its range box.
 *
 * <p>The anchor calculates how much room its targets have before withdrawing, and refunds any
 * amount a target refuses, so a full container cannot silently delete the buffer.
 */
public class SourceAnchorTile extends AbstractSourceEndpointTile {

    private static final int SCAN_INTERVAL = 20;
    private static final int DEFAULT_REACH = 1;

    private int scanCooldown;

    public SourceAnchorTile(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SOURCE_ANCHOR.get(), pos, state);
    }

    @Override
    protected SourceNodeKind kind() {
        return SourceNodeKind.ANCHOR;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state,
                                  SourceAnchorTile anchor) {
        if (!(level instanceof ServerLevel serverLevel)
                || !anchor.canOperate(serverLevel)
                || !anchor.isMasterEnabled()) {
            return;
        }
        SourceNetworkData.get(serverLevel).validateLinks(serverLevel, pos);
        if (anchor.scanCooldown-- <= 0) {
            anchor.scan(serverLevel);
            anchor.scanCooldown = SCAN_INTERVAL;
        }
        anchor.tick(serverLevel);
    }

    private void scan(ServerLevel level) {
        List<BlockPos> candidates = new ArrayList<>();
        for (BlockPos candidate : DeviceRanges.box(worldPosition,
                settings().reachX(DEFAULT_REACH), settings().reachY(DEFAULT_REACH),
                settings().reachZ(DEFAULT_REACH),
                settings().offsetX(), settings().offsetY(), settings().offsetZ())) {
            if (candidate.equals(worldPosition) || !level.hasChunkAt(candidate)
                    || !settings().isTargetEnabled(candidate)) {
                continue;
            }
            BlockEntity blockEntity = level.getBlockEntity(candidate);
            if (!SourceAutoTargets.isTarget(blockEntity)) {
                continue;
            }
            ISourceTile tile = SourceTileHelper.find(level, candidate, null);
            if (tile != null && tile.canAcceptSource()
                    && !(tile instanceof CreativeSourceJarTile)) {
                candidates.add(candidate.immutable());
            }
        }

        SourceNetworkData network = SourceNetworkData.get(level);
        for (BlockPos existing : new ArrayList<>(autoTargets())) {
            if (!candidates.contains(existing)) {
                network.autoDisconnect(level, worldPosition, existing);
            }
        }

        List<BlockPos> linked = new ArrayList<>();
        for (BlockPos candidate : candidates) {
            if (network.hasDirectEdge(level, worldPosition, candidate)) {
                if (network.isAutoEdge(level, worldPosition, candidate)) {
                    linked.add(candidate);
                }
                continue;
            }
            SourceNetworkData.ConnectResult result =
                    network.autoConnect(level, worldPosition, candidate);
            if ((result.result() == SourceNetworkData.Result.OK
                    || result.result() == SourceNetworkData.Result.ALREADY)
                    && network.isAutoEdge(level, worldPosition, candidate)) {
                linked.add(candidate);
            }
        }

        if (!linked.equals(autoTargets())) {
            autoTargets().clear();
            autoTargets().addAll(linked);
            setChanged();
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    private void tick(ServerLevel level) {
        int perTick = effectiveRate();
        if (perTick <= 0) {
            return;
        }
        SourceNetworkData network = SourceNetworkData.get(level);
        List<BlockPos> targets = new ArrayList<>(network.anchorOutputs(level, worldPosition));
        for (BlockPos auto : autoTargets()) {
            if (!targets.contains(auto)) {
                targets.add(auto);
            }
        }
        if (targets.isEmpty()) {
            return;
        }

        List<ResolvedTarget> resolved = new ArrayList<>();
        int totalSpace = 0;
        for (BlockPos targetPos : targets) {
            ISourceTile tile = SourceTileHelper.find(level, targetPos, null);
            if (tile == null || tile instanceof CreativeSourceJarTile
                    || !tile.canAcceptSource()) {
                continue;
            }
            int space = Math.min(tile.getMaxSource() - tile.getSource(), tile.getTransferRate());
            if (space <= 0) {
                continue;
            }
            resolved.add(new ResolvedTarget(tile, space));
            totalSpace += space;
        }
        if (resolved.isEmpty() || totalSpace <= 0) {
            return;
        }

        int wanted = Math.min(perTick, totalSpace);
        int withdrawn = (int) network.withdraw(level, worldPosition, wanted);
        if (withdrawn <= 0) {
            return;
        }

        int remaining = withdrawn;
        int remainingTargets = resolved.size();
        for (ResolvedTarget target : resolved) {
            if (remaining <= 0) {
                break;
            }
            int share = Math.max(1, remaining / Math.max(1, remainingTargets));
            remainingTargets--;
            int amount = Math.min(Math.min(share, target.space()), remaining);
            if (amount <= 0) {
                continue;
            }
            int before = target.tile().getSource();
            target.tile().addSource(amount);
            int accepted = Math.max(0, target.tile().getSource() - before);
            remaining -= accepted;
            if (accepted < amount) {
                network.deposit(level, worldPosition, amount - accepted,
                        ArsAdditionConfig.channelCapacity());
            }
        }
        if (remaining > 0) {
            network.deposit(level, worldPosition, remaining,
                    ArsAdditionConfig.channelCapacity());
        }
    }

    @Override
    public SourceDeviceState createState(ServerLevel level) {
        SourceNetworkData network = SourceNetworkData.get(level);
        return new SourceDeviceState(settings().rate(), effectiveRate(), isMasterEnabled(),
                network.buffer(level, worldPosition), ArsAdditionConfig.channelCapacity(),
                network.networkName(level, worldPosition),
                reachX(), reachY(), reachZ(), offsetX(), offsetY(), offsetZ(), showRange(),
                network.links(level, worldPosition));
    }

    @Override
    public int reachX() {
        return settings().reachX(DEFAULT_REACH);
    }

    @Override
    public int reachY() {
        return settings().reachY(DEFAULT_REACH);
    }

    @Override
    public int reachZ() {
        return settings().reachZ(DEFAULT_REACH);
    }

    @Override
    public int offsetX() {
        return settings().offsetX();
    }

    @Override
    public int offsetY() {
        return settings().offsetY();
    }

    @Override
    public int offsetZ() {
        return settings().offsetZ();
    }

    @Override
    public boolean showRange() {
        return settings().showRange();
    }

    private record ResolvedTarget(ISourceTile tile, int space) {
    }
}

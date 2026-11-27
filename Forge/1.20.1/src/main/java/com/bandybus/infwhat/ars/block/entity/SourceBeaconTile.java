package com.bandybus.infwhat.ars.block.entity;

import com.bandybus.infwhat.ars.config.ArsAdditionConfig;
import com.bandybus.infwhat.ars.device.SourceDeviceState;
import com.bandybus.infwhat.ars.grid.SourceNetworkData;
import com.bandybus.infwhat.ars.util.SourceTileHelper;
import com.hollingsworth.arsnouveau.api.source.ISourceTile;
import com.hollingsworth.arsnouveau.common.block.tile.CreativeSourceJarTile;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * Moves source from linked containers into the network buffer.
 *
 * <p>A beacon never invents source: it only pulls what a linked storage block actually gives, and
 * it stops pulling when the network buffer is full.
 */
public class SourceBeaconTile extends AbstractSourceEndpointTile {

    private static final String TAG_BUFFER = "BufferedSource";
    private static final int BUFFER = 100_000;

    private int bufferedSource;

    public SourceBeaconTile(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SOURCE_BEACON.get(), pos, state);
    }

    @Override
    protected com.bandybus.infwhat.ars.device.SourceNodeKind kind() {
        return com.bandybus.infwhat.ars.device.SourceNodeKind.BEACON;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state,
                                  SourceBeaconTile beacon) {
        if (!(level instanceof ServerLevel serverLevel)
                || !beacon.canOperate(serverLevel)
                || !beacon.isMasterEnabled()) {
            return;
        }
        SourceNetworkData.get(serverLevel).validateLinks(serverLevel, pos);
        beacon.tick(serverLevel);
    }

    private void tick(ServerLevel level) {
        SourceNetworkData network = SourceNetworkData.get(level);
        int capacity = ArsAdditionConfig.channelCapacity();

        if (bufferedSource > 0) {
            int keep = ArsAdditionConfig.applyLoss(bufferedSource);
            int accepted = (int) network.deposit(level, worldPosition, keep, capacity);
            if (accepted >= keep) {
                bufferedSource = 0;
                setChanged();
            } else if (accepted > 0) {
                bufferedSource -= accepted;
                setChanged();
            }
        }
        if (bufferedSource >= BUFFER) {
            return;
        }

        int budget = effectiveRate();
        if (budget <= 0) {
            return;
        }
        List<BlockPos> sources = network.beaconInputs(level, worldPosition);
        if (sources.isEmpty()) {
            return;
        }
        int remaining = sources.size();
        for (BlockPos target : sources) {
            if (budget <= 0 || bufferedSource >= BUFFER) {
                return;
            }
            ISourceTile tile = SourceTileHelper.find(level, target, null);
            if (tile == null || tile instanceof CreativeSourceJarTile) {
                continue;
            }
            int share = Math.max(1, budget / Math.max(1, remaining));
            remaining--;
            int space = BUFFER - bufferedSource;
            int amount = Math.min(Math.min(share, space),
                    Math.min(tile.getSource(), tile.getTransferRate()));
            if (amount <= 0) {
                continue;
            }
            int before = tile.getSource();
            tile.removeSource(amount);
            int removed = Math.min(amount, Math.max(0, before - tile.getSource()));
            if (removed <= 0) {
                continue;
            }
            bufferedSource += removed;
            budget -= removed;
            setChanged();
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

    public int bufferedSource() {
        return bufferedSource;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt(TAG_BUFFER, bufferedSource);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        bufferedSource = Math.max(0, tag.getInt(TAG_BUFFER));
    }
}

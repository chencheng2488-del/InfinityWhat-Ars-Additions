package com.bandybus.infwhat.ars.block.entity;

import com.bandybus.infwhat.ars.config.ArsAdditionConfig;
import com.bandybus.infwhat.ars.device.SourceDeviceState;
import com.bandybus.infwhat.ars.device.SourceNodeKind;
import com.bandybus.infwhat.ars.grid.SourceNetworkData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 魔源锚点：把网络缓冲里的魔源推给相连容器，并按范围自动发现目标。
 *
 * <p><b>搬运与扫描都不在这里。</b>锚点在 Topolib 里声明的是
 * {@code WIRELESS_RX + SOURCE_PUSH + AUTO_SCAN}：引擎每 tick 把缓冲按公平分配推给出边邻居，
 * 并按节点设置里的范围/偏移自动建边（排除表也在引擎里）。
 * 这个方块实体只同步设置、显示状态。</p>
 */
public class SourceAnchorTile extends AbstractSourceEndpointTile {

    private static final int DEFAULT_REACH = 1;

    public SourceAnchorTile(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SOURCE_ANCHOR.get(), pos, state);
    }

    @Override
    public SourceNodeKind kind() {
        return SourceNodeKind.ANCHOR;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state,
                                  SourceAnchorTile anchor) {
        if (level instanceof ServerLevel serverLevel) {
            anchor.syncSettings(serverLevel);
        }
    }

    @Override
    public SourceDeviceState createState(ServerLevel level) {
        SourceNetworkData network = SourceNetworkData.get(level);
        return new SourceDeviceState(settings().rate(), effectiveRate(), isMasterEnabled(),
                network.nodeBuffer(level, worldPosition), ArsAdditionConfig.channelCapacity(),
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
}

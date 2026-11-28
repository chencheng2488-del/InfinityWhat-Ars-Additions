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
 * 魔源信标：把相连容器里的魔源收进网络缓冲。
 *
 * <p><b>搬运不在这里。</b>信标在 Topolib 里声明的是 {@code SINK_PULL + WIRELESS_TX} 规则，
 * 引擎每 tick 按规则从入边邻居抽进网络缓冲。这个方块实体只做两件事：
 * 把 GUI 设置同步给引擎、把引擎算出的缓冲/连接显示出来。</p>
 */
public class SourceBeaconTile extends AbstractSourceEndpointTile {

    public SourceBeaconTile(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SOURCE_BEACON.get(), pos, state);
    }

    @Override
    public SourceNodeKind kind() {
        return SourceNodeKind.BEACON;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state,
                                  SourceBeaconTile beacon) {
        if (level instanceof ServerLevel serverLevel) {
            beacon.syncSettings(serverLevel);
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
}

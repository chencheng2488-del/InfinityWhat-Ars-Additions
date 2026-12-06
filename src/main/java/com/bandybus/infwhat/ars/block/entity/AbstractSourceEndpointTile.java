package com.bandybus.infwhat.ars.block.entity;

import com.bandybus.infwhat.ars.block.AbstractSourceEndpointBlock;
import com.bandybus.infwhat.ars.config.ArsAdditionConfig;
import com.bandybus.infwhat.ars.device.SourceDeviceHost;
import com.bandybus.infwhat.ars.device.SourceDeviceSettings;
import com.bandybus.infwhat.ars.device.SourceNodeKind;
import com.bandybus.infwhat.ars.grid.SourceNetworkData;
import com.bandybus.infwhat.ars.grid.TopolibSetup;
import com.bandybus.topolib.api.NodeSettings;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Shared state for the two wireless endpoints, ported from the Botania add-on's device host.
 *
 * <p>The owner UUID only decides who may open the GUI and use the linker; the network itself is
 * derived from explicit links and range scans.
 */
public abstract class AbstractSourceEndpointTile extends BlockEntity implements SourceDeviceHost {

    private static final String TAG_OWNER = "Owner";
    private static final String TAG_AUTO_TARGETS = "AutoTargets";

    @Nullable
    private UUID owner;
    private final SourceDeviceSettings settings = new SourceDeviceSettings();
    private final List<BlockPos> clientLinks = new ArrayList<>();
    private final List<BlockPos> autoTargets = new ArrayList<>();
    private final Set<BlockPos> syncedExcluded = new HashSet<>();
    private boolean exclusionsInitialized;

    protected AbstractSourceEndpointTile(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public abstract SourceNodeKind kind();

    @Nullable
    public UUID getOwnerId() {
        return owner;
    }

    public void setOwner(@Nullable UUID owner) {
        if (this.owner == null && owner != null) {
            this.owner = owner;
            setChanged();
        }
    }

    public boolean isOwnedBy(UUID playerId) {
        return owner != null && owner.equals(playerId);
    }

    @Override
    public SourceDeviceSettings settings() {
        return settings;
    }

    @Override
    public boolean isMasterEnabled() {
        BlockState state = getBlockState();
        return !state.hasProperty(AbstractSourceEndpointBlock.ENABLED)
                || state.getValue(AbstractSourceEndpointBlock.ENABLED);
    }

    @Override
    public void setMasterEnabled(boolean enabled) {
        BlockState state = getBlockState();
        if (state.hasProperty(AbstractSourceEndpointBlock.ENABLED)
                && level != null
                && state.getValue(AbstractSourceEndpointBlock.ENABLED) != enabled) {
            level.setBlock(worldPosition,
                    state.setValue(AbstractSourceEndpointBlock.ENABLED, enabled), 3);
            // 立刻同步给引擎，不等下一次 tick：关闭要马上生效
            if (level instanceof ServerLevel serverLevel) {
                syncSettings(serverLevel);
            }
        }
    }

    public boolean toggleEnabled() {
        boolean enabled = !isMasterEnabled();
        setMasterEnabled(enabled);
        return enabled;
    }

    @Override
    public List<BlockPos> clientLinks() {
        return clientLinks;
    }

    @Override
    public List<BlockPos> clientAutoTargets() {
        return autoTargets;
    }

    protected List<BlockPos> autoTargets() {
        return autoTargets;
    }

    @Override
    public int reachX() {
        return 0;
    }

    @Override
    public int reachY() {
        return 0;
    }

    @Override
    public int reachZ() {
        return 0;
    }

    @Override
    public int offsetX() {
        return 0;
    }

    @Override
    public int offsetY() {
        return 0;
    }

    @Override
    public int offsetZ() {
        return 0;
    }

    @Override
    public boolean showRange() {
        return false;
    }

    /** Full runtime gate for a wireless endpoint. */
    public boolean canOperate(ServerLevel level) {
        return owner != null
                && ArsAdditionConfig.wirelessEnabled()
                && ArsAdditionConfig.canOperate(level);
    }

    public int effectiveRate() {
        return Math.min(settings.effectiveRate(ArsAdditionConfig.wirelessRate()),
                ArsAdditionConfig.wirelessRate());
    }

    /**
     * 把方块上的设置同步给引擎，并刷新客户端看到的光束/自动目标。
     *
     * <p>这是旧版 tick 里"搬运/扫描"留下的唯一职责：方块仍然持有玩家可编辑的设置，
     * 引擎持有结算与扫描。两者之间只有这一条同步。</p>
     */
    public void syncSettings(ServerLevel level) {
        SourceNetworkData network = SourceNetworkData.get(level);
        network.register(level, worldPosition, kind());
        TopolibSetup.applySettings(level, worldPosition, buildEngineSettings(level));

        if (kind() == SourceNodeKind.ANCHOR) {
            Set<BlockPos> excluded = settings.excludedTargets();
            if (!exclusionsInitialized || !excluded.equals(syncedExcluded)) {
                TopolibSetup.replaceExclusions(level, worldPosition, excluded);
                syncedExcluded.clear();
                syncedExcluded.addAll(excluded);
                exclusionsInitialized = true;
            }
        }
        refreshClientTargets(level);
    }

    /** 由设置包调用：改完立即同步，不用等下一次 tick。 */
    @Override
    public void settingsChanged() {
        if (level instanceof ServerLevel serverLevel) {
            syncSettings(serverLevel);
        }
    }

    private NodeSettings buildEngineSettings(ServerLevel level) {
        int rate = Math.max(0, effectiveRate());
        // 速率 0 在旧实现里是「停止搬运」，而库把 0 当「不限」——所以这里翻成「停用」，
        // 否则玩家把速率调到 0 会变成全速。
        boolean active = isMasterEnabled() && canOperate(level) && effectiveRate() > 0;
        // 严格模型：端点自己的缓冲容量（容器不在端点上，缓冲必须显式给）
        int bufferCapacity = Math.max(1, ArsAdditionConfig.channelCapacity());
        if (kind() == SourceNodeKind.ANCHOR) {
            return new NodeSettings(rate,
                    Math.max(0, reachX()), Math.max(0, reachY()), Math.max(0, reachZ()),
                    offsetX(), offsetY(), offsetZ(), showRange(), active, bufferCapacity);
        }
        return new NodeSettings(rate, 0, 0, 0, 0, 0, 0, false, active, bufferCapacity);
    }

    private void refreshClientTargets(ServerLevel level) {
        SourceNetworkData network = SourceNetworkData.get(level);
        List<BlockPos> links = network.neighborPositions(level, worldPosition);
        List<BlockPos> current = network.autoTargets(level, worldPosition);
        boolean changed = false;
        if (!links.equals(clientLinks)) {
            clientLinks.clear();
            clientLinks.addAll(links);
            changed = true;
        }
        if (!current.equals(autoTargets)) {
            autoTargets.clear();
            autoTargets.addAll(current);
            changed = true;
        }
        if (!changed) {
            return;
        }
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel serverLevel) {
            syncSettings(serverLevel);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        settings.save(tag);
        if (owner != null) {
            tag.putUUID(TAG_OWNER, owner);
        }
        if (level instanceof ServerLevel serverLevel) {
            // 连线与自动目标都是引擎算出来的，方块只负责把它们打包给客户端。
            // 这里用缓存而不是再查引擎：存档路径里访问图/容器容易把保存拖死。
            SourceNetworkData.writeCachedLinks(tag, clientLinks);
        }
        SourceNetworkData.writePositions(tag, TAG_AUTO_TARGETS, autoTargets);
    }

    @Override
    public void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        settings.load(tag);
        owner = tag.hasUUID(TAG_OWNER) ? tag.getUUID(TAG_OWNER) : null;
        clientLinks.clear();
        clientLinks.addAll(SourceNetworkData.readLinks(tag));
        autoTargets.clear();
        autoTargets.addAll(SourceNetworkData.readPositions(tag, TAG_AUTO_TARGETS));
    }

    @Override
    public CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}

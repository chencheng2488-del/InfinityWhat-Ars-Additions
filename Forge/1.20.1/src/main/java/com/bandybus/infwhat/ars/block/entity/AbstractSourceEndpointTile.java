package com.bandybus.infwhat.ars.block.entity;

import com.bandybus.infwhat.ars.block.AbstractSourceEndpointBlock;
import com.bandybus.infwhat.ars.config.ArsAdditionConfig;
import com.bandybus.infwhat.ars.device.SourceDeviceHost;
import com.bandybus.infwhat.ars.device.SourceDeviceSettings;
import com.bandybus.infwhat.ars.device.SourceNodeKind;
import com.bandybus.infwhat.ars.grid.SourceNetworkData;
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
import java.util.List;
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

    protected AbstractSourceEndpointTile(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    protected abstract SourceNodeKind kind();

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

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel serverLevel) {
            SourceNetworkData.get(serverLevel).register(serverLevel, worldPosition, kind());
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        settings.save(tag);
        if (owner != null) {
            tag.putUUID(TAG_OWNER, owner);
        }
        if (level instanceof ServerLevel serverLevel) {
            SourceNetworkData.writeLinks(tag, serverLevel, worldPosition);
        }
        SourceNetworkData.writePositions(tag, TAG_AUTO_TARGETS, autoTargets);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        settings.load(tag);
        owner = tag.hasUUID(TAG_OWNER) ? tag.getUUID(TAG_OWNER) : null;
        clientLinks.clear();
        clientLinks.addAll(SourceNetworkData.readLinks(tag));
        autoTargets.clear();
        autoTargets.addAll(SourceNetworkData.readPositions(tag, TAG_AUTO_TARGETS));
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}

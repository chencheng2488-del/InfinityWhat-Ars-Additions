package com.bandybus.infwhat.ars.network;

import com.bandybus.infwhat.ars.InfinityWhatArs;
import com.bandybus.infwhat.ars.block.entity.AbstractSourceEndpointTile;
import com.bandybus.infwhat.ars.block.entity.ArcaneAcceleratorTile;
import com.bandybus.infwhat.ars.block.entity.BetterRitualBrazierTile;
import com.bandybus.infwhat.ars.block.entity.SourceWellTile;
import com.bandybus.infwhat.ars.client.ClientStateReceiver;
import com.bandybus.infwhat.ars.config.ArsAdditionConfig;
import com.bandybus.infwhat.ars.device.SourceDeviceHost;
import com.bandybus.infwhat.ars.device.SourceDeviceState;
import com.bandybus.infwhat.ars.device.SourceLinkEntry;
import com.bandybus.infwhat.ars.familiar.FamiliarPactColors;
import com.bandybus.infwhat.ars.item.ModItems;
import com.hollingsworth.arsnouveau.api.event.FamiliarSummonEvent;
import com.hollingsworth.arsnouveau.api.familiar.AbstractFamiliarHolder;
import com.hollingsworth.arsnouveau.api.familiar.IFamiliar;
import com.hollingsworth.arsnouveau.common.items.FamiliarScript;
import net.minecraftforge.registries.ForgeRegistries;
import com.hollingsworth.arsnouveau.client.particle.ParticleUtil;
import com.hollingsworth.arsnouveau.common.capability.FamiliarData;
import com.hollingsworth.arsnouveau.common.capability.IPlayerCap;
import com.hollingsworth.arsnouveau.common.entity.familiar.FamiliarEntity;
import com.hollingsworth.arsnouveau.common.network.Networking;
import com.hollingsworth.arsnouveau.common.network.PacketSyncPlayerCap;
import com.hollingsworth.arsnouveau.common.capability.CapabilityRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/** Packets for the Source Well panel and the endpoint device GUI. */
public final class ModNetwork {

    private static final String PROTOCOL = "8";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            Objects.requireNonNull(ResourceLocation.tryBuild(InfinityWhatArs.MOD_ID, "main")),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private ModNetwork() {
    }

    public static void register() {
        int id = 0;
        CHANNEL.messageBuilder(SetSettings.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(SetSettings::encode)
                .decoder(SetSettings::new)
                .consumerMainThread(SetSettings::handle)
                .add();
        CHANNEL.messageBuilder(ToggleEnabled.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ToggleEnabled::encode)
                .decoder(ToggleEnabled::new)
                .consumerMainThread(ToggleEnabled::handle)
                .add();
        CHANNEL.messageBuilder(RequestState.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(RequestState::encode)
                .decoder(RequestState::new)
                .consumerMainThread(RequestState::handle)
                .add();
        CHANNEL.messageBuilder(SetRate.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(SetRate::encode)
                .decoder(SetRate::new)
                .consumerMainThread(SetRate::handle)
                .add();
        CHANNEL.messageBuilder(SetRange.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(SetRange::encode)
                .decoder(SetRange::new)
                .consumerMainThread(SetRange::handle)
                .add();
        CHANNEL.messageBuilder(ClearExcluded.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ClearExcluded::encode)
                .decoder(ClearExcluded::new)
                .consumerMainThread(ClearExcluded::handle)
                .add();
        CHANNEL.messageBuilder(ToggleDevice.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ToggleDevice::encode)
                .decoder(ToggleDevice::new)
                .consumerMainThread(ToggleDevice::handle)
                .add();
        CHANNEL.messageBuilder(StateMessage.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(StateMessage::encode)
                .decoder(StateMessage::new)
                .consumerMainThread(StateMessage::handle)
                .add();
        CHANNEL.messageBuilder(SetBrazierSettings.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(SetBrazierSettings::encode)
                .decoder(SetBrazierSettings::new)
                .consumerMainThread(SetBrazierSettings::handle)
                .add();
        CHANNEL.messageBuilder(SetAcceleratorSettings.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(SetAcceleratorSettings::encode)
                .decoder(SetAcceleratorSettings::new)
                .consumerMainThread(SetAcceleratorSettings::handle)
                .add();
        CHANNEL.messageBuilder(SelectFamiliar.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(SelectFamiliar::encode)
                .decoder(SelectFamiliar::new)
                .consumerMainThread(SelectFamiliar::handle)
                .add();
    }

    private static SourceWellTile wellAt(ServerPlayer player, BlockPos pos) {
        if (player.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) > 64.0D) {
            return null;
        }
        BlockEntity blockEntity = player.getLevel().getBlockEntity(pos);
        return blockEntity instanceof SourceWellTile well ? well : null;
    }

    private static BlockEntity deviceAt(ServerPlayer player, BlockPos pos) {
        if (player.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) > 64.0D) {
            return null;
        }
        BlockEntity blockEntity = player.getLevel().getBlockEntity(pos);
        if (!(blockEntity instanceof SourceDeviceHost)) {
            return null;
        }
        if (blockEntity instanceof AbstractSourceEndpointTile endpoint
                && endpoint.getOwnerId() != null && !endpoint.isOwnedBy(player.getUUID())) {
            return null;
        }
        return blockEntity;
    }

    private static void sendState(ServerPlayer player, BlockPos pos, SourceDeviceHost host) {
        if ((Object) player.getLevel() instanceof ServerLevel level) {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                    new StateMessage(pos, host.createState(level)));
        }
    }

    // ---- Source Well panel ----

    public static final class SetSettings {
        private final BlockPos pos;
        private final int rate;
        private final int reachX;
        private final int reachY;
        private final int reachZ;
        private final int offsetX;
        private final int offsetY;
        private final int offsetZ;
        private final boolean showRange;

        public SetSettings(BlockPos pos, int rate, int reachX, int reachY, int reachZ,
                           int offsetX, int offsetY, int offsetZ, boolean showRange) {
            this.pos = pos;
            this.rate = rate;
            this.reachX = reachX;
            this.reachY = reachY;
            this.reachZ = reachZ;
            this.offsetX = offsetX;
            this.offsetY = offsetY;
            this.offsetZ = offsetZ;
            this.showRange = showRange;
        }

        public SetSettings(FriendlyByteBuf buffer) {
            this.pos = buffer.readBlockPos();
            this.rate = buffer.readVarInt();
            this.reachX = buffer.readVarInt();
            this.reachY = buffer.readVarInt();
            this.reachZ = buffer.readVarInt();
            this.offsetX = buffer.readVarInt();
            this.offsetY = buffer.readVarInt();
            this.offsetZ = buffer.readVarInt();
            this.showRange = buffer.readBoolean();
        }

        public void encode(FriendlyByteBuf buffer) {
            buffer.writeBlockPos(pos);
            buffer.writeVarInt(rate);
            buffer.writeVarInt(reachX);
            buffer.writeVarInt(reachY);
            buffer.writeVarInt(reachZ);
            buffer.writeVarInt(offsetX);
            buffer.writeVarInt(offsetY);
            buffer.writeVarInt(offsetZ);
            buffer.writeBoolean(showRange);
        }

        public static void handle(SetSettings message, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            ServerPlayer player = context.getSender();
            if (player != null) {
                SourceWellTile well = wellAt(player, message.pos);
                if (well != null) {
                    well.applySettings(message.rate, message.reachX, message.reachY, message.reachZ,
                            message.offsetX, message.offsetY, message.offsetZ, message.showRange);
                    player.getLevel().sendBlockUpdated(message.pos, well.getBlockState(),
                            well.getBlockState(), 3);
                }
            }
            context.setPacketHandled(true);
        }
    }

    public static final class ToggleEnabled {
        private final BlockPos pos;

        public ToggleEnabled(BlockPos pos) {
            this.pos = pos;
        }

        public ToggleEnabled(FriendlyByteBuf buffer) {
            this.pos = buffer.readBlockPos();
        }

        public void encode(FriendlyByteBuf buffer) {
            buffer.writeBlockPos(pos);
        }

        public static void handle(ToggleEnabled message, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            ServerPlayer player = context.getSender();
            if (player != null) {
                SourceWellTile well = wellAt(player, message.pos);
                if (well != null) {
                    well.toggleEnabled();
                    player.getLevel().sendBlockUpdated(message.pos, well.getBlockState(),
                            well.getBlockState(), 3);
                }
            }
            context.setPacketHandled(true);
        }
    }

    // ---- Endpoint panel ----

    public static final class RequestState {
        private final BlockPos pos;

        public RequestState(BlockPos pos) {
            this.pos = pos;
        }

        public RequestState(FriendlyByteBuf buffer) {
            this.pos = buffer.readBlockPos();
        }

        public void encode(FriendlyByteBuf buffer) {
            buffer.writeBlockPos(pos);
        }

        public static void handle(RequestState message, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            ServerPlayer player = context.getSender();
            if (player != null) {
                BlockEntity blockEntity = deviceAt(player, message.pos);
                if (blockEntity instanceof SourceDeviceHost host) {
                    sendState(player, message.pos, host);
                }
            }
            context.setPacketHandled(true);
        }
    }

    public static final class SetRate {
        private final BlockPos pos;
        private final int rate;

        public SetRate(BlockPos pos, int rate) {
            this.pos = pos;
            this.rate = rate;
        }

        public SetRate(FriendlyByteBuf buffer) {
            this.pos = buffer.readBlockPos();
            this.rate = buffer.readVarInt();
        }

        public void encode(FriendlyByteBuf buffer) {
            buffer.writeBlockPos(pos);
            buffer.writeVarInt(rate);
        }

        public static void handle(SetRate message, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            ServerPlayer player = context.getSender();
            if (player != null) {
                BlockEntity blockEntity = deviceAt(player, message.pos);
                if (blockEntity instanceof SourceDeviceHost host) {
                    host.settings().setRate(Math.max(0, message.rate));
                    blockEntity.setChanged();
                    host.settingsChanged();
                    sendState(player, message.pos, host);
                }
            }
            context.setPacketHandled(true);
        }
    }

    public static final class SetRange {
        private final BlockPos pos;
        private final int reachX;
        private final int reachY;
        private final int reachZ;
        private final int offsetX;
        private final int offsetY;
        private final int offsetZ;
        private final boolean showRange;

        public SetRange(BlockPos pos, int reachX, int reachY, int reachZ,
                        int offsetX, int offsetY, int offsetZ, boolean showRange) {
            this.pos = pos;
            this.reachX = reachX;
            this.reachY = reachY;
            this.reachZ = reachZ;
            this.offsetX = offsetX;
            this.offsetY = offsetY;
            this.offsetZ = offsetZ;
            this.showRange = showRange;
        }

        public SetRange(FriendlyByteBuf buffer) {
            this.pos = buffer.readBlockPos();
            this.reachX = buffer.readVarInt();
            this.reachY = buffer.readVarInt();
            this.reachZ = buffer.readVarInt();
            this.offsetX = buffer.readVarInt();
            this.offsetY = buffer.readVarInt();
            this.offsetZ = buffer.readVarInt();
            this.showRange = buffer.readBoolean();
        }

        public void encode(FriendlyByteBuf buffer) {
            buffer.writeBlockPos(pos);
            buffer.writeVarInt(reachX);
            buffer.writeVarInt(reachY);
            buffer.writeVarInt(reachZ);
            buffer.writeVarInt(offsetX);
            buffer.writeVarInt(offsetY);
            buffer.writeVarInt(offsetZ);
            buffer.writeBoolean(showRange);
        }

        public static void handle(SetRange message, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            ServerPlayer player = context.getSender();
            if (player != null) {
                BlockEntity blockEntity = deviceAt(player, message.pos);
                if (blockEntity instanceof SourceDeviceHost host) {
                    host.settings().setRange(message.reachX, message.reachY, message.reachZ,
                            message.offsetX, message.offsetY, message.offsetZ);
                    host.settings().setShowRange(message.showRange);
                    blockEntity.setChanged();
                    host.settingsChanged();
                    player.getLevel().sendBlockUpdated(message.pos, blockEntity.getBlockState(),
                            blockEntity.getBlockState(), 3);
                    sendState(player, message.pos, host);
                }
            }
            context.setPacketHandled(true);
        }
    }

    public static final class ClearExcluded {
        private final BlockPos pos;

        public ClearExcluded(BlockPos pos) {
            this.pos = pos;
        }

        public ClearExcluded(FriendlyByteBuf buffer) {
            this.pos = buffer.readBlockPos();
        }

        public void encode(FriendlyByteBuf buffer) {
            buffer.writeBlockPos(pos);
        }

        public static void handle(ClearExcluded message, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            ServerPlayer player = context.getSender();
            if (player != null) {
                BlockEntity blockEntity = deviceAt(player, message.pos);
                if (blockEntity instanceof SourceDeviceHost host) {
                    host.settings().clearExcluded();
                    blockEntity.setChanged();
                    host.settingsChanged();
                    sendState(player, message.pos, host);
                }
            }
            context.setPacketHandled(true);
        }
    }

    public static final class ToggleDevice {
        private final BlockPos pos;

        public ToggleDevice(BlockPos pos) {
            this.pos = pos;
        }

        public ToggleDevice(FriendlyByteBuf buffer) {
            this.pos = buffer.readBlockPos();
        }

        public void encode(FriendlyByteBuf buffer) {
            buffer.writeBlockPos(pos);
        }

        public static void handle(ToggleDevice message, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            ServerPlayer player = context.getSender();
            if (player != null) {
                BlockEntity blockEntity = deviceAt(player, message.pos);
                if (blockEntity instanceof SourceDeviceHost host) {
                    host.setMasterEnabled(!host.isMasterEnabled());
                    blockEntity.setChanged();
                    sendState(player, message.pos, host);
                }
            }
            context.setPacketHandled(true);
        }
    }

    public static final class StateMessage {
        private final BlockPos pos;
        private final SourceDeviceState state;

        public StateMessage(BlockPos pos, SourceDeviceState state) {
            this.pos = pos;
            this.state = state;
        }

        public StateMessage(FriendlyByteBuf buffer) {
            this.pos = buffer.readBlockPos();
            int rate = buffer.readVarInt();
            int effectiveRate = buffer.readVarInt();
            boolean enabled = buffer.readBoolean();
            long bufferSource = buffer.readVarLong();
            long bufferMax = buffer.readVarLong();
            String networkName = buffer.readUtf(32);
            int reachX = buffer.readVarInt();
            int reachY = buffer.readVarInt();
            int reachZ = buffer.readVarInt();
            int offsetX = buffer.readVarInt();
            int offsetY = buffer.readVarInt();
            int offsetZ = buffer.readVarInt();
            boolean showRange = buffer.readBoolean();
            int count = buffer.readVarInt();
            List<SourceLinkEntry> links = new ArrayList<>(count);
            for (int index = 0; index < count; index++) {
                BlockPos linkPos = buffer.readBlockPos();
                String label = buffer.readUtf(64);
                int direction = buffer.readByte();
                boolean auto = buffer.readBoolean();
                links.add(new SourceLinkEntry(linkPos, label, direction, auto));
            }
            this.state = new SourceDeviceState(rate, effectiveRate, enabled, bufferSource,
                    bufferMax, networkName, reachX, reachY, reachZ, offsetX, offsetY, offsetZ,
                    showRange, links);
        }

        public void encode(FriendlyByteBuf buffer) {
            buffer.writeBlockPos(pos);
            buffer.writeVarInt(state.rate());
            buffer.writeVarInt(state.effectiveRate());
            buffer.writeBoolean(state.enabled());
            buffer.writeVarLong(state.buffer());
            buffer.writeVarLong(state.bufferMax());
            buffer.writeUtf(clamp(state.networkName(), 32), 32);
            buffer.writeVarInt(state.reachX());
            buffer.writeVarInt(state.reachY());
            buffer.writeVarInt(state.reachZ());
            buffer.writeVarInt(state.offsetX());
            buffer.writeVarInt(state.offsetY());
            buffer.writeVarInt(state.offsetZ());
            buffer.writeBoolean(state.showRange());
            buffer.writeVarInt(state.links().size());
            for (SourceLinkEntry entry : state.links()) {
                buffer.writeBlockPos(entry.pos());
                buffer.writeUtf(clamp(entry.label(), 64), 64);
                buffer.writeByte(entry.direction());
                buffer.writeBoolean(entry.auto());
            }
        }

        private static String clamp(@Nullable String text, int maxLength) {
            if (text == null) {
                return "";
            }
            return text.length() <= maxLength ? text : text.substring(0, maxLength);
        }

        public static void handle(StateMessage message, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ClientStateReceiver.receive(message.pos, message.state));
            context.setPacketHandled(true);
        }
    }

    public static final class SetBrazierSettings {
        private final BlockPos pos;
        private final int multiplier;
        private final boolean freeSource;
        private final boolean freeItems;

        public SetBrazierSettings(BlockPos pos, int multiplier, boolean freeSource,
                                  boolean freeItems) {
            this.pos = pos;
            this.multiplier = multiplier;
            this.freeSource = freeSource;
            this.freeItems = freeItems;
        }

        public SetBrazierSettings(FriendlyByteBuf buffer) {
            this.pos = buffer.readBlockPos();
            this.multiplier = buffer.readVarInt();
            this.freeSource = buffer.readBoolean();
            this.freeItems = buffer.readBoolean();
        }

        public void encode(FriendlyByteBuf buffer) {
            buffer.writeBlockPos(pos);
            buffer.writeVarInt(multiplier);
            buffer.writeBoolean(freeSource);
            buffer.writeBoolean(freeItems);
        }

        public static void handle(SetBrazierSettings message, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            ServerPlayer player = context.getSender();
            if (player != null
                    && player.distanceToSqr(message.pos.getX() + 0.5D, message.pos.getY() + 0.5D,
                    message.pos.getZ() + 0.5D) <= 64.0D
                    && player.getLevel().getBlockEntity(message.pos) instanceof BetterRitualBrazierTile tile) {
                tile.applySettings(message.multiplier, message.freeSource, message.freeItems);
            }
            context.setPacketHandled(true);
        }
    }

    public static final class SetAcceleratorSettings {
        private final BlockPos pos;
        private final int multiplier;
        private final boolean enabled;

        public SetAcceleratorSettings(BlockPos pos, int multiplier, boolean enabled) {
            this.pos = pos;
            this.multiplier = multiplier;
            this.enabled = enabled;
        }

        public SetAcceleratorSettings(FriendlyByteBuf buffer) {
            this.pos = buffer.readBlockPos();
            this.multiplier = buffer.readVarInt();
            this.enabled = buffer.readBoolean();
        }

        public void encode(FriendlyByteBuf buffer) {
            buffer.writeBlockPos(pos);
            buffer.writeVarInt(multiplier);
            buffer.writeBoolean(enabled);
        }

        public static void handle(SetAcceleratorSettings message,
                                  Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            ServerPlayer player = context.getSender();
            if (player != null
                    && player.distanceToSqr(message.pos.getX() + 0.5D, message.pos.getY() + 0.5D,
                    message.pos.getZ() + 0.5D) <= 64.0D
                    && player.getLevel().getBlockEntity(message.pos) instanceof ArcaneAcceleratorTile tile) {
                tile.applySettings(message.multiplier, message.enabled);
            }
            context.setPacketHandled(true);
        }
    }

    public static final class SelectFamiliar {
        private final ResourceLocation familiarId;
        private final String color;

        public SelectFamiliar(ResourceLocation familiarId, @Nullable String color) {
            this.familiarId = familiarId;
            this.color = color == null ? "" : color;
        }

        public SelectFamiliar(FriendlyByteBuf buffer) {
            this.familiarId = buffer.readResourceLocation();
            this.color = buffer.readUtf(32);
        }

        public void encode(FriendlyByteBuf buffer) {
            buffer.writeResourceLocation(familiarId);
            buffer.writeUtf(color, 32);
        }

        public static void handle(SelectFamiliar message, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            ServerPlayer player = context.getSender();
            if (player == null) {
                context.setPacketHandled(true);
                return;
            }
            if (!ArsAdditionConfig.familiarPactEnabled()) {
                player.displayClientMessage(
                        new net.minecraft.network.chat.TranslatableComponent("message.infwhat_ars.familiar_pact.disabled"), true);
                context.setPacketHandled(true);
                return;
            }
            AbstractFamiliarHolder holder = ForgeRegistries.ITEMS.getValues().stream()
                    .filter(item -> item instanceof FamiliarScript)
                    .map(item -> (AbstractFamiliarHolder) ((FamiliarScript) item).familiar)
                    .filter(candidate -> candidate != null
                            && candidate.getRegistryName().toString().equals(message.familiarId))
                    .findFirst().orElse(null);
            if (holder == null || !ArsAdditionConfig.familiarPactAllowed(message.familiarId)
                    || !FamiliarPactColors.allows(message.familiarId, message.color)) {
                player.displayClientMessage(
                        new net.minecraft.network.chat.TranslatableComponent("message.infwhat_ars.familiar_pact.invalid"), true);
                context.setPacketHandled(true);
                return;
            }
            InteractionHand hand = findPactHand(player);
            if (hand == null) {
                context.setPacketHandled(true);
                return;
            }
            IPlayerCap cap = CapabilityRegistry.getPlayerDataCap(player).orElse(null);
            if (cap == null) {
                context.setPacketHandled(true);
                return;
            }

            // Unlock first when needed; then summon the newly-created familiar data.
            if (!cap.ownsFamiliar(holder) && !cap.unlockFamiliar(holder)) {
                player.displayClientMessage(
                        new net.minecraft.network.chat.TranslatableComponent("message.infwhat_ars.familiar_pact.invalid"), true);
                context.setPacketHandled(true);
                return;
            }
            FamiliarData data = cap.getFamiliarData(message.familiarId);
            if (data == null) {
                player.displayClientMessage(
                        new net.minecraft.network.chat.TranslatableComponent("message.infwhat_ars.familiar_pact.invalid"), true);
                context.setPacketHandled(true);
                return;
            }

            ServerLevel level = (ServerLevel) player.getLevel();
            IFamiliar familiar = data.getEntity(level);
            Entity entity = familiar.getThisEntity();
            if (!message.color.isEmpty() && entity instanceof FamiliarEntity familiarEntity) {
                familiarEntity.setColor(message.color);
            }
            familiar.setOwnerID(player.getUUID());
            entity.setPos(player.getX(), player.getY(), player.getZ());

            FamiliarSummonEvent summonEvent = new FamiliarSummonEvent(entity, player);
            MinecraftForge.EVENT_BUS.post(summonEvent);
            if (summonEvent.isCanceled()) {
                player.displayClientMessage(
                        new net.minecraft.network.chat.TranslatableComponent("message.infwhat_ars.familiar_pact.summon_failed"), true);
                context.setPacketHandled(true);
                return;
            }

            level.addFreshEntity(entity);
            ParticleUtil.spawnPoof(level, entity.blockPosition());
            cap.setLastSummonedFamiliar(message.familiarId);
            Networking.INSTANCE.send(
                    PacketDistributor.PLAYER.with(() -> player),
                    new PacketSyncPlayerCap(cap.serializeNBT()));

            if (ArsAdditionConfig.consumeFamiliarPact() && !player.getAbilities().instabuild) {
                ItemStack stack = player.getItemInHand(hand);
                stack.shrink(1);
            }
            player.displayClientMessage(
                    new net.minecraft.network.chat.TranslatableComponent("message.infwhat_ars.familiar_pact.summoned",
                            holder.getLangName()), true);
            context.setPacketHandled(true);
        }

        private static @Nullable InteractionHand findPactHand(ServerPlayer player) {
            if (player.getMainHandItem().is(ModItems.FAMILIAR_PACT.get())) {
                return InteractionHand.MAIN_HAND;
            }
            if (player.getOffhandItem().is(ModItems.FAMILIAR_PACT.get())) {
                return InteractionHand.OFF_HAND;
            }
            return null;
        }
    }
}

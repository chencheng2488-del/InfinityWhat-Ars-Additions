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
import com.hollingsworth.arsnouveau.api.registry.FamiliarRegistry;
import com.hollingsworth.arsnouveau.client.particle.ParticleUtil;
import com.hollingsworth.arsnouveau.common.capability.FamiliarData;
import com.hollingsworth.arsnouveau.common.capability.IPlayerCap;
import com.hollingsworth.arsnouveau.common.entity.familiar.FamiliarEntity;
import com.hollingsworth.arsnouveau.common.network.Networking;
import com.hollingsworth.arsnouveau.common.network.PacketSyncPlayerCap;
import com.hollingsworth.arsnouveau.setup.registry.CapabilityRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.fml.loading.FMLEnvironment;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/** Packets for the Source Well panel and the endpoint device GUI. */
public final class ModNetwork {

    private static final String PROTOCOL = "8";

    public static final CustomPacketPayload.Type<LegacyPayload> PAYLOAD_TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(
                    InfinityWhatArs.MOD_ID, "legacy"));

    public static final StreamCodec<RegistryFriendlyByteBuf, LegacyPayload> PAYLOAD_CODEC =
            StreamCodec.of((buffer, payload) -> {
                buffer.writeVarInt(payload.id());
                buffer.writeByteArray(payload.data());
            }, buffer -> new LegacyPayload(buffer.readVarInt(), buffer.readByteArray()));

    private ModNetwork() {
    }

    public static void register(IEventBus modBus) {
        modBus.addListener(ModNetwork::onRegisterPayloads);
    }

    private static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL);
        registrar.playBidirectional(PAYLOAD_TYPE, PAYLOAD_CODEC, ModNetwork::handlePayload);
    }

    private static void handlePayload(LegacyPayload payload, IPayloadContext context) {
        Object message = decode(payload.id(), payload.data());
        ServerPlayer sender = context.player() instanceof ServerPlayer serverPlayer
                ? serverPlayer : null;
        LegacyContext legacy = new LegacyContext(sender);
        context.enqueueWork(() -> dispatch(message, legacy));
    }

    private static void dispatch(Object message, LegacyContext context) {
        if (message instanceof SetSettings value) {
            SetSettings.handle(value, () -> context);
        } else if (message instanceof ToggleEnabled value) {
            ToggleEnabled.handle(value, () -> context);
        } else if (message instanceof RequestState value) {
            RequestState.handle(value, () -> context);
        } else if (message instanceof SetRate value) {
            SetRate.handle(value, () -> context);
        } else if (message instanceof SetRange value) {
            SetRange.handle(value, () -> context);
        } else if (message instanceof ClearExcluded value) {
            ClearExcluded.handle(value, () -> context);
        } else if (message instanceof ToggleDevice value) {
            ToggleDevice.handle(value, () -> context);
        } else if (message instanceof StateMessage value) {
            StateMessage.handle(value, () -> context);
        } else if (message instanceof SetBrazierSettings value) {
            SetBrazierSettings.handle(value, () -> context);
        } else if (message instanceof SetAcceleratorSettings value) {
            SetAcceleratorSettings.handle(value, () -> context);
        } else if (message instanceof SelectFamiliar value) {
            SelectFamiliar.handle(value, () -> context);
        }
    }

    public static void sendToServer(Object message) {
        PacketDistributor.sendToServer(new LegacyPayload(idOf(message), encodeBytes(message)));
    }

    public static void sendToPlayer(ServerPlayer player, Object message) {
        PacketDistributor.sendToPlayer(player,
                new LegacyPayload(idOf(message), encodeBytes(message)));
    }

    private static int idOf(Object message) {
        if (message instanceof SetSettings) return 0;
        if (message instanceof ToggleEnabled) return 1;
        if (message instanceof RequestState) return 2;
        if (message instanceof SetRate) return 3;
        if (message instanceof SetRange) return 4;
        if (message instanceof ClearExcluded) return 5;
        if (message instanceof ToggleDevice) return 6;
        if (message instanceof StateMessage) return 7;
        if (message instanceof SetBrazierSettings) return 8;
        if (message instanceof SetAcceleratorSettings) return 9;
        if (message instanceof SelectFamiliar) return 10;
        throw new IllegalArgumentException("Unknown message " + message.getClass());
    }

    private static byte[] encodeBytes(Object message) {
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        if (message instanceof SetSettings value) value.encode(buffer);
        else if (message instanceof ToggleEnabled value) value.encode(buffer);
        else if (message instanceof RequestState value) value.encode(buffer);
        else if (message instanceof SetRate value) value.encode(buffer);
        else if (message instanceof SetRange value) value.encode(buffer);
        else if (message instanceof ClearExcluded value) value.encode(buffer);
        else if (message instanceof ToggleDevice value) value.encode(buffer);
        else if (message instanceof StateMessage value) value.encode(buffer);
        else if (message instanceof SetBrazierSettings value) value.encode(buffer);
        else if (message instanceof SetAcceleratorSettings value) value.encode(buffer);
        else if (message instanceof SelectFamiliar value) value.encode(buffer);
        byte[] data = new byte[buffer.readableBytes()];
        buffer.readBytes(data);
        return data;
    }

    private static Object decode(int id, byte[] data) {
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.wrappedBuffer(data));
        return switch (id) {
            case 0 -> new SetSettings(buffer);
            case 1 -> new ToggleEnabled(buffer);
            case 2 -> new RequestState(buffer);
            case 3 -> new SetRate(buffer);
            case 4 -> new SetRange(buffer);
            case 5 -> new ClearExcluded(buffer);
            case 6 -> new ToggleDevice(buffer);
            case 7 -> new StateMessage(buffer);
            case 8 -> new SetBrazierSettings(buffer);
            case 9 -> new SetAcceleratorSettings(buffer);
            case 10 -> new SelectFamiliar(buffer);
            default -> throw new IllegalArgumentException("Unknown message id " + id);
        };
    }

    public record LegacyPayload(int id, byte[] data) implements CustomPacketPayload {
        @Override
        public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
            return PAYLOAD_TYPE;
        }
    }

    public static final class LegacyContext {
        private final ServerPlayer sender;

        private LegacyContext(ServerPlayer sender) {
            this.sender = sender;
        }

        public ServerPlayer getSender() {
            return sender;
        }

        public void setPacketHandled(boolean handled) {
            // 1.21 payload handlers do not need this flag.
        }
    }
    private static SourceWellTile wellAt(ServerPlayer player, BlockPos pos) {
        if (player.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) > 64.0D) {
            return null;
        }
        BlockEntity blockEntity = player.level().getBlockEntity(pos);
        return blockEntity instanceof SourceWellTile well ? well : null;
    }

    private static BlockEntity deviceAt(ServerPlayer player, BlockPos pos) {
        if (player.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) > 64.0D) {
            return null;
        }
        BlockEntity blockEntity = player.level().getBlockEntity(pos);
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
        if (player.level() instanceof ServerLevel level) {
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

        public static void handle(SetSettings message, Supplier<LegacyContext> supplier) {
            LegacyContext context = supplier.get();
            ServerPlayer player = context.getSender();
            if (player != null) {
                SourceWellTile well = wellAt(player, message.pos);
                if (well != null) {
                    well.applySettings(message.rate, message.reachX, message.reachY, message.reachZ,
                            message.offsetX, message.offsetY, message.offsetZ, message.showRange);
                    player.level().sendBlockUpdated(message.pos, well.getBlockState(),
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

        public static void handle(ToggleEnabled message, Supplier<LegacyContext> supplier) {
            LegacyContext context = supplier.get();
            ServerPlayer player = context.getSender();
            if (player != null) {
                SourceWellTile well = wellAt(player, message.pos);
                if (well != null) {
                    well.toggleEnabled();
                    player.level().sendBlockUpdated(message.pos, well.getBlockState(),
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

        public static void handle(RequestState message, Supplier<LegacyContext> supplier) {
            LegacyContext context = supplier.get();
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

        public static void handle(SetRate message, Supplier<LegacyContext> supplier) {
            LegacyContext context = supplier.get();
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

        public static void handle(SetRange message, Supplier<LegacyContext> supplier) {
            LegacyContext context = supplier.get();
            ServerPlayer player = context.getSender();
            if (player != null) {
                BlockEntity blockEntity = deviceAt(player, message.pos);
                if (blockEntity instanceof SourceDeviceHost host) {
                    host.settings().setRange(message.reachX, message.reachY, message.reachZ,
                            message.offsetX, message.offsetY, message.offsetZ);
                    host.settings().setShowRange(message.showRange);
                    blockEntity.setChanged();
                    host.settingsChanged();
                    player.level().sendBlockUpdated(message.pos, blockEntity.getBlockState(),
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

        public static void handle(ClearExcluded message, Supplier<LegacyContext> supplier) {
            LegacyContext context = supplier.get();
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

        public static void handle(ToggleDevice message, Supplier<LegacyContext> supplier) {
            LegacyContext context = supplier.get();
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

        public static void handle(StateMessage message, Supplier<LegacyContext> supplier) {
            LegacyContext context = supplier.get();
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

        public static void handle(SetBrazierSettings message, Supplier<LegacyContext> supplier) {
            LegacyContext context = supplier.get();
            ServerPlayer player = context.getSender();
            if (player != null
                    && player.distanceToSqr(message.pos.getX() + 0.5D, message.pos.getY() + 0.5D,
                    message.pos.getZ() + 0.5D) <= 64.0D
                    && player.level().getBlockEntity(message.pos) instanceof BetterRitualBrazierTile tile) {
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
                                  Supplier<LegacyContext> supplier) {
            LegacyContext context = supplier.get();
            ServerPlayer player = context.getSender();
            if (player != null
                    && player.distanceToSqr(message.pos.getX() + 0.5D, message.pos.getY() + 0.5D,
                    message.pos.getZ() + 0.5D) <= 64.0D
                    && player.level().getBlockEntity(message.pos) instanceof ArcaneAcceleratorTile tile) {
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

        public static void handle(SelectFamiliar message, Supplier<LegacyContext> supplier) {
            LegacyContext context = supplier.get();
            ServerPlayer player = context.getSender();
            if (player == null) {
                context.setPacketHandled(true);
                return;
            }
            if (!ArsAdditionConfig.familiarPactEnabled()) {
                player.displayClientMessage(
                        Component.translatable("message.infwhat_ars.familiar_pact.disabled"), true);
                context.setPacketHandled(true);
                return;
            }
            AbstractFamiliarHolder holder = FamiliarRegistry.getFamiliarHolderMap().get(message.familiarId);
            if (holder == null || !ArsAdditionConfig.familiarPactAllowed(message.familiarId)
                    || !FamiliarPactColors.allows(message.familiarId, message.color)) {
                player.displayClientMessage(
                        Component.translatable("message.infwhat_ars.familiar_pact.invalid"), true);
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
                        Component.translatable("message.infwhat_ars.familiar_pact.invalid"), true);
                context.setPacketHandled(true);
                return;
            }
            FamiliarData data = cap.getFamiliarData(message.familiarId);
            if (data == null) {
                player.displayClientMessage(
                        Component.translatable("message.infwhat_ars.familiar_pact.invalid"), true);
                context.setPacketHandled(true);
                return;
            }

            ServerLevel level = (ServerLevel) player.level();
            IFamiliar familiar = data.getEntity(level);
            Entity entity = familiar.getThisEntity();
            if (!message.color.isEmpty() && entity instanceof FamiliarEntity familiarEntity) {
                familiarEntity.setColor(message.color);
            }
            familiar.setOwnerID(player.getUUID());
            entity.setPos(player.getX(), player.getY(), player.getZ());

            FamiliarSummonEvent summonEvent = new FamiliarSummonEvent(entity, player);
            NeoForge.EVENT_BUS.post(summonEvent);
            if (summonEvent.isCanceled()) {
                player.displayClientMessage(
                        Component.translatable("message.infwhat_ars.familiar_pact.summon_failed"), true);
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
                    Component.translatable("message.infwhat_ars.familiar_pact.summoned",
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

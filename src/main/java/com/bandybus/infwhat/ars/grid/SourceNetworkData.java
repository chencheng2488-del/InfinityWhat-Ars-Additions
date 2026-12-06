package com.bandybus.infwhat.ars.grid;

import com.bandybus.infwhat.ars.device.SourceLinkEntry;
import com.bandybus.infwhat.ars.device.SourceNodeKind;
import com.bandybus.topolib.api.NodePos;
import com.bandybus.topolib.api.TypeId;
import com.bandybus.topolib.core.Network;
import com.bandybus.topolib.core.Topology;
import com.bandybus.topolib.forge.v1_18_2.discovery.NodeBindings;
import com.bandybus.topolib.mc.convert.Converters;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 魔源网络的对外门面：<b>方法名与旧实现一致，内部全部由 Topolib 承担</b>。
 *
 * <p>旧版这里是一套完整的自研实现（图、缓冲、联网、存档、合并/拆分、双写），
 * 现在只剩"翻译"：查网、连接、断开、查询邻居、把连接写给客户端。
 * 图与缓冲在 Topolib 里，持久化也在 Topolib 的 SavedData 里，这里<b>不再有第二份状态</b>。</p>
 *
 * <p>为什么保留同名门面：界面、链接器、方块实体都按这套签名调用；换实现不换调用点，
 * 出问题时也只需要看这一层。</p>
 */
public final class SourceNetworkData {

    private static final String TAG_CLIENT_LINKS = "Links";

    private static final SourceNetworkData INSTANCE = new SourceNetworkData();

    private SourceNetworkData() {
    }

    /** 无状态门面；参数保留是为了不改调用点。 */
    public static SourceNetworkData get(ServerLevel level) {
        return INSTANCE;
    }

    // ------------------------------------------------------------------ 数据形状（与旧版一致）

    /** Identifies a node across dimensions. */
    public record NodeKey(ResourceLocation dimension, BlockPos pos) {
        public NodeKey {
            pos = pos.immutable();
        }
    }

    public enum Result {
        OK,
        ALREADY,
        CONFLICT,
        INVALID_PAIR,
        INVALID_NODE,
        SAME_NODE,
        STRONG_LIMIT,
        STRONG_MERGE
    }

    public record ConnectResult(Result result, @Nullable String firstName, @Nullable String secondName) {
    }

    // ------------------------------------------------------------------ 查询

    @Nullable
    public String networkName(ServerLevel level, BlockPos pos) {
        Network network = network(level, pos);
        if (network == null) {
            return null;
        }
        String name = network.displayName();
        return name != null ? name : String.format("Channel-%06X", network.id().value());
    }

    /** 节点自己的缓冲量（严格模型：缓冲属于节点，不属于网络）。 */
    public long nodeBuffer(ServerLevel level, BlockPos pos) {
        Topology topology = TopolibSetup.topology(level);
        return topology == null ? 0L
                : topology.nodeBuffer(TopolibSetup.nodePos(level, pos));
    }

    public long buffer(ServerLevel level, BlockPos pos) {
        Network network = network(level, pos);
        return network == null ? 0L : network.buffer();
    }

    public long deposit(ServerLevel level, BlockPos pos, long amount, long capacity) {
        Topology topology = TopolibSetup.topology(level);
        return topology == null ? 0L : topology.deposit(TopolibSetup.nodePos(level, pos), amount, capacity);
    }

    public long withdraw(ServerLevel level, BlockPos pos, long amount) {
        Topology topology = TopolibSetup.topology(level);
        return topology == null ? 0L : topology.withdraw(TopolibSetup.nodePos(level, pos), amount);
    }

    public List<BlockPos> outgoing(ServerLevel level, BlockPos pos, Set<SourceNodeKind> filter) {
        return neighbors(level, pos, false, filter);
    }

    public List<BlockPos> incoming(ServerLevel level, BlockPos pos, Set<SourceNodeKind> filter) {
        return neighbors(level, pos, true, filter);
    }

    public List<BlockPos> beaconInputs(ServerLevel level, BlockPos pos) {
        return incoming(level, pos, java.util.EnumSet.of(SourceNodeKind.STORAGE));
    }

    public List<BlockPos> anchorOutputs(ServerLevel level, BlockPos pos) {
        return outgoing(level, pos, java.util.EnumSet.of(SourceNodeKind.STORAGE));
    }

    /** Both directions collapsed into GUI rows. */
    public List<SourceLinkEntry> links(ServerLevel level, BlockPos pos) {
        List<BlockPos> out = outgoing(level, pos, null);
        List<BlockPos> in = incoming(level, pos, null);
        LinkedHashSet<BlockPos> all = new LinkedHashSet<>(out);
        all.addAll(in);
        List<SourceLinkEntry> result = new ArrayList<>();
        for (BlockPos other : all) {
            boolean directionOut = out.contains(other);
            boolean directionIn = in.contains(other);
            int direction = directionOut && directionIn
                    ? SourceLinkEntry.PEER : directionOut ? SourceLinkEntry.OUT : SourceLinkEntry.IN;
            result.add(new SourceLinkEntry(other, label(level, other), direction,
                    isAutoEdge(level, pos, other)));
        }
        return result;
    }

    /** Neighbours that were connected by the range scan (used by the GUI and the renderer). */
    public List<BlockPos> autoTargets(ServerLevel level, BlockPos pos) {
        List<BlockPos> result = new ArrayList<>();
        for (SourceLinkEntry entry : links(level, pos)) {
            if (entry.auto()) {
                result.add(entry.pos());
            }
        }
        return result;
    }

    /** Used by the block entities to ship their edges to the client renderer. */
    public List<BlockPos> neighborPositions(ServerLevel level, BlockPos pos) {
        LinkedHashSet<BlockPos> result = new LinkedHashSet<>(outgoing(level, pos, null));
        result.addAll(incoming(level, pos, null));
        return new ArrayList<>(result);
    }

    /**
     * 旧实现用它清理"被拆掉的容器"留下的边。
     *
     * <p>Topolib 自己会处理失效容器：节点发现器在拆除时注销节点，
     * 结算时也会跳过取不到容器的位置。所以这里不再需要逐 tick 修补。</p>
     */
    public void validateLinks(ServerLevel level, BlockPos pos) {
        // 有意留空
    }

    // ------------------------------------------------------------------ 连接

    public void register(ServerLevel level, BlockPos pos, SourceNodeKind kind) {
        TopolibSetup.ensureRegistered(level, pos, kind);
    }

    public void removeNode(ServerLevel level, BlockPos pos) {
        Topology topology = TopolibSetup.topology(level);
        if (topology != null) {
            topology.unregister(TopolibSetup.nodePos(level, pos));
        }
    }

    public ConnectResult connect(ServerLevel level, BlockPos first, BlockPos second) {
        return link(level, first, second, false);
    }

    public ConnectResult autoConnect(ServerLevel level, BlockPos first, BlockPos second) {
        return link(level, first, second, true);
    }

    public boolean isAutoEdge(ServerLevel level, BlockPos first, BlockPos second) {
        Topology topology = TopolibSetup.topology(level);
        return topology != null && topology.isAutoLink(
                TopolibSetup.nodePos(level, first), TopolibSetup.nodePos(level, second));
    }

    public boolean hasDirectEdge(ServerLevel level, BlockPos first, BlockPos second) {
        Topology topology = TopolibSetup.topology(level);
        return topology != null && topology.isDirectlyLinked(
                TopolibSetup.nodePos(level, first), TopolibSetup.nodePos(level, second));
    }

    /** Removes an edge only when it was created by the range scan. */
    public boolean autoDisconnect(ServerLevel level, BlockPos first, BlockPos second) {
        Topology topology = TopolibSetup.topology(level);
        if (topology == null) {
            return false;
        }
        boolean removed = topology.disconnectAuto(
                TopolibSetup.nodePos(level, first), TopolibSetup.nodePos(level, second));
        if (removed) {
            refresh(level, first, second);
        }
        return removed;
    }

    public boolean disconnect(ServerLevel level, BlockPos first, BlockPos second) {
        Topology topology = TopolibSetup.topology(level);
        if (topology == null) {
            return false;
        }
        NodePos a = TopolibSetup.nodePos(level, first);
        NodePos b = TopolibSetup.nodePos(level, second);
        // 先按自动边断开：那一步会写进排除表，扫描不会立刻把玩家刚拆的线连回来
        boolean removed = topology.disconnectAuto(a, b);
        removed = topology.disconnect(a, b) || removed;
        if (removed) {
            refresh(level, first, second);
        }
        return removed;
    }

    // ------------------------------------------------------------------ 静态工具

    /** Resolves the node kind of a clicked block; {@code null} means it cannot join a network. */
    @Nullable
    public static SourceNodeKind kindAt(ServerLevel level, BlockPos pos) {
        TypeId type = NodeBindings.resolve(level, pos);
        SourceNodeKind kind = TopolibSetup.kindOf(type);
        if (kind != null) {
            return kind;
        }
        // 绑定表没结果时按方块实体类型兜底：绑定注册时序或顺序出问题时，
        // 链接器/扫描不会整个失效（只少"按类型区分"的精度）。
        net.minecraft.world.level.block.entity.BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof com.bandybus.infwhat.ars.block.entity.SourceBeaconTile) {
            return SourceNodeKind.BEACON;
        }
        if (blockEntity instanceof com.bandybus.infwhat.ars.block.entity.SourceAnchorTile) {
            return SourceNodeKind.ANCHOR;
        }
        if (blockEntity instanceof com.bandybus.infwhat.ars.block.entity.SourceWellTile) {
            return SourceNodeKind.WELL;
        }
        // 兜底：任何实现 ISourceTile 的方块都算容器
        return com.bandybus.infwhat.ars.util.SourceTileHelper.find(level, pos, null) != null
                ? SourceNodeKind.STORAGE : null;
    }

    public static void writeLinks(CompoundTag tag, ServerLevel level, BlockPos pos) {
        writePositions(tag, TAG_CLIENT_LINKS, get(level).neighborPositions(level, pos));
    }

    /** 存档路径用：写方块自己缓存的连线，不去访问引擎/容器。 */
    public static void writeCachedLinks(CompoundTag tag, java.util.List<BlockPos> links) {
        writePositions(tag, TAG_CLIENT_LINKS, links);
    }

    public static List<BlockPos> readLinks(CompoundTag tag) {
        return readPositions(tag, TAG_CLIENT_LINKS);
    }

    public static void writePositions(CompoundTag tag, String key, List<BlockPos> positions) {
        ListTag list = new ListTag();
        for (BlockPos pos : positions) {
            list.add(LongTag.valueOf(pos.asLong()));
        }
        tag.put(key, list);
    }

    public static List<BlockPos> readPositions(CompoundTag tag, String key) {
        List<BlockPos> result = new ArrayList<>();
        ListTag list = tag.getList(key, Tag.TAG_LONG);
        for (int index = 0; index < list.size(); index++) {
            result.add(BlockPos.of(((LongTag) list.get(index)).getAsLong()));
        }
        return result;
    }

    // ------------------------------------------------------------------ 内部

    private ConnectResult link(ServerLevel level, BlockPos first, BlockPos second, boolean auto) {
        if (first.equals(second)) {
            return new ConnectResult(Result.SAME_NODE, null, null);
        }
        SourceNodeKind kindA = kindAt(level, first);
        SourceNodeKind kindB = kindAt(level, second);
        if (kindA == null || kindB == null) {
            return new ConnectResult(Result.INVALID_NODE, null, null);
        }
        TopolibSetup.ensureRegistered(level, first, kindA);
        TopolibSetup.ensureRegistered(level, second, kindB);
        Topology topology = TopolibSetup.topology(level);
        if (topology == null) {
            return new ConnectResult(Result.CONFLICT, null, null);
        }
        NodePos a = TopolibSetup.nodePos(level, first);
        NodePos b = TopolibSetup.nodePos(level, second);
        com.bandybus.topolib.api.ConnectResult result =
                auto ? topology.connectAuto(a, b) : topology.connect(a, b);
        if (result == com.bandybus.topolib.api.ConnectResult.OK
                || result == com.bandybus.topolib.api.ConnectResult.ALREADY) {
            refresh(level, first, second);
        }
        return new ConnectResult(map(result), networkName(level, first), networkName(level, second));
    }

    private static Result map(com.bandybus.topolib.api.ConnectResult result) {
        switch (result) {
            case OK:
                return Result.OK;
            case ALREADY:
                return Result.ALREADY;
            case SAME_NODE:
                return Result.SAME_NODE;
            case INVALID_NODE:
                return Result.INVALID_NODE;
            case INVALID_PAIR:
            case FILTERED:
                return Result.INVALID_PAIR;
            case STRONG_SOURCE_LIMIT:
                return Result.STRONG_LIMIT;
            case STRONG_SOURCE_MERGE:
                return Result.STRONG_MERGE;
            default:
                return Result.CONFLICT;
        }
    }

    private List<BlockPos> neighbors(ServerLevel level, BlockPos pos, boolean incoming,
                                     Set<SourceNodeKind> filter) {
        Topology topology = TopolibSetup.topology(level);
        if (topology == null) {
            return List.of();
        }
        NodePos self = TopolibSetup.nodePos(level, pos);
        List<NodePos> raw = incoming ? topology.predecessorsOf(self) : topology.successorsOf(self);
        List<BlockPos> result = new ArrayList<>();
        for (NodePos other : raw) {
            com.bandybus.topolib.api.NodeType type = topology.typeAt(other);
            SourceNodeKind kind = type == null ? null : TopolibSetup.kindOf(type.id());
            if (kind == null || (filter != null && !filter.contains(kind))) {
                continue;
            }
            result.add(Converters.blockPosOf(other));
        }
        return result;
    }

    @Nullable
    private Network network(ServerLevel level, BlockPos pos) {
        Topology topology = TopolibSetup.topology(level);
        return topology == null ? null
                : topology.networkAt(TopolibSetup.nodePos(level, pos));
    }

    private static String label(ServerLevel level, BlockPos pos) {
        if (!level.isLoaded(pos)) {
            return "?";
        }
        return level.getBlockState(pos).getBlock().getName().getString();
    }

    /** 让客户端的地图/光束看到连线变化。 */
    private static void refresh(ServerLevel level, BlockPos first, BlockPos second) {
        for (BlockPos pos : List.of(first, second)) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity != null) {
                blockEntity.setChanged();
                level.sendBlockUpdated(pos, blockEntity.getBlockState(),
                        blockEntity.getBlockState(), 3);
            }
        }
    }
}

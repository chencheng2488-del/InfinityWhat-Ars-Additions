package com.bandybus.infwhat.ars.grid;

import com.bandybus.infwhat.ars.config.ArsAdditionConfig;
import com.bandybus.infwhat.ars.device.SourceNodeKind;
import com.bandybus.infwhat.ars.util.SourceTileHelper;
import com.bandybus.topolib.api.LinkRule;
import com.bandybus.topolib.api.LocalizedText;
import com.bandybus.topolib.api.NodePos;
import com.bandybus.topolib.api.NodeRule;
import com.bandybus.topolib.api.NodeRules;
import com.bandybus.topolib.api.NodeSettings;
import com.bandybus.topolib.api.NodeType;
import com.bandybus.topolib.api.ResourceKey;
import com.bandybus.topolib.api.ResourceStorage;
import com.bandybus.topolib.api.TypeId;
import com.bandybus.topolib.core.Topology;
import com.bandybus.topolib.core.TopologySettings;

import com.bandybus.topolib.forge.v1_19_2.TopolibApi;
import com.bandybus.topolib.forge.v1_19_2.TopolibServer;
import com.bandybus.topolib.forge.v1_19_2.discovery.NodeBindings;
import com.bandybus.topolib.graph.EdgeAttrs;
import com.bandybus.topolib.mc.convert.Converters;
import com.bandybus.topolib.mc.world.StorageResolver;
import com.hollingsworth.arsnouveau.api.source.ISourceTile;
import com.hollingsworth.arsnouveau.common.block.tile.CreativeSourceJarTile;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

import java.util.Set;

/**
 * 魔源网络与 Topolib 的接缝：注册节点、把 Ars 的配置交给引擎、把 Ars 容器包成资源适配器。
 *
 * <p>这里只有"翻译"和"注册"，<b>没有搬运逻辑</b>——搬多少、发给谁、自动连谁，
 * 全部由库按节点声明的规则做。</p>
 */
public final class TopolibSetup {

    public static final String NS = "infwhat_ars";

    public static final ResourceKey SOURCE = ResourceKey.of(NS, "source");

    public static final TypeId STORAGE = TypeId.of(NS, "storage");
    public static final TypeId BEACON = TypeId.of(NS, "beacon");
    public static final TypeId ANCHOR = TypeId.of(NS, "anchor");
    public static final TypeId WELL = TypeId.of(NS, "source_well");

    private static boolean registered;

    private TopolibSetup() {
    }

    /** 模组初始化时调用一次：注册三种节点 + 容器适配器 + 引擎参数。 */
    public static void register() {
        if (registered) {
            return;
        }
        registered = true;

        // 1.19.2 没有 NodeRegistration DSL：用 NodeType.builder + NodeBindings 直接注册。
        TopolibApi.registerNodeType(NodeType.builder(STORAGE, LocalizedText.literal("魔源容器"))
                .alias("魔源容器")
                .rule(NodeRules.STORAGE)
                .linkRule(LinkRule.outbound(BEACON))
                .linkRule(LinkRule.inbound(ANCHOR))
                .build());
        NodeBindings.bindResolver((level, pos) -> level.isLoaded(pos)
                && SourceTileHelper.find(level, pos, null) != null ? STORAGE : null);

        TopolibApi.registerNodeType(NodeType.builder(BEACON, LocalizedText.literal("魔源信标"))
                .alias("魔源信标")
                .rule(NodeRules.SINK_PULL)
                .rule(NodeRules.WIRELESS_TX)
                .linkRule(LinkRule.inbound(STORAGE))
                .linkRule(LinkRule.outbound(ANCHOR))
                .linkRule(LinkRule.both(BEACON))
                .defaultSettings(NodeSettings.DEFAULT.withRate(1000))
                .build());
        NodeBindings.bindBlockEntity(com.bandybus.infwhat.ars.block.entity.SourceBeaconTile.class, BEACON);

        TopolibApi.registerNodeType(NodeType.builder(ANCHOR, LocalizedText.literal("魔源锚点"))
                .alias("魔源锚点")
                .notCore()
                .rule(NodeRules.WIRELESS_RX)
                .rule(NodeRules.SOURCE_PUSH)
                .rule(NodeRules.AUTO_SCAN)
                .linkRule(LinkRule.outbound(STORAGE))
                .linkRule(LinkRule.inbound(BEACON))
                .linkRule(LinkRule.both(ANCHOR))
                .defaultSettings(NodeSettings.DEFAULT.withRate(1000)
                        .withRange(1, 1, 1).withShowRange(true))
                .build());
        NodeBindings.bindBlockEntity(com.bandybus.infwhat.ars.block.entity.SourceAnchorTile.class, ANCHOR);

        TopolibApi.registerNodeType(NodeType.builder(WELL, LocalizedText.literal("魔源之泉"))
                .alias("魔源之泉")
                .rule(NodeRules.CREATIVE)
                .resource(SOURCE)
                .linkRule(LinkRule.outbound(BEACON))
                .defaultSettings(NodeSettings.DEFAULT.withRate(100))
                .build());
        NodeBindings.bindResolver((level, pos) -> level.isLoaded(pos)
                && level.getBlockEntity(pos) instanceof com.bandybus.infwhat.ars.block.entity.SourceWellTile
                ? WELL : null);

        TopolibApi.addStorageResolver(new ArsStorageResolver());
        org.apache.logging.log4j.LogManager.getLogger("TopolibSetup").info(
                "[topolib] registered {} node types (storage/beacon/anchor/source_well)",
                TopolibApi.nodeTypes().all().size());
    }
    /** 把 Ars 的配置翻译成引擎参数（服务端启动时求值，此时配置已加载）。 */
    private static TopologySettings engineSettings() {
        int lossBasisPoints = Math.max(0, Math.min(100, ArsAdditionConfig.lossPercent())) * 100;
        return new TopologySettings(
                ArsAdditionConfig.wirelessRate(),
                ArsAdditionConfig.channelCapacity(),
                // maxEndpoints 在旧实现里从未被使用；拿它当「每网络节点数」会把容器也算进去，
                // 等于凭空加限制。这里保持旧行为：不限制。
                0,
                0,
                // 允许创造源：魔源之泉要在网络里生效；创造魔源罐仍由适配器拒绝搬运
                true,
                true,
                new EdgeAttrs(0L, 0L, 0, lossBasisPoints, 0, 0, false, true))
                .withUniqueStrongSource(ArsAdditionConfig.enforceUniqueStrongSource());
    }

    // ------------------------------------------------------------------ 查询与同步

    public static Topology topology(ServerLevel level) {
        if (level == null || level.getServer() == null
                || !TopolibServer.isReady(level.getServer())) {
            return null;
        }
        return TopolibServer.topology(level.getServer());
    }

    public static NodePos nodePos(ServerLevel level, BlockPos pos) {
        return Converters.of(level.dimension().location(), pos);
    }

    public static SourceNodeKind kindOf(TypeId id) {
        if (STORAGE.equals(id)) {
            return SourceNodeKind.STORAGE;
        }
        if (BEACON.equals(id)) {
            return SourceNodeKind.BEACON;
        }
        if (ANCHOR.equals(id)) {
            return SourceNodeKind.ANCHOR;
        }
        if (WELL.equals(id)) {
            return SourceNodeKind.WELL;
        }
        return null;
    }

    public static TypeId typeIdOf(SourceNodeKind kind) {
        switch (kind) {
            case STORAGE:
                return STORAGE;
            case BEACON:
                return BEACON;
            case ANCHOR:
                return ANCHOR;
            case WELL:
                return WELL;
            default:
                return null;
        }
    }

    /** 节点还没进引擎时补登记（放置/加载时方块实体会调用）。 */
    public static void ensureRegistered(ServerLevel level, BlockPos pos, SourceNodeKind kind) {
        Topology topology = topology(level);
        if (topology == null || kind == null) {
            return;
        }
        NodePos node = nodePos(level, pos);
        if (topology.isRegistered(node)) {
            return;
        }
        TypeId typeId = typeIdOf(kind);
        NodeType type = TopolibApi.nodeTypes().get(typeId);
        if (type != null) {
            topology.register(node, type, null);
        }
    }

    /** 把方块上的设置写进引擎（速率/范围/偏移/开关）。 */
    public static void applySettings(ServerLevel level, BlockPos pos, NodeSettings settings) {
        Topology topology = topology(level);
        if (topology == null) {
            return;
        }
        NodePos node = nodePos(level, pos);
        if (!topology.isRegistered(node)) {
            return;
        }
        if (!settings.equals(topology.settingsAt(node))) {
            topology.updateSettings(node, settings);
        }
    }

    /**
     * 把创造源（魔源之泉）的速率与开关同步给引擎。
     *
     * <p>引擎按这个速率每 tick 往网络缓冲补资源；关掉或速率为 0 就停。
     * 对网络来说这是无限源——"总量"没有上限，只有速率。</p>
     */
    public static void syncCreative(ServerLevel level, BlockPos pos, int rate, boolean enabled) {
        ensureRegistered(level, pos, SourceNodeKind.WELL);
        applySettings(level, pos, new NodeSettings(
                Math.max(0, rate), 0, 0, 0, 0, 0, 0, false, enabled && rate > 0));
    }

    /** 用方块上的排除表重建引擎的扫描排除表（变了才调用）。 */
    public static void replaceExclusions(ServerLevel level, BlockPos pos,
                                         Set<BlockPos> targets) {
        Topology topology = topology(level);
        if (topology == null) {
            return;
        }
        NodePos node = nodePos(level, pos);
        if (!topology.isRegistered(node)) {
            return;
        }
        topology.clearExcluded(node);
        for (BlockPos target : targets) {
            topology.excludeAuto(node, nodePos(level, target));
        }
    }

    // ------------------------------------------------------------------ 容器适配器

    public static final class ArsStorageResolver implements StorageResolver {

        @Override
        public ResourceStorage storageAt(ServerLevel level, BlockPos pos) {
            ISourceTile tile = SourceTileHelper.find(level, pos, null);
            return tile == null ? null : new ArsStorage(tile);
        }
    }

    /**
     * 单个 Ars 魔源容器的视图。
     *
     * <p>每次读写最多 {@code getTransferRate()}：旧实现里"每个目标每 tick 最多传这么多"
     * 是写在锚点里的规则；现在这条规则由适配器表达，引擎不需要知道 Ars 的速率概念。</p>
     */
    public static final class ArsStorage implements ResourceStorage {

        private final ISourceTile tile;

        ArsStorage(ISourceTile tile) {
            this.tile = tile;
        }

        @Override
        public ResourceKey key() {
            return SOURCE;
        }

        @Override
        public long amount() {
            return tile.getSource();
        }

        @Override
        public long capacity() {
            return tile.getMaxSource();
        }

        @Override
        public long space() {
            // 不接受魔源的容器（例如只输出的装置）不能当目标
            if (!tile.canAcceptSource()) {
                return 0L;
            }
            return Math.max(0, tile.getMaxSource() - tile.getSource());
        }

        @Override
        public long insert(long requested, boolean simulate) {
            if (requested <= 0L || tile instanceof CreativeSourceJarTile || !tile.canAcceptSource()) {
                return 0L;
            }
            int accepted = (int) Math.min(Math.min(requested, space()), tile.getTransferRate());
            if (!simulate && accepted > 0) {
                tile.addSource(accepted);
            }
            return accepted;
        }

        @Override
        public long extract(long requested, boolean simulate) {
            // 无限源不参与抽取：旧实现就是这么排除的，现在交给引擎按 creative 标记处理
            if (requested <= 0L || tile instanceof CreativeSourceJarTile) {
                return 0L;
            }
            int taken = (int) Math.min(Math.min(requested, tile.getSource()),
                    tile.getTransferRate());
            if (!simulate && taken > 0) {
                tile.removeSource(taken);
            }
            return taken;
        }

        @Override
        public boolean valid() {
            return true;
        }

        @Override
        public boolean creative() {
            // 旧实现允许把无限源连进网络，但从不搬运；"不搬"由下面的 insert/extract 拒绝表达。
            // 报 false 保持这个行为，而不是让连接直接被引擎拒掉。
            return false;
        }

        @Override
        public LocalizedText label() {
            return LocalizedText.literal("魔源容器");
        }
    }
}

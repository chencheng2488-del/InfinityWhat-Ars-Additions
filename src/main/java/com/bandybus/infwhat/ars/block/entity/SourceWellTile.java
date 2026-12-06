package com.bandybus.infwhat.ars.block.entity;

import com.bandybus.infwhat.ars.block.SourceWellBlock;
import com.bandybus.infwhat.ars.config.ArsAdditionConfig;
import com.bandybus.infwhat.ars.grid.TopolibSetup;
import com.hollingsworth.arsnouveau.api.source.ISourceTile;
import com.hollingsworth.arsnouveau.common.block.tile.CreativeSourceJarTile;
import com.hollingsworth.arsnouveau.common.block.tile.SourceJarTile;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

/**
 * Block entity of the Source Well.
 *
 * <p><b>它是创造/无限源，有两套同时存在的出口：</b></p>
 * <ol>
 *   <li><b>网络（Topolib）</b>：节点声明 {@code CREATIVE} 规则，引擎每 tick 按速率把魔源
 *       直接补进网络缓冲——对网络取之不尽，只有速率与缓冲容量限制；</li>
 *   <li><b>对外（非 Topolib）</b>：它仍然继承 Ars 的 {@code SourceJarTile}，
 *       {@link #getSource()} 永远报告有量、{@link #removeSource(int)} 不减少，
 *       所以 Ars 自己的机器按 {@code ISourceTile} 读它时同样是无限源；
 *       另外它仍会把每 tick 预算推给附近的魔源容器（与植物魔法附属的井同一种做法）。</li>
 * </ol>
 *
 * <p>速率只影响"每 tick 能走多少"，不影响总量。</p>
 */
public class SourceWellTile extends SourceJarTile {

    private static final String TAG_TARGETS = "Targets";
    private static final int SCAN_INTERVAL = 20;

    /**
     * 对 Ars 机器报告的"可用量"。必须是有限值：外部代码会把它当 int 加总/比较，
     * 用 {@link Integer#MAX_VALUE} 有溢出风险。它不会因为被抽取而减少。
     */
    private static final int CREATIVE_BUFFER = 1_000_000;

    private final SourceWellSettings settings = new SourceWellSettings();
    private final List<BlockPos> targets = new ArrayList<>();
    private int scanCooldown;

    public SourceWellTile(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SOURCE_WELL.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SourceWellTile well) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        boolean operational = well.isOperational();
        // 先把速率/开关同步给引擎：网络那边按这个产出，关掉就立刻停
        TopolibSetup.syncCreative(serverLevel, pos, well.effectiveRate(), operational);
        if (!operational) {
            return;
        }
        if (well.scanCooldown-- <= 0) {
            well.rescan(serverLevel);
            well.scanCooldown = SCAN_INTERVAL;
        }
        well.pushSource(serverLevel);
    }

    public SourceWellSettings settings() {
        return settings;
    }

    public int effectiveRate() {
        return Math.min(Math.max(0, settings.effectiveRate(ArsAdditionConfig.sourceWellRate())),
                ArsAdditionConfig.sourceWellMax());
    }

    public int reachX() {
        return settings.reachX(ArsAdditionConfig.sourceWellRadius());
    }

    public int reachY() {
        return settings.reachY(ArsAdditionConfig.sourceWellRadius());
    }

    public int reachZ() {
        return settings.reachZ(ArsAdditionConfig.sourceWellRadius());
    }

    public int offsetX() {
        return settings.offsetX();
    }

    public int offsetY() {
        return settings.offsetY();
    }

    public int offsetZ() {
        return settings.offsetZ();
    }

    public boolean showRange() {
        return settings.showRange();
    }

    /** Active targets, synced to the client for the in-world beams while the range box is shown. */
    public List<BlockPos> clientTargets() {
        return targets;
    }

    public void applySettings(int rate, int reachX, int reachY, int reachZ,
                              int offsetX, int offsetY, int offsetZ, boolean showRange) {
        settings.setRate(Mth.clamp(rate, 0, ArsAdditionConfig.sourceWellMax()));
        settings.setRange(reachX, reachY, reachZ, offsetX, offsetY, offsetZ);
        settings.setShowRange(showRange);
        scanCooldown = 0;
        setChanged();
    }

    private void rescan(ServerLevel level) {
        int reachX = reachX();
        int reachY = reachY();
        int reachZ = reachZ();
        List<BlockPos> found = new ArrayList<>();
        for (int dx = -reachX; dx <= reachX; dx++) {
            for (int dy = -reachY; dy <= reachY; dy++) {
                for (int dz = -reachZ; dz <= reachZ; dz++) {
                    BlockPos candidate = worldPosition.offset(dx + offsetX(), dy + offsetY(),
                            dz + offsetZ());
                    if (candidate.equals(worldPosition) || !level.isLoaded(candidate)) {
                        continue;
                    }
                    if (level.getBlockEntity(candidate) instanceof ISourceTile tile
                            && !(tile instanceof SourceWellTile)
                            && !(tile instanceof CreativeSourceJarTile)
                            && tile.canAcceptSource()) {
                        found.add(candidate.immutable());
                    }
                }
            }
        }
        if (!found.equals(targets)) {
            targets.clear();
            targets.addAll(found);
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    private void pushSource(ServerLevel level) {
        // 泉是无限的：预算只看速率，不看自己剩多少
        int budget = Math.max(0, effectiveRate());
        for (BlockPos target : targets) {
            if (budget <= 0) {
                return;
            }
            if (!(level.getBlockEntity(target) instanceof ISourceTile tile)
                    || tile instanceof SourceWellTile
                    || tile instanceof CreativeSourceJarTile
                    || !tile.canAcceptSource()) {
                continue;
            }
            int space = tile.getMaxSource() - tile.getSource();
            int amount = Math.min(Math.min(budget, space), tile.getTransferRate());
            if (amount <= 0) {
                continue;
            }
            tile.addSource(amount);
            budget -= amount;
        }
    }

    /** 对 Ars 机器：永远报告有量（有限大值，避免外部 int 加总溢出）。 */
    @Override
    public int getSource() {
        return isOperational() ? CREATIVE_BUFFER : 0;
    }

    @Override
    public int getMaxSource() {
        return CREATIVE_BUFFER;
    }

    /** 被抽取不会减少：这就是"对外也是无限源"的那一半。 */
    @Override
    public int removeSource(int amount) {
        if (amount <= 0 || !isOperational()) {
            return 0;
        }
        return Math.min(amount, CREATIVE_BUFFER);
    }

    /** 不接受回灌（它是源，不是汇）。 */
    @Override
    public int addSource(int amount) {
        return 0;
    }

    @Override
    public int setSource(int amount) {
        return getSource();
    }

    @Override
    public int getTransferRate() {
        return Math.max(0, effectiveRate());
    }

    @Override
    public boolean canAcceptSource() {
        return false;
    }

    private boolean isOperational() {
        BlockState state = getBlockState();
        if (state.hasProperty(SourceWellBlock.ENABLED) && !state.getValue(SourceWellBlock.ENABLED)) {
            return false;
        }
        if (!ArsAdditionConfig.sourceWellEnabled() || effectiveRate() <= 0) {
            return false;
        }
        if (level instanceof ServerLevel serverLevel) {
            return ArsAdditionConfig.canOperate(serverLevel);
        }
        return true;
    }

    /** The well has no fill property, so no block update is needed on source changes. */
    @Override
    public boolean updateBlock() {
        return true;
    }

    public boolean toggleEnabled() {
        BlockState state = getBlockState();
        if (!state.hasProperty(SourceWellBlock.ENABLED)) {
            return false;
        }
        boolean enabled = !state.getValue(SourceWellBlock.ENABLED);
        if (level != null) {
            level.setBlock(worldPosition, state.setValue(SourceWellBlock.ENABLED, enabled), 3);
        }
        // 关闭/开启立刻同步给引擎，不等下一次 tick
        if (level instanceof ServerLevel serverLevel) {
            TopolibSetup.syncCreative(serverLevel, worldPosition, effectiveRate(), isOperational());
        }
        return enabled;
    }

    @Override
    public void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        settings.save(tag);
    }

    @Override
    public void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        settings.load(tag);
        targets.clear();
        ListTag list = tag.getList(TAG_TARGETS, Tag.TAG_LONG);
        for (int index = 0; index < list.size(); index++) {
            targets.add(BlockPos.of(((LongTag) list.get(index)).getAsLong()));
        }
    }

    @Override
    public AABB getRenderBoundingBox() {
        int padding = SourceWellSettings.MAX_REACH + SourceWellSettings.MAX_OFFSET + 1;
        return new AABB(worldPosition).inflate(padding);
    }

    @Override
    public CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        ListTag list = new ListTag();
        for (BlockPos target : targets) {
            list.add(LongTag.valueOf(target.asLong()));
        }
        tag.put(TAG_TARGETS, list);
        return tag;
    }
}

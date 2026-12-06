package com.bandybus.infwhat.ars.item;

import com.bandybus.infwhat.ars.block.entity.AbstractSourceEndpointTile;
import com.bandybus.infwhat.ars.block.entity.SourceAnchorTile;
import com.bandybus.infwhat.ars.device.SourceNodeKind;
import com.bandybus.infwhat.ars.grid.SourceNetworkData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Links two source nodes into the same implicit network.
 *
 * <p>Sneak-right-click selects the initiating block; a normal right-click on another block creates
 * the link, or removes it when the two blocks are already linked. The direction source flows is
 * decided by the block kinds, not by the click order. Right-clicking air clears the selection.
 */
public class ChannelLinkerItem extends Item {

    private static final String TAG_SOURCE_DIMENSION = "SourceDimension";
    private static final String TAG_SOURCE_POS = "SourcePos";

    public ChannelLinkerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        return handle(context.getLevel(), player, stack, context.getClickedPos());
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        return handle(context.getLevel(), player, context.getItemInHand(),
                context.getClickedPos());
    }

    /** Shared with the endpoint block so sneak-right-click works even though vanilla skips useOn. */
    public static InteractionResult handle(Level level, Player player, ItemStack stack,
                                           BlockPos pos) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.CONSUME;
        }

        SourceNodeKind kind = SourceNetworkData.kindAt(serverLevel, pos);
        if (kind == null) {
            com.bandybus.infwhat.ars.InfinityWhatArs.LOGGER.warn(
                    "[topolib] linker: no node at {} (block={}, be={})", pos,
                    serverLevel.getBlockState(pos).getBlock(),
                    serverLevel.getBlockEntity(pos));
            player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(
                    "message.infwhat_ars.linker.invalid"), true);
            return InteractionResult.CONSUME;
        }
        BlockEntity blockEntity = serverLevel.getBlockEntity(pos);
        if (blockEntity instanceof AbstractSourceEndpointTile endpoint
                && endpoint.getOwnerId() != null && !endpoint.isOwnedBy(player.getUUID())) {
            player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(
                    "message.infwhat_ars.linker.not_owner"), true);
            return InteractionResult.CONSUME;
        }

        if (player.isShiftKeyDown()) {
            CompoundTag tag = stack.getOrCreateTag();
            tag.putString(TAG_SOURCE_DIMENSION, serverLevel.dimension().location().toString());
            tag.putLong(TAG_SOURCE_POS, pos.asLong());
            player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(
                    "message.infwhat_ars.linker.selected", label(serverLevel, pos)), true);
            return InteractionResult.CONSUME;
        }

        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(TAG_SOURCE_POS)) {
            player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(
                    "message.infwhat_ars.linker.no_source"), true);
            return InteractionResult.CONSUME;
        }
        String dimension = tag.getString(TAG_SOURCE_DIMENSION);
        if (!dimension.equals(serverLevel.dimension().location().toString())) {
            clearSource(stack);
            player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(
                    "message.infwhat_ars.linker.missing"), true);
            return InteractionResult.CONSUME;
        }
        BlockPos source = BlockPos.of(tag.getLong(TAG_SOURCE_POS));
        if (SourceNetworkData.kindAt(serverLevel, source) == null) {
            clearSource(stack);
            player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(
                    "message.infwhat_ars.linker.missing"), true);
            return InteractionResult.CONSUME;
        }

        SourceNetworkData network = SourceNetworkData.get(serverLevel);
        String sourceLabel = label(serverLevel, source);
        String targetLabel = label(serverLevel, pos);
        if (network.disconnect(serverLevel, source, pos)) {
            SourceNodeKind sourceKind = SourceNetworkData.kindAt(serverLevel, source);
            boolean excluded = false;
            if (sourceKind == SourceNodeKind.STORAGE && kind == SourceNodeKind.ANCHOR) {
                excluded = excludeAutoTarget(serverLevel, pos, source);
            } else if (kind == SourceNodeKind.STORAGE
                    && sourceKind == SourceNodeKind.ANCHOR) {
                excluded = excludeAutoTarget(serverLevel, source, pos);
            }
            clearSource(stack);
            player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(
                    excluded ? "message.infwhat_ars.linker.unlinked_auto"
                            : "message.infwhat_ars.linker.unlinked",
                    sourceLabel, targetLabel), true);
            return InteractionResult.CONSUME;
        }

        SourceNetworkData.ConnectResult result = network.connect(serverLevel, source, pos);
        switch (result.result()) {
            case OK -> {
                clearSource(stack);
                player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(
                        "message.infwhat_ars.linker.linked", sourceLabel, targetLabel), true);
            }
            case INVALID_PAIR -> player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(
                    "message.infwhat_ars.linker.invalid_pair"), true);
            case SAME_NODE -> player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(
                    "message.infwhat_ars.linker.same"), true);
            case STRONG_LIMIT -> player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(
                    "message.infwhat_ars.linker.strong_limit"), true);
            case STRONG_MERGE -> player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(
                    "message.infwhat_ars.linker.strong_merge"), true);
            case ALREADY -> {
                clearSource(stack);
                player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(
                        "message.infwhat_ars.linker.already"), true);
            }
            default -> {
                clearSource(stack);
                player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(
                        "message.infwhat_ars.linker.missing"), true);
            }
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            CompoundTag tag = stack.getTag();
            boolean hadSource = tag != null && tag.contains(TAG_SOURCE_POS);
            clearSource(stack);
            if (hadSource) {
                player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(
                        "message.infwhat_ars.linker.cleared"), true);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static void clearSource(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag != null) {
            tag.remove(TAG_SOURCE_DIMENSION);
            tag.remove(TAG_SOURCE_POS);
        }
    }

    /** Keeps a container unlinked from an anchor until the player resets the auto scan. */
    private static boolean excludeAutoTarget(ServerLevel level, BlockPos devicePos,
                                             BlockPos targetPos) {
        if (!(level.getBlockEntity(devicePos) instanceof SourceAnchorTile anchor)) {
            return false;
        }
        anchor.settings().excludeTarget(targetPos);
        anchor.setChanged();
        return true;
    }

    private static String label(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).getBlock().getName().getString();
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip,
                                TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(TAG_SOURCE_POS)) {
            tooltip.add(new net.minecraft.network.chat.TranslatableComponent("tooltip.infwhat_ars.channel_linker.empty")
                    .withStyle(ChatFormatting.GRAY));
        } else {
            BlockPos source = BlockPos.of(tag.getLong(TAG_SOURCE_POS));
            tooltip.add(new net.minecraft.network.chat.TranslatableComponent("tooltip.infwhat_ars.channel_linker.selected",
                            source.getX() + ", " + source.getY() + ", " + source.getZ())
                    .withStyle(ChatFormatting.AQUA));
        }
        tooltip.add(new net.minecraft.network.chat.TranslatableComponent("tooltip.infwhat_ars.channel_linker.usage")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}

package com.bandybus.infwhat.ars.block;

import com.bandybus.infwhat.ars.block.entity.AbstractSourceEndpointTile;
import com.bandybus.infwhat.ars.device.SourceDeviceKind;
import com.bandybus.infwhat.ars.grid.SourceNetworkData;
import com.bandybus.infwhat.ars.item.ChannelLinkerItem;
import com.bandybus.infwhat.ars.item.ModItems;
import com.bandybus.infwhat.ars.menu.SourceEndpointMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** Shared block behaviour for the two wireless endpoints, ported from the Botania add-on. */
public abstract class AbstractSourceEndpointBlock extends BaseEntityBlock {

    public static final BooleanProperty ENABLED = BooleanProperty.create("enabled");

    protected AbstractSourceEndpointBlock(Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(ENABLED, true));
    }

    protected abstract SourceDeviceKind kind();

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ENABLED);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state,
                            @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && placer instanceof Player player
                && level.getBlockEntity(pos) instanceof AbstractSourceEndpointTile endpoint) {
            endpoint.setOwner(player.getUUID());
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState,
                         boolean isMoving) {
        if (!state.is(newState.getBlock()) && level instanceof ServerLevel serverLevel) {
            SourceNetworkData.get(serverLevel).removeNode(serverLevel, pos);
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    public net.minecraft.world.ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (held.is(ModItems.CHANNEL_LINKER.get())) {
            return ChannelLinkerItem.handle(level, player, held, pos);
        }
        if (player.isShiftKeyDown()) {
            toggle(level, pos, player);
            return level.isClientSide ? net.minecraft.world.ItemInteractionResult.SUCCESS : net.minecraft.world.ItemInteractionResult.CONSUME;
        }
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            if (level.getBlockEntity(pos) instanceof AbstractSourceEndpointTile endpoint
                    && endpoint.getOwnerId() != null
                    && !endpoint.isOwnedBy(player.getUUID())) {
                player.displayClientMessage(
                        Component.translatable("message.infwhat_ars.linker.not_owner"), true);
            } else {
                SourceEndpointMenu.open(serverPlayer, pos, kind());
            }
        }
        return level.isClientSide ? net.minecraft.world.ItemInteractionResult.SUCCESS : net.minecraft.world.ItemInteractionResult.CONSUME;
    }

    protected void toggle(Level level, BlockPos pos, Player player) {
        if (!level.isClientSide
                && level.getBlockEntity(pos) instanceof AbstractSourceEndpointTile endpoint) {
            boolean enabled = endpoint.toggleEnabled();
            player.displayClientMessage(Component.translatable(enabled
                    ? "message.infwhat_ars.endpoint.on"
                    : "message.infwhat_ars.endpoint.off"), true);
        }
    }
}

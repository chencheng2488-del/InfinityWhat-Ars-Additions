package com.bandybus.infwhat.ars.block;

import com.bandybus.infwhat.ars.block.entity.BetterRitualBrazierTile;
import com.bandybus.infwhat.ars.menu.BetterRitualBrazierMenu;
import com.hollingsworth.arsnouveau.api.ArsNouveauAPI;
import com.hollingsworth.arsnouveau.api.util.BlockUtil;
import com.hollingsworth.arsnouveau.common.block.ModBlock;
import com.hollingsworth.arsnouveau.common.block.tile.RitualBrazierTile;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;

import javax.annotation.Nullable;

/**
 * Enhanced ritual brazier: vanilla ritual behavior plus free items and a speed panel.
 *
 * <p>1.18.2's {@code RitualBrazierBlock(String)} sets its registry name inside the constructor,
 * which conflicts with DeferredRegister. This class reimplements the same block behavior on
 * {@code ModBlock(Properties)} so the block can live in the {@code infwhat_ars} namespace.
 */
public class BetterRitualBrazierBlock extends ModBlock implements EntityBlock {

    public static final Property<Boolean> LIT = BooleanProperty.create("lit");

    public BetterRitualBrazierBlock(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof BetterRitualBrazierTile tile)) {
            return super.use(state, level, pos, player, hand, hit);
        }

        ItemStack held = player.getItemInHand(hand);
        if (!level.isClientSide && !held.isEmpty() && hand == InteractionHand.MAIN_HAND
                && tile.tryBurnFreeItem(held)) {
            return InteractionResult.SUCCESS;
        }

        if (hand == InteractionHand.MAIN_HAND && player.isShiftKeyDown() && held.isEmpty()) {
            if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
                BetterRitualBrazierMenu.open(serverPlayer, pos);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (hand == InteractionHand.MAIN_HAND && held.isEmpty()) {
            if (tile.ritual != null && !tile.isRitualDone()) {
                tile.startRitual();
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        return super.use(state, level, pos, player, hand, hit);
    }

    @Override
    public PushReaction getPistonPushReaction(BlockState state) {
        return PushReaction.BLOCK;
    }

    @Override
    public void neighborChanged(BlockState state, Level world, BlockPos pos, Block blockIn,
                                BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, world, pos, blockIn, fromPos, isMoving);
        if (!world.isClientSide() && world.getBlockEntity(pos) instanceof RitualBrazierTile tile) {
            tile.isOff = world.hasNeighborSignal(pos);
            if (world.hasNeighborSignal(pos) && tile.ritual != null && tile.canRitualStart()) {
                tile.startRitual();
            }
            BlockUtil.safelyUpdateState(world, pos);
        }
    }

    @Override
    public void playerWillDestroy(Level world, BlockPos pos, BlockState state, Player player) {
        super.playerWillDestroy(world, pos, state, player);
        if (world.getBlockEntity(pos) instanceof RitualBrazierTile tile
                && tile.ritual != null && !tile.ritual.isRunning() && !tile.ritual.isDone()) {
            world.addFreshEntity(new ItemEntity(world, pos.getX(), pos.getY(), pos.getZ(),
                    new ItemStack(ArsNouveauAPI.getInstance().getRitualItemMap().get(tile.ritual.getID()))));
        }
    }

    @Override
    public void setPlacedBy(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity entity,
                            ItemStack stack) {
        if (entity != null) {
            world.setBlock(pos, state.setValue(LIT, false), 2);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BetterRitualBrazierTile(pos, state);
    }
}

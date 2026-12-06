package com.bandybus.infwhat.ars.block;

import com.bandybus.infwhat.ars.block.entity.BetterRitualBrazierTile;
import com.bandybus.infwhat.ars.menu.BetterRitualBrazierMenu;
import com.hollingsworth.arsnouveau.common.block.RitualBrazierBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Enhanced ritual brazier: the vanilla brazier plus a per-block speed multiplier panel.
 *
 * <p>Sneak-right-click with an empty hand opens the panel. Every other interaction is forwarded to
 * the vanilla block, so ritual tablets, item burning and the redstone behavior stay identical.
 */
public class BetterRitualBrazierBlock extends RitualBrazierBlock {

    public BetterRitualBrazierBlock() {
        super("better_ritual_brazier");
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BetterRitualBrazierTile(pos, state);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof BetterRitualBrazierTile tile
                && tile.tryBurnFreeItem(player.getItemInHand(hand))) {
            return InteractionResult.SUCCESS;
        }
        if (hand == InteractionHand.MAIN_HAND && player.isShiftKeyDown()
                && player.getMainHandItem().isEmpty()
                && level.getBlockEntity(pos) instanceof BetterRitualBrazierTile) {
            if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
                BetterRitualBrazierMenu.open(serverPlayer, pos);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.use(state, level, pos, player, hand, hit);
    }
}

package com.bandybus.infwhat.ars.block;

import com.bandybus.infwhat.ars.block.entity.ArcaneAcceleratorTile;
import com.bandybus.infwhat.ars.menu.ArcaneAcceleratorMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** Generic Ars accelerator: ritual braziers, enchanting apparatus and imbuement chambers. */
public class ArcaneAcceleratorBlock extends Block implements EntityBlock {

    public ArcaneAcceleratorBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ArcaneAcceleratorTile(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                 BlockEntityType<T> type) {
        return (tickLevel, pos, tickState, blockEntity) -> {
            if (blockEntity instanceof ArcaneAcceleratorTile tile) {
                ArcaneAcceleratorTile.serverTick(tickLevel, pos, tickState, tile);
            }
        };
    }

    @Override
    public net.minecraft.world.ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (hand == InteractionHand.MAIN_HAND
                && (player.isShiftKeyDown() || player.getMainHandItem().isEmpty())
                && level.getBlockEntity(pos) instanceof ArcaneAcceleratorTile) {
            if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
                ArcaneAcceleratorMenu.open(serverPlayer, pos);
            }
            return level.isClientSide ? net.minecraft.world.ItemInteractionResult.SUCCESS : net.minecraft.world.ItemInteractionResult.CONSUME;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }
}

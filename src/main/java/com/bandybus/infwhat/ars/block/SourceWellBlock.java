package com.bandybus.infwhat.ars.block;

import com.bandybus.infwhat.ars.block.entity.ModBlockEntities;
import com.bandybus.infwhat.ars.block.entity.SourceWellTile;
import com.bandybus.infwhat.ars.menu.SourceWellMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/**
 * The Source Well: a gilded font that exposes an effectively endless source buffer.
 *
 * <p>Ars machines pull from it like from a source jar; the block also actively fills nearby jars.
 * The front panel faces the player who placed it, and the basin visibly empties when disabled.
 */
public class SourceWellBlock extends BaseEntityBlock {
    public static final com.mojang.serialization.MapCodec<SourceWellBlock> CODEC =
            simpleCodec(SourceWellBlock::new);

    @Override
    protected com.mojang.serialization.MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty ENABLED = BooleanProperty.create("enabled");

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(0, 0, 0, 16, 2, 16),
            Block.box(2, 2, 2, 14, 4, 14),
            Block.box(3, 4, 3, 13, 10, 5),
            Block.box(3, 4, 11, 13, 10, 13),
            Block.box(3, 4, 5, 5, 10, 11),
            Block.box(11, 4, 5, 13, 10, 11),
            Block.box(1, 2, 1, 4, 14, 4),
            Block.box(12, 2, 1, 15, 14, 4),
            Block.box(1, 2, 12, 4, 14, 15),
            Block.box(12, 2, 12, 15, 14, 15),
            Block.box(0, 14, 0, 5, 16, 5),
            Block.box(11, 14, 0, 16, 16, 5),
            Block.box(0, 14, 11, 5, 16, 16),
            Block.box(11, 14, 11, 16, 16, 16));

    public SourceWellBlock(Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(ENABLED, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ENABLED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(ENABLED, true);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
                                        CollisionContext context) {
        return SHAPE;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SourceWellTile(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return createTickerHelper(type, ModBlockEntities.SOURCE_WELL.get(), SourceWellTile::serverTick);
    }

    @Override
    public net.minecraft.world.ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return net.minecraft.world.ItemInteractionResult.SUCCESS;
        }
        // 手持链接器时先走链接器：否则方块会把右键吃掉，泉永远选不中
        if (player.getItemInHand(hand).is(com.bandybus.infwhat.ars.item.ModItems.CHANNEL_LINKER.get())) {
            return com.bandybus.infwhat.ars.item.ChannelLinkerItem.handle(
                    level, player, player.getItemInHand(hand), pos);
        }
        if (!(level.getBlockEntity(pos) instanceof SourceWellTile well)) {
            return net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (player.isShiftKeyDown()) {
            boolean enabled = well.toggleEnabled();
            player.displayClientMessage(Component.translatable(enabled
                    ? "message.infwhat_ars.source_well.on"
                    : "message.infwhat_ars.source_well.off"), true);
        } else if (player instanceof ServerPlayer serverPlayer) {
            SourceWellMenu.open(serverPlayer, pos);
        }
        return net.minecraft.world.ItemInteractionResult.CONSUME;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(ENABLED) || random.nextInt(3) != 0) {
            return;
        }
        double x = pos.getX() + 0.3D + random.nextDouble() * 0.4D;
        double y = pos.getY() + 0.46D;
        double z = pos.getZ() + 0.3D + random.nextDouble() * 0.4D;
        level.addParticle(new DustParticleOptions(new Vector3f(1.0F, 0.12F, 0.72F), 0.9F),
                x, y, z, 0.0D, 0.012D, 0.0D);
    }
}

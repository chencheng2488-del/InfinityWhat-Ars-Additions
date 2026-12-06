package com.bandybus.infwhat.ars.block;

import com.bandybus.infwhat.ars.block.entity.AbstractSourceEndpointTile;
import com.bandybus.infwhat.ars.block.entity.ModBlockEntities;
import com.bandybus.infwhat.ars.block.entity.SourceAnchorTile;
import com.bandybus.infwhat.ars.device.SourceDeviceKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/** Low rune dais that receives channel source and pushes it into adjacent containers. */
public class SourceAnchorBlock extends AbstractSourceEndpointBlock {
    public static final com.mojang.serialization.MapCodec<SourceAnchorBlock> CODEC =
            net.minecraft.world.level.block.state.BlockBehaviour.simpleCodec(SourceAnchorBlock::new);

    @Override
    protected com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.BaseEntityBlock> codec() {
        return CODEC;
    }

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(0, 0, 0, 16, 2, 16),
            Block.box(2, 2, 2, 14, 4, 14),
            Block.box(4, 4, 4, 12, 5, 12),
            Block.box(1, 2, 1, 3, 8, 3),
            Block.box(13, 2, 1, 15, 8, 3),
            Block.box(1, 2, 13, 3, 8, 15),
            Block.box(13, 2, 13, 15, 8, 15),
            Block.box(3, 6, 3, 13, 7, 4),
            Block.box(3, 6, 12, 13, 7, 13),
            Block.box(3, 6, 4, 4, 7, 12),
            Block.box(12, 6, 4, 13, 7, 12),
            Block.box(7, 5, 7, 9, 7, 9),
            Block.box(5, 7, 5, 11, 8, 11));

    public SourceAnchorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected SourceDeviceKind kind() {
        return SourceDeviceKind.ANCHOR;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos,
                               CollisionContext context) {
        return SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
                                        CollisionContext context) {
        return SHAPE;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SourceAnchorTile(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return createTickerHelper(type, ModBlockEntities.SOURCE_ANCHOR.get(),
                SourceAnchorTile::serverTick);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(ENABLED) || random.nextInt(2) != 0) {
            return;
        }
        if (!(level.getBlockEntity(pos) instanceof AbstractSourceEndpointTile endpoint)
                || endpoint.getOwnerId() == null) {
            return;
        }
        double angle = random.nextDouble() * Math.PI * 2.0D;
        double radius = 0.12D + random.nextDouble() * 0.18D;
        double x = pos.getX() + 0.5D + Math.cos(angle) * radius;
        double y = pos.getY() + 0.6D + random.nextDouble() * 0.25D;
        double z = pos.getZ() + 0.5D + Math.sin(angle) * radius;
        level.addParticle(new DustParticleOptions(new Vector3f(0.76F, 0.25F, 1.0F), 0.8F),
                x, y, z, 0.0D, 0.01D, 0.0D);
    }
}

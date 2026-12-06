package com.bandybus.infwhat.ars.block;

import com.bandybus.infwhat.ars.block.entity.AbstractSourceEndpointTile;
import com.bandybus.infwhat.ars.block.entity.ModBlockEntities;
import com.bandybus.infwhat.ars.block.entity.SourceBeaconTile;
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

/** Tall gilded obelisk that pulls source from adjacent containers and sends it by channel. */
public class SourceBeaconBlock extends AbstractSourceEndpointBlock {
    public static final com.mojang.serialization.MapCodec<SourceBeaconBlock> CODEC =
            net.minecraft.world.level.block.state.BlockBehaviour.simpleCodec(SourceBeaconBlock::new);

    @Override
    protected com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.BaseEntityBlock> codec() {
        return CODEC;
    }

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(0, 0, 0, 16, 2, 16),
            Block.box(2, 2, 2, 14, 4, 14),
            Block.box(5, 4, 5, 11, 12, 11),
            Block.box(3, 4, 3, 5, 11, 5),
            Block.box(11, 4, 3, 13, 11, 5),
            Block.box(3, 4, 11, 5, 11, 13),
            Block.box(11, 4, 11, 13, 11, 13),
            Block.box(4, 12, 4, 12, 14, 12),
            Block.box(6, 14, 6, 10, 16, 10));

    public SourceBeaconBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected SourceDeviceKind kind() {
        return SourceDeviceKind.BEACON;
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
        return new SourceBeaconTile(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return createTickerHelper(type, ModBlockEntities.SOURCE_BEACON.get(),
                SourceBeaconTile::serverTick);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(ENABLED) || random.nextInt(3) != 0) {
            return;
        }
        if (!(level.getBlockEntity(pos) instanceof AbstractSourceEndpointTile endpoint)
                || endpoint.getOwnerId() == null) {
            return;
        }
        double x = pos.getX() + 0.5D + (random.nextDouble() - 0.5D) * 0.22D;
        double y = pos.getY() + 1.0D + random.nextDouble() * 0.3D;
        double z = pos.getZ() + 0.5D + (random.nextDouble() - 0.5D) * 0.22D;
        level.addParticle(new DustParticleOptions(new Vector3f(0.76F, 0.25F, 1.0F), 0.8F),
                x, y, z, 0.0D, 0.015D, 0.0D);
    }
}

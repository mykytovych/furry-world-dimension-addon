package io.github.mykytovych.furrydimension.block;

import com.mojang.serialization.MapCodec;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The marshmallow torch on a wall. He looks away from it. */
public class MarshmallowWallTorchBlock extends WallTorchBlock {
    public static final MapCodec<WallTorchBlock> CODEC = simpleCodec(MarshmallowWallTorchBlock::new);
    /** How far from the middle of the block to the wall the flame is. */
    private static final double FLAME_OFFSET = 0.25;
    private static final Map<Direction, VoxelShape> SHAPES = new EnumMap<>(Map.of(
            Direction.EAST, Block.box(0.0, 0.0, 4.0, 7.0, 13.0, 12.0),
            Direction.WEST, Block.box(9.0, 0.0, 4.0, 16.0, 13.0, 12.0),
            Direction.SOUTH, Block.box(4.0, 0.0, 0.0, 12.0, 13.0, 7.0),
            Direction.NORTH, Block.box(4.0, 0.0, 9.0, 12.0, 13.0, 16.0)));

    public MarshmallowWallTorchBlock(BlockBehaviour.Properties properties) {
        super(ParticleTypes.FLAME, properties);
    }

    @Override
    public MapCodec<WallTorchBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        Direction wall = state.getValue(FACING).getOpposite();
        level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5 + FLAME_OFFSET * wall.getStepX(), pos.getY() + 1.1,
                pos.getZ() + 0.5 + FLAME_OFFSET * wall.getStepZ(), 0.0, 0.0, 0.0);
    }
}

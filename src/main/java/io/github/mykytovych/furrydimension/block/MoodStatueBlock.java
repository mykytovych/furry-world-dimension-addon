package io.github.mykytovych.furrydimension.block;

import com.mojang.serialization.MapCodec;
import io.github.mykytovych.furrydimension.registry.ModBlocks;
import io.github.mykytovych.furrydimension.registry.ModTriggers;
import io.github.mykytovych.furrydimension.world.BiomeKind;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A statue that changes its face when somebody touches it. In the temple of tears every statue has a face it wants to have,
 * and when all of them are content, the seals around them melt away.
 */
public class MoodStatueBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<MoodStatueBlock> CODEC = simpleCodec(MoodStatueBlock::new);
    public static final EnumProperty<BiomeKind> MOOD = EnumProperty.create("mood", BiomeKind.class);
    /** The face the statue wants to have. */
    public static final EnumProperty<BiomeKind> WISH = EnumProperty.create("wish", BiomeKind.class);
    private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 16.0, 14.0);
    /** Statues and seals of one room are not farther apart than this. */
    private static final int ROOM_RADIUS = 14;
    private static final int ROOM_HEIGHT = 4;

    public MoodStatueBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(MOOD, BiomeKind.OWO).setValue(WISH, BiomeKind.OWO));
    }

    @Override
    protected MapCodec<MoodStatueBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, MOOD, WISH);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel serverLevel) {
            BlockState changed = state.cycle(MOOD);
            level.setBlockAndUpdate(pos, changed);
            float pitch = 0.8F + 0.3F * changed.getValue(MOOD).ordinal();
            level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, pitch);
            if (melt(serverLevel, pos) && player instanceof ServerPlayer serverPlayer) {
                ModTriggers.OPEN_TEMPLE.get().trigger(serverPlayer);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    /** Removes the seals of the room if all statues are content. Returns whether there were any. */
    private static boolean melt(ServerLevel level, BlockPos pos) {
        List<BlockPos> seals = new ArrayList<>();
        for (BlockPos place : BlockPos.betweenClosed(pos.offset(-ROOM_RADIUS, -ROOM_HEIGHT, -ROOM_RADIUS), pos.offset(ROOM_RADIUS, ROOM_HEIGHT, ROOM_RADIUS))) {
            BlockState state = level.getBlockState(place);
            if (state.is(ModBlocks.MOOD_STATUE.get()) && state.getValue(MOOD) != state.getValue(WISH)) {
                return false;
            }
            if (state.is(ModBlocks.TEAR_SEAL.get())) {
                seals.add(place.immutable());
            }
        }
        for (BlockPos seal : seals) {
            level.removeBlock(seal, false);
            level.sendParticles(ParticleTypes.SPLASH, seal.getX() + 0.5, seal.getY() + 0.5, seal.getZ() + 0.5, 30, 0.4, 0.4, 0.4, 0.1);
        }
        if (!seals.isEmpty()) {
            level.playSound(null, seals.getFirst(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.BLOCKS, 1.0F, 0.8F);
        }
        return !seals.isEmpty();
    }
}

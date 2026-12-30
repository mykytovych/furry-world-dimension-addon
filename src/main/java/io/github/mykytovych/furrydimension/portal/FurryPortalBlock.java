package io.github.mykytovych.furrydimension.portal;

import com.mojang.serialization.MapCodec;
import io.github.mykytovych.furrydimension.ServerConfig;
import io.github.mykytovych.furrydimension.world.ModDimensions;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The thin veil between the Overworld and the furry dimension. */
public class FurryPortalBlock extends Block implements Portal {
    public static final MapCodec<FurryPortalBlock> CODEC = simpleCodec(FurryPortalBlock::new);
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    private static final VoxelShape ALONG_X = Block.box(0.0, 0.0, 6.0, 16.0, 16.0, 10.0);
    private static final VoxelShape ALONG_Z = Block.box(6.0, 0.0, 0.0, 10.0, 16.0, 16.0);

    public FurryPortalBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(AXIS, Direction.Axis.X));
    }

    @Override
    public MapCodec<FurryPortalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(AXIS) == Direction.Axis.X ? ALONG_X : ALONG_Z;
    }

    /** The veil disappears as soon as somebody breaks the frame. */
    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        boolean acrossVeil = side.getAxis().isHorizontal() && side.getAxis() != state.getValue(AXIS);
        if (acrossVeil || neighbor.is(this) || PortalFrame.find(level, pos, state.getValue(AXIS)).isPresent()) {
            return super.updateShape(state, side, neighbor, level, pos, neighborPos);
        }
        return Blocks.AIR.defaultBlockState();
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (entity.canUsePortal(false)) {
            entity.setAsInsidePortal(this, pos);
        }
    }

    @Override
    public int getPortalTransitionTime(ServerLevel level, Entity entity) {
        if (!(entity instanceof Player player)) {
            return 0;
        }
        return player.getAbilities().invulnerable ? 1 : ServerConfig.PORTAL_DELAY.get();
    }

    @Nullable
    @Override
    public DimensionTransition getPortalDestination(ServerLevel level, Entity entity, BlockPos pos) {
        ServerLevel target = level.getServer().getLevel(level.dimension() == ModDimensions.FURRY_DIMENSION ? Level.OVERWORLD : ModDimensions.FURRY_DIMENSION);
        if (target == null) {
            return null;
        }
        Direction.Axis axis = level.getBlockState(pos).getOptionalValue(AXIS).orElse(Direction.Axis.X);
        PortalFrame exit = PortalFinder.findOrBuild(target, target.getWorldBorder().clampToBounds(entity.position()), axis);
        Vec3 middle = Vec3.atBottomCenterOf(exit.corner()).relative(Direction.fromAxisAndDirection(exit.axis(), Direction.AxisDirection.POSITIVE),
                (exit.width() - 1) / 2.0);
        float turn = exit.axis() == axis ? 0.0F : 90.0F;
        return new DimensionTransition(target, middle, Vec3.ZERO, entity.getYRot() + turn, entity.getXRot(),
                DimensionTransition.PLAY_PORTAL_SOUND.then(DimensionTransition.PLACE_PORTAL_TICKET));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(120) == 0) {
            level.playLocalSound(pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.7F, 0.6F + random.nextFloat() * 0.6F, false);
        }
        if (random.nextInt(14) == 0) {
            level.addParticle(ParticleTypes.HEART, pos.getX() + random.nextDouble(), pos.getY() + random.nextDouble(), pos.getZ() + random.nextDouble(),
                    0.0, 0.0, 0.0);
        }
    }

    /** Nobody can take the veil. */
    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return ItemStack.EMPTY;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        boolean quarter = rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90;
        return quarter ? state.setValue(AXIS, state.getValue(AXIS) == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X) : state;
    }
}

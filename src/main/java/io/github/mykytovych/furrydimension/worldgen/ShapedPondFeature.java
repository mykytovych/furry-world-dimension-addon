package io.github.mykytovych.furrydimension.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/** A shallow pond that looks like a paw or a heart from above. */
public class ShapedPondFeature extends Feature<ShapedPondFeature.Configuration> {
    /** The shape together with its shore does not reach farther than this. */
    private static final int REACH = 11;
    private static final int MAX_SLOPE = 3;
    private static final int MAX_DEPTH = 3;
    private static final int CLEARANCE = 5;

    public ShapedPondFeature() {
        super(Configuration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<Configuration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos center = context.origin();
        Shape shape = context.config().shape;
        Direction top = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        double scale = 0.85 + random.nextDouble() * 0.35;

        int water = findWaterLevel(level, center, shape, top, scale);
        if (water <= level.getSeaLevel() || StructureSearch.isNearStructure(level, center, REACH)) {
            return false;
        }
        for (int across = -REACH; across <= REACH; across++) {
            for (int up = -REACH; up <= REACH; up++) {
                double depth = shape.depth(across / scale, up / scale);
                if (depth > 0.0) {
                    dig(level, column(center, top, across, up), water, 1 + (int) Math.min(MAX_DEPTH - 1, depth), random);
                } else if (isShore(shape, across, up, scale)) {
                    buildShore(level, column(center, top, across, up), water);
                }
            }
        }
        return true;
    }

    /** The water is as high as the lowest place of the shore. Returns a number below the world if the ground is too steep. */
    private static int findWaterLevel(WorldGenLevel level, BlockPos center, Shape shape, Direction top, double scale) {
        int lowest = Integer.MAX_VALUE;
        int highest = Integer.MIN_VALUE;
        for (int across = -REACH; across <= REACH; across++) {
            for (int up = -REACH; up <= REACH; up++) {
                if (shape.depth(across / scale, up / scale) > 0.0 || isShore(shape, across, up, scale)) {
                    BlockPos pos = column(center, top, across, up);
                    int ground = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, pos.getX(), pos.getZ()) - 1;
                    lowest = Math.min(lowest, ground);
                    highest = Math.max(highest, ground);
                }
            }
        }
        return highest - lowest > MAX_SLOPE ? Integer.MIN_VALUE : lowest;
    }

    private static boolean isShore(Shape shape, int across, int up, double scale) {
        if (shape.depth(across / scale, up / scale) > 0.0) {
            return false;
        }
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (shape.depth((across + direction.getStepX()) / scale, (up + direction.getStepZ()) / scale) > 0.0) {
                return true;
            }
        }
        return false;
    }

    private static BlockPos column(BlockPos center, Direction top, int across, int up) {
        return center.relative(top, up).relative(top.getClockWise(), across);
    }

    private void dig(WorldGenLevel level, BlockPos column, int water, int depth, RandomSource random) {
        BlockPos.MutableBlockPos pos = column.mutable();
        for (int y = water + CLEARANCE; y > water; y--) {
            setBlock(level, pos.setY(y), Blocks.AIR.defaultBlockState());
        }
        for (int y = water; y > water - depth; y--) {
            setBlock(level, pos.setY(y), Blocks.WATER.defaultBlockState());
        }
        BlockState bottom = (random.nextInt(4) == 0 ? Blocks.CLAY : Blocks.SAND).defaultBlockState();
        setBlock(level, pos.setY(water - depth), bottom);
        // There may be a cave right below.
        if (level.isEmptyBlock(pos.setY(water - depth - 1))) {
            setBlock(level, pos, Blocks.DIRT.defaultBlockState());
        }
    }

    /** Lowers the ground around the pond to the water, so that nobody has to look for it, and closes holes. */
    private void buildShore(WorldGenLevel level, BlockPos column, int water) {
        BlockPos.MutableBlockPos pos = column.mutable();
        for (int y = water + CLEARANCE; y > water; y--) {
            setBlock(level, pos.setY(y), Blocks.AIR.defaultBlockState());
        }
        setBlock(level, pos.setY(water), Blocks.GRASS_BLOCK.defaultBlockState());
        for (int y = water - 1; y >= water - MAX_DEPTH; y--) {
            BlockState state = level.getBlockState(pos.setY(y));
            if (state.isAir() || !state.getFluidState().isEmpty()) {
                level.setBlock(pos, Blocks.DIRT.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        }
    }

    public enum Shape implements StringRepresentable {
        PAW {
            @Override
            double depth(double across, double up) {
                double pad = ellipse(across, up + 3.2, 4.6, 3.6);
                double inner = ellipse(Math.abs(across) - 2.3, up - 4.6, 1.7, 2.5);
                double outer = ellipse(Math.abs(across) - 6.6, up - 1.2, 1.6, 2.3);
                return Math.max(pad, Math.max(inner, outer));
            }
        },
        HEART {
            @Override
            double depth(double across, double up) {
                double side = Math.abs(across);
                double lobe = ellipse(side - 3.4, up - 2.4, 3.9, 3.9);
                double tip = up > 3.0 ? -1.0 : Math.min((8.0 - side * 1.05 - Math.max(0.0, 2.6 - up) * 0.98) / 2.2, (3.2 - up) / 1.5);
                return Math.max(lobe, tip);
            }
        };

        private static final Codec<Shape> CODEC = StringRepresentable.fromEnum(Shape::values);

        /** Positive inside the pond, and the bigger the deeper. */
        abstract double depth(double across, double up);

        private static double ellipse(double x, double y, double width, double height) {
            return (1.0 - (x * x) / (width * width) - (y * y) / (height * height)) * 3.0;
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public record Configuration(Shape shape) implements FeatureConfiguration {
        private static final Codec<Configuration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Shape.CODEC.fieldOf("shape").forGetter(Configuration::shape)).apply(instance, Configuration::new));
    }
}

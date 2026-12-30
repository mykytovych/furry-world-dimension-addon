package io.github.mykytovych.furrydimension.worldgen;

import io.github.mykytovych.furrydimension.registry.ModBlocks;
import io.github.mykytovych.furrydimension.registry.StoneBlocks;
import io.github.mykytovych.furrydimension.world.BiomeKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.material.Fluids;

/** A tall rock in the shape of a tear, with springs that run down its sides. */
public class WeepingRockFeature extends Feature<NoneFeatureConfiguration> {
    private static final int REACH = 6;
    private static final int MAX_SLOPE = 5;
    private static final int FOUNDATION = 6;

    public WeepingRockFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos base = context.origin();
        if (StructureSearch.isNearStructure(level, base, REACH) || !isLevel(level, base)) {
            return false;
        }
        int height = 11 + random.nextInt(7);
        double width = 3.2 + random.nextDouble() * 1.3;
        for (int up = -FOUNDATION; up <= height; up++) {
            double radius = radius(up / (double) height, width);
            for (int x = -REACH; x <= REACH; x++) {
                for (int z = -REACH; z <= REACH; z++) {
                    if (x * x + z * z <= radius * radius) {
                        setBlock(level, base.offset(x, up, z), chooseBlock(random));
                    }
                }
            }
        }
        // The eyes. Water runs out of holes on two or three sides.
        Direction first = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int springs = 2 + random.nextInt(2);
        for (int i = 0; i < springs; i++) {
            Direction side = i == 0 ? first : i == 1 ? first.getOpposite() : first.getClockWise();
            int up = height * 2 / 3 - random.nextInt(2);
            int depth = (int) radius(up / (double) height, width);
            BlockPos spring = base.above(up).relative(side, depth);
            setBlock(level, spring, Blocks.WATER.defaultBlockState());
            level.scheduleTick(spring, Fluids.WATER, 0);
        }
        return true;
    }

    /** The width of a tear: round below and pointed at the top. */
    private static double radius(double at, double width) {
        if (at < 0.0) {
            return width * 0.8;
        }
        return at < 0.3 ? width * (0.8 + 0.2 * Math.sin(at / 0.3 * Math.PI / 2.0)) : width * Math.pow((1.0 - at) / 0.7, 0.75);
    }

    private static BlockState chooseBlock(RandomSource random) {
        StoneBlocks blocks = ModBlocks.STONES.get(BiomeKind.TOT);
        return (random.nextInt(4) == 0 ? blocks.cobblestone : blocks.stone).get().defaultBlockState();
    }

    private static boolean isLevel(WorldGenLevel level, BlockPos base) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos side = base.relative(direction, REACH);
            if (Math.abs(level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, side.getX(), side.getZ()) - base.getY()) > MAX_SLOPE) {
                return false;
            }
        }
        return true;
    }
}

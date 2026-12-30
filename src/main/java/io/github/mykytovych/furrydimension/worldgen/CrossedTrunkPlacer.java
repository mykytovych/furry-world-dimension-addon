package io.github.mykytovych.furrydimension.worldgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.mykytovych.furrydimension.registry.ModWorldgen;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;

/** A straight trunk with four short branches at the top. They hold the long strands of a weeping tree. */
public class CrossedTrunkPlacer extends StraightTrunkPlacer {
    public static final MapCodec<CrossedTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(
            instance -> trunkPlacerParts(instance).apply(instance, CrossedTrunkPlacer::new));
    static final int BRANCH_LENGTH = 2;

    public CrossedTrunkPlacer(int baseHeight, int heightRandA, int heightRandB) {
        super(baseHeight, heightRandA, heightRandB);
    }

    @Override
    protected TrunkPlacerType<?> type() {
        return ModWorldgen.CROSSED_TRUNK.get();
    }

    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> setter, RandomSource random,
            int height, BlockPos pos, TreeConfiguration config) {
        List<FoliagePlacer.FoliageAttachment> attachments = super.placeTrunk(level, setter, random, height, pos, config);
        BlockPos top = pos.above(height - 1);
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            for (int reach = 1; reach <= BRANCH_LENGTH; reach++) {
                placeLog(level, setter, random, top.relative(direction, reach), config,
                        state -> state.trySetValue(RotatedPillarBlock.AXIS, direction.getAxis()));
            }
        }
        return attachments;
    }
}

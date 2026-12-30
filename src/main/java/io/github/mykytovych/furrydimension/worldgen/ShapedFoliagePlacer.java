package io.github.mykytovych.furrydimension.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.mykytovych.furrydimension.registry.ModWorldgen;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;

/** The crowns of the dimension: a head with cat ears, a heart and a weeping dome. No leaf is too far from a log, so they do not decay. */
public class ShapedFoliagePlacer extends FoliagePlacer {
    public static final MapCodec<ShapedFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(instance -> foliagePlacerParts(instance)
            .and(Shape.CODEC.fieldOf("shape").forGetter(placer -> placer.shape))
            .and(Codec.intRange(0, 16).fieldOf("height").forGetter(placer -> placer.height))
            .apply(instance, ShapedFoliagePlacer::new));
    /** Leaves farther from a log than this decay. */
    private static final int MAX_LOG_DISTANCE = 6;

    private final Shape shape;
    private final int height;

    public ShapedFoliagePlacer(IntProvider radius, IntProvider offset, Shape shape, int height) {
        super(radius, offset);
        this.shape = shape;
        this.height = height;
    }

    @Override
    protected FoliagePlacerType<?> type() {
        return ModWorldgen.SHAPED_FOLIAGE.get();
    }

    @Override
    protected void createFoliage(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config, int maxFreeTreeHeight,
            FoliageAttachment attachment, int foliageHeight, int foliageRadius, int offset) {
        // The attachment is the first free block above the trunk.
        BlockPos top = attachment.pos().below();
        Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction front = side.getClockWise();
        for (int across = -5; across <= 5; across++) {
            for (int deep = -5; deep <= 5; deep++) {
                for (int up = -8; up <= 5; up++) {
                    if (shape.contains(across, up, deep) && distanceToLog(across, up, deep) <= MAX_LOG_DISTANCE) {
                        tryPlaceLeaf(level, setter, random, config, top.relative(side, across).relative(front, deep).above(up));
                    }
                }
            }
        }
        if (shape == Shape.WEEPING) {
            hangStrands(level, setter, random, config, top);
        }
    }

    /** Strands of leaves hang from the edge of the dome like tears. */
    private void hangStrands(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config, BlockPos top) {
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                int distance = x * x + z * z;
                if (distance < 9 || distance > 18 || random.nextInt(5) < 2) {
                    continue;
                }
                int length = 1 + random.nextInt(4);
                for (int down = 1; down <= length && distanceToLog(x, -1 - down, z) <= MAX_LOG_DISTANCE; down++) {
                    if (!setter.isSet(top.offset(x, -down, z))) {
                        break;
                    }
                    tryPlaceLeaf(level, setter, random, config, top.offset(x, -1 - down, z));
                }
            }
        }
    }

    /** How many blocks a leaf is away from the closest log, walking along the axes. */
    private int distanceToLog(int x, int up, int z) {
        int toTrunk = Math.abs(x) + Math.abs(z) + Math.max(up, 0);
        if (shape != Shape.WEEPING) {
            return toTrunk;
        }
        // The trunk of a weeping tree has four branches at the top.
        int branches = Integer.MAX_VALUE;
        for (int reach = 1; reach <= CrossedTrunkPlacer.BRANCH_LENGTH; reach++) {
            int alongX = Math.abs(Math.abs(x) - reach) + Math.abs(z);
            int alongZ = Math.abs(Math.abs(z) - reach) + Math.abs(x);
            branches = Math.min(branches, Math.min(alongX, alongZ) + Math.abs(up));
        }
        // Strands do not touch the trunk, so only the way over the branches counts for them.
        return up < -1 ? branches : Math.min(toTrunk, branches);
    }

    @Override
    public int foliageHeight(RandomSource random, int treeHeight, TreeConfiguration config) {
        return height;
    }

    @Override
    protected boolean shouldSkipLocation(RandomSource random, int localX, int localY, int localZ, int range, boolean large) {
        return false;
    }

    /** The zero point of each shape is the highest log. */
    public enum Shape implements StringRepresentable {
        CAT {
            @Override
            boolean contains(int across, int up, int deep) {
                boolean head = across * across + deep * deep + up * up * 1.3 <= 11.5;
                // Two triangular ears that lean outwards.
                int side = Math.abs(across);
                boolean ear = deep == 0 && (up == 3 && side >= 1 && side <= 3 || up == 4 && side == 2)
                        || Math.abs(deep) == 1 && up == 3 && side == 2;
                return head || ear;
            }
        },
        HEART {
            @Override
            boolean contains(int across, int up, int deep) {
                double x = across / 3.6;
                double y = (up + 0.6) / 3.5;
                double thickness = Math.abs(deep) / 2.6;
                double body = x * x + y * y + thickness * thickness * 1.6 - 1.0;
                return body * body * body - x * x * y * y * y <= 0.0;
            }
        },
        WEEPING {
            @Override
            boolean contains(int across, int up, int deep) {
                int distance = across * across + deep * deep;
                return switch (up) {
                    case 2 -> distance <= 3;
                    case 1 -> distance <= 10;
                    case 0 -> distance <= 17;
                    case -1 -> distance <= 19 && distance >= 8;
                    default -> false;
                };
            }
        };

        private static final Codec<Shape> CODEC = StringRepresentable.fromEnum(Shape::values);

        abstract boolean contains(int across, int up, int deep);

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }
}

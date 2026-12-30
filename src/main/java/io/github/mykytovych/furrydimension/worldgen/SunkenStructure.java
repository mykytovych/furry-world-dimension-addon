package io.github.mykytovych.furrydimension.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.mykytovych.furrydimension.registry.ModWorldgen;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pools.DimensionPadding;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;

/** A dungeon built from jigsaw pieces whose entrance sticks out of dry and flat ground, while the rest lies below. */
public class SunkenStructure extends Structure {
    public static final MapCodec<SunkenStructure> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            settingsCodec(instance),
            StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(structure -> structure.startPool),
            Codec.intRange(0, 20).fieldOf("size").forGetter(structure -> structure.size),
            Codec.intRange(0, 100).fieldOf("depth").forGetter(structure -> structure.depth)
    ).apply(instance, SunkenStructure::new));

    private static final int MAX_DISTANCE_FROM_CENTER = 80;
    /** The ground is measured this far around the entrance. */
    private static final int ENTRANCE_RADIUS = 8;
    private static final int MAX_HEIGHT_DIFFERENCE = 3;

    private final Holder<StructureTemplatePool> startPool;
    private final int size;
    /** How far below the ground the entrance piece starts. */
    private final int depth;

    public SunkenStructure(StructureSettings settings, Holder<StructureTemplatePool> startPool, int size, int depth) {
        super(settings);
        this.startPool = startPool;
        this.size = size;
        this.depth = depth;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        BlockPos start = context.chunkPos().getWorldPosition();
        if (!isGroundSuitable(context, start.offset(ENTRANCE_RADIUS / 2, 0, ENTRANCE_RADIUS / 2))) {
            return Optional.empty();
        }
        return JigsawPlacement.addPieces(context, startPool, Optional.empty(), size, start.below(depth), false, Optional.of(Heightmap.Types.WORLD_SURFACE_WG),
                new JigsawStructure.MaxDistance(MAX_DISTANCE_FROM_CENTER), PoolAliasLookup.EMPTY, DimensionPadding.ZERO, LiquidSettings.IGNORE_WATERLOGGING);
    }

    private static boolean isGroundSuitable(GenerationContext context, BlockPos center) {
        int lowest = Integer.MAX_VALUE;
        int highest = Integer.MIN_VALUE;
        for (int x = -ENTRANCE_RADIUS; x <= ENTRANCE_RADIUS; x += ENTRANCE_RADIUS) {
            for (int z = -ENTRANCE_RADIUS; z <= ENTRANCE_RADIUS; z += ENTRANCE_RADIUS) {
                int surface = getHeight(context, center.offset(x, 0, z), Heightmap.Types.WORLD_SURFACE_WG);
                lowest = Math.min(lowest, surface);
                highest = Math.max(highest, surface);
                if (highest - lowest > MAX_HEIGHT_DIFFERENCE || getHeight(context, center.offset(x, 0, z), Heightmap.Types.OCEAN_FLOOR_WG) < surface) {
                    return false;
                }
            }
        }
        return true;
    }

    private static int getHeight(GenerationContext context, BlockPos pos, Heightmap.Types type) {
        return context.chunkGenerator().getFirstFreeHeight(pos.getX(), pos.getZ(), type, context.heightAccessor(), context.randomState());
    }

    @Override
    public StructureType<?> type() {
        return ModWorldgen.SUNKEN_STRUCTURE.get();
    }
}

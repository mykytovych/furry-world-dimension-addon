package io.github.mykytovych.furrydimension.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.WorldGenLevel;

/** Tells big landscape features where buildings are going to stand. */
final class StructureSearch {
    private StructureSearch() {
    }

    /** Structures are planned before features, so this also works for those that are not built yet. */
    static boolean isNearStructure(WorldGenLevel level, BlockPos center, int reach) {
        for (int x = SectionPos.blockToSectionCoord(center.getX() - reach); x <= SectionPos.blockToSectionCoord(center.getX() + reach); x++) {
            for (int z = SectionPos.blockToSectionCoord(center.getZ() - reach); z <= SectionPos.blockToSectionCoord(center.getZ() + reach); z++) {
                if (!level.getChunk(x, z).getAllReferences().isEmpty()) {
                    return true;
                }
            }
        }
        return false;
    }
}

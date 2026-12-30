package io.github.mykytovych.furrydimension.portal;

import io.github.mykytovych.furrydimension.ServerConfig;
import io.github.mykytovych.furrydimension.registry.ModBlocks;
import io.github.mykytovych.furrydimension.registry.ModPoiTypes;
import java.util.Comparator;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** Finds the other end of a portal. When there is none nearby, it builds one of dormant Owonite, which nobody can mine for profit. */
final class PortalFinder {
    private static final int BUILD_RADIUS = 20;
    /** The new frame is as small as possible, two blocks wide and three high inside. */
    private static final int FRAME_HEIGHT = PortalFrame.MIN_HEIGHT + 2;

    private PortalFinder() {
    }

    static PortalFrame findOrBuild(ServerLevel level, BlockPos center, Direction.Axis axis) {
        return findClosest(level, center).orElseGet(() -> build(level, center, axis));
    }

    private static Optional<PortalFrame> findClosest(ServerLevel level, BlockPos center) {
        int radius = ServerConfig.PORTAL_SEARCH_RADIUS.get();
        PoiManager poiManager = level.getPoiManager();
        poiManager.ensureLoadedAndValid(level, center, radius);
        return poiManager.getInSquare(type -> type.is(ModPoiTypes.FURRY_PORTAL.getKey()), center, radius, PoiManager.Occupancy.ANY)
                .map(PoiRecord::getPos)
                .filter(level.getWorldBorder()::isWithinBounds)
                // The height matters less: portals are often built in basements and on towers.
                .sorted(Comparator.comparingDouble((BlockPos pos) -> pos.atY(center.getY()).distSqr(center)).thenComparingInt(BlockPos::getY))
                .flatMap(pos -> level.getBlockState(pos).getOptionalValue(FurryPortalBlock.AXIS).stream()
                        .flatMap(found -> PortalFrame.find(level, pos, found).stream()))
                .findFirst();
    }

    private static PortalFrame build(ServerLevel level, BlockPos center, Direction.Axis axis) {
        BlockPos ground = findGround(level, center, axis);
        boolean natural = ground != null;
        if (!natural) {
            ground = center.atY(Math.max(findSurface(level, center).getY(), level.getSeaLevel()));
        }
        Direction along = Direction.fromAxisAndDirection(axis, Direction.AxisDirection.POSITIVE);
        Direction aside = along.getClockWise();
        for (int across = -1; across <= PortalFrame.MIN_WIDTH; across++) {
            for (int depth = -1; depth <= 1; depth++) {
                BlockPos column = ground.relative(along, across).relative(aside, depth);
                if (!natural) {
                    level.setBlockAndUpdate(column, ModBlocks.DORMANT_OWONITE_BLOCK.get().defaultBlockState());
                }
                for (int up = 1; up < FRAME_HEIGHT; up++) {
                    level.setBlockAndUpdate(column.above(up), Blocks.AIR.defaultBlockState());
                }
            }
            for (int up = 0; up < FRAME_HEIGHT; up++) {
                boolean inside = across >= 0 && across < PortalFrame.MIN_WIDTH && up > 0 && up < FRAME_HEIGHT - 1;
                if (!inside) {
                    level.setBlock(ground.relative(along, across).above(up), ModBlocks.DORMANT_OWONITE_BLOCK.get().defaultBlockState(), Block.UPDATE_ALL);
                }
            }
        }
        PortalFrame frame = new PortalFrame(axis, ground.above(), PortalFrame.MIN_WIDTH, PortalFrame.MIN_HEIGHT);
        frame.open(level);
        return frame;
    }

    /** Looks for flat natural ground under the open sky, from the center outwards. Roofs and roads do not count. */
    private static BlockPos findGround(ServerLevel level, BlockPos center, Direction.Axis axis) {
        for (BlockPos.MutableBlockPos column : BlockPos.spiralAround(center, BUILD_RADIUS, Direction.EAST, Direction.SOUTH)) {
            if (!level.getWorldBorder().isWithinBounds(column)) {
                continue;
            }
            BlockPos ground = findSurface(level, column);
            if (isGoodGround(level, ground, axis)) {
                return ground;
            }
        }
        return null;
    }

    /** The highest solid block. The chunk has to exist first, because the game knows no heights of the others. */
    private static BlockPos findSurface(ServerLevel level, BlockPos column) {
        level.getChunk(column);
        return level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column).below();
    }

    private static boolean isGoodGround(ServerLevel level, BlockPos ground, Direction.Axis axis) {
        Direction along = Direction.fromAxisAndDirection(axis, Direction.AxisDirection.POSITIVE);
        for (int across = -1; across <= PortalFrame.MIN_WIDTH; across++) {
            for (int depth = -1; depth <= 1; depth++) {
                BlockPos column = ground.relative(along, across).relative(along.getClockWise(), depth);
                BlockState floor = level.getBlockState(column);
                if (!floor.is(BlockTags.DIRT) && !floor.is(BlockTags.SAND) && !floor.is(BlockTags.BASE_STONE_OVERWORLD)) {
                    return false;
                }
                for (int up = 1; up < FRAME_HEIGHT; up++) {
                    BlockState state = level.getBlockState(column.above(up));
                    if (!state.canBeReplaced() && !state.is(BlockTags.LEAVES) || !state.getFluidState().isEmpty()) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
}

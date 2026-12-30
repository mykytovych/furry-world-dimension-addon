package io.github.mykytovych.furrydimension.portal;

import io.github.mykytovych.furrydimension.registry.ModBlocks;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The space inside a closed frame of Owonite blocks. The corners of the frame do not matter.
 *
 * @param corner the lowest block inside with the smallest coordinates
 */
public record PortalFrame(Direction.Axis axis, BlockPos corner, int width, int height) {
    static final int MIN_WIDTH = 2;
    static final int MIN_HEIGHT = 3;
    private static final int MAX_SIZE = 21;

    /** Looks for a frame around the position in a wall that stretches along the axis. */
    public static Optional<PortalFrame> find(BlockGetter level, BlockPos pos, Direction.Axis axis) {
        if (!isInside(level.getBlockState(pos))) {
            return Optional.empty();
        }
        Direction back = Direction.fromAxisAndDirection(axis, Direction.AxisDirection.NEGATIVE);
        BlockPos corner = moveToFrame(level, moveToFrame(level, pos, Direction.DOWN), back);
        int width = measure(level, corner, back.getOpposite());
        int height = measure(level, corner, Direction.UP);
        if (width < MIN_WIDTH || height < MIN_HEIGHT || width > MAX_SIZE || height > MAX_SIZE) {
            return Optional.empty();
        }
        PortalFrame frame = new PortalFrame(axis, corner, width, height);
        return frame.isClosed(level) ? Optional.of(frame) : Optional.empty();
    }

    /** Finds a frame of any direction. */
    public static Optional<PortalFrame> find(BlockGetter level, BlockPos pos) {
        return find(level, pos, Direction.Axis.X).or(() -> find(level, pos, Direction.Axis.Z));
    }

    private static BlockPos moveToFrame(BlockGetter level, BlockPos pos, Direction direction) {
        BlockPos result = pos;
        for (int step = 0; step < MAX_SIZE && isInside(level.getBlockState(result.relative(direction))); step++) {
            result = result.relative(direction);
        }
        return result;
    }

    private static int measure(BlockGetter level, BlockPos start, Direction direction) {
        int size = 0;
        while (size <= MAX_SIZE && isInside(level.getBlockState(start.relative(direction, size)))) {
            size++;
        }
        return size;
    }

    private boolean isClosed(BlockGetter level) {
        for (int across = -1; across <= width; across++) {
            for (int up = -1; up <= height; up++) {
                boolean side = across == -1 || across == width;
                boolean end = up == -1 || up == height;
                if (side && end) {
                    continue;
                }
                BlockState state = level.getBlockState(at(across, up));
                if (side || end ? !isFrame(state) : !isInside(state)) {
                    return false;
                }
            }
        }
        return true;
    }

    private BlockPos at(int across, int up) {
        return corner.relative(axis, across).above(up);
    }

    /** Fills the frame with the portal. */
    public void open(Level level) {
        BlockState portal = ModBlocks.FURRY_PORTAL.get().defaultBlockState().setValue(FurryPortalBlock.AXIS, axis);
        BlockPos.betweenClosed(corner, at(width - 1, height - 1))
                .forEach(pos -> level.setBlock(pos, portal, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE));
    }

    public boolean isOpen(BlockGetter level) {
        return level.getBlockState(corner).is(ModBlocks.FURRY_PORTAL.get());
    }

    public static boolean isFrame(BlockState state) {
        return state.is(io.github.mykytovych.furryworld.registry.ModBlocks.OWONITE_BLOCK.get()) || state.is(ModBlocks.DORMANT_OWONITE_BLOCK.get());
    }

    private static boolean isInside(BlockState state) {
        return state.isAir() || state.is(ModBlocks.FURRY_PORTAL.get());
    }
}

package io.github.mykytovych.furrydimension.dev;

import io.github.mykytovych.furrydimension.FurryDimension;
import io.github.mykytovych.furrydimension.world.ModDimensions;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Checks that look at the running game. They throw an error when something is wrong. */
final class Checks {
    private Checks() {
    }

    static String run(String name, ServerPlayer player) {
        String[] words = name.split(" ");
        return switch (words[0]) {
            case "terrain" -> measureTerrain(player.serverLevel());
            case "goto" -> goTo(player, words[1], Integer.parseInt(words[2]));
            case "leaves" -> checkLeaves(player);
            case "pond" -> goToPond(player);
            case "use" -> useItem(player, words[1], new BlockPos(Integer.parseInt(words[2]), Integer.parseInt(words[3]), Integer.parseInt(words[4])));
            case "where" -> (player.isSleeping() ? "asleep " + player.getSleepTimer() + ", " : "") + "health " + player.getHealth() + ", " + player.level().dimension().location().getPath() + " " + player.blockPosition().toShortString() + ", time "
                    + player.level().getDayTime() + ", in portal block " + player.level().getBlockState(player.blockPosition());
            case "expect" -> expect(player, words[1], words[2]);
            case "sleep" -> String.valueOf(player.startSleepInBed(player.blockPosition()));
            case "ores" -> countOres(player);
            case "surface" -> toSurface(player, Integer.parseInt(words[1]));
            case "wall_of_blocks" -> placeAllBlocks(player);
            case "loot" -> checkLoot(player);
            default -> throw new IllegalArgumentException("There is no check " + name);
        };
    }

    private static List<Block> ourBlocks() {
        return BuiltInRegistries.BLOCK.stream().filter(block -> BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(FurryDimension.MOD_ID)).toList();
    }

    /** Puts one block of every kind on the ground in front of the player. */
    private static String placeAllBlocks(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos corner = player.blockPosition();
        int index = 0;
        for (Block block : ourBlocks()) {
            BlockPos pos = corner.offset(index % 14 * 2 - 13, 0, 3 + index / 14 * 2);
            level.setBlock(pos, block.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            index++;
        }
        return index + " blocks";
    }

    /** Every block that can be mined has to drop something. */
    private static String checkLoot(ServerPlayer player) {
        List<String> empty = new ArrayList<>();
        ItemStack tool = new ItemStack(Items.NETHERITE_PICKAXE);
        for (Block block : ourBlocks()) {
            BlockState state = block.defaultBlockState();
            if (state.getDestroySpeed(player.serverLevel(), BlockPos.ZERO) < 0 || block instanceof LiquidBlock) {
                continue;
            }
            List<ItemStack> drops = Block.getDrops(state, player.serverLevel(), player.blockPosition(), null, player, tool);
            if (drops.isEmpty()) {
                empty.add(BuiltInRegistries.BLOCK.getKey(block).getPath());
            }
        }
        return "blocks without drops: " + empty;
    }

    /** How much of the dimension each biome takes and how high the ground is there. */
    private static String measureTerrain(ServerLevel level) {
        Map<String, List<Integer>> heights = new TreeMap<>();
        for (int x = -6000; x <= 6000; x += 200) {
            for (int z = -6000; z <= 6000; z += 200) {
                String biome = level.getUncachedNoiseBiome(x >> 2, 20, z >> 2).unwrapKey().orElseThrow().location().getPath();
                int height = level.getChunkSource().getGenerator().getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level,
                        level.getChunkSource().randomState());
                heights.computeIfAbsent(biome, key -> new ArrayList<>()).add(height);
            }
        }
        StringBuilder result = new StringBuilder();
        int total = heights.values().stream().mapToInt(List::size).sum();
        heights.forEach((biome, list) -> {
            list.sort(null);
            result.append(String.format("%n%s: %d%%, heights", biome, 100 * list.size() / total));
            for (int percent : new int[] {0, 10, 25, 50, 75, 90, 100}) {
                result.append(' ').append(list.get(Math.min(list.size() - 1, list.size() * percent / 100)));
            }
        });
        return result.toString();
    }

    /** Teleports the player above the middle of a biome. */
    private static String goTo(ServerPlayer player, String biome, int above) {
        ServerLevel level = player.server.getLevel(ModDimensions.FURRY_DIMENSION);
        for (int radius = 0; radius < 8000; radius += 100) {
            for (int angle = 0; angle < 360; angle += 15) {
                int x = (int) (radius * Math.cos(Math.toRadians(angle)));
                int z = (int) (radius * Math.sin(Math.toRadians(angle)));
                boolean inside = true;
                for (int side = 0; side < 8 && inside; side++) {
                    int dx = (int) (90 * Math.cos(side * Math.PI / 4));
                    int dz = (int) (90 * Math.sin(side * Math.PI / 4));
                    inside = level.getUncachedNoiseBiome(x + dx >> 2, 20, z + dz >> 2).unwrapKey().orElseThrow().location().getPath().startsWith(biome);
                }
                if (inside) {
                    int height = level.getChunkSource().getGenerator().getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, level,
                            level.getChunkSource().randomState());
                    player.teleportTo(level, x + 0.5, height + above, z + 0.5, 45.0F, 35.0F);
                    return biome + " at " + x + " " + height + " " + z;
                }
            }
        }
        throw new AssertionError("no " + biome);
    }

    /** Natural leaves that are going to decay right after the tree has grown. */
    private static String checkLeaves(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Map<String, Integer> counts = new TreeMap<>();
        BlockPos center = player.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-80, -90, -80), center.offset(80, 20, 80))) {
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof LeavesBlock && !state.getValue(LeavesBlock.PERSISTENT)) {
                String name = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath() + (state.getValue(LeavesBlock.DISTANCE) >= 7 ? " that decay" : "");
                counts.merge(name, 1, Integer::sum);
            }
        }
        return counts.toString();
    }

    /** Moves the player straight up or down to a height above the ground. */
    private static String toSurface(ServerPlayer player, int above) {
        BlockPos ground = player.serverLevel().getHeightmapPos(Heightmap.Types.OCEAN_FLOOR, player.blockPosition());
        player.teleportTo(player.serverLevel(), player.getX(), ground.getY() + above, player.getZ(), player.getYRot(), player.getXRot());
        return ground.toShortString();
    }

    /** How many blocks of each ore there are in a chunk on average, and how high most of them are. */
    private static String countOres(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Map<String, List<Integer>> ores = new TreeMap<>();
        int chunks = 0;
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                BlockPos corner = new BlockPos((player.chunkPosition().x + x) * 16, level.getMinBuildHeight(), (player.chunkPosition().z + z) * 16);
                chunks++;
                for (BlockPos pos : BlockPos.betweenClosed(corner, corner.offset(15, 200, 15))) {
                    String name = BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos).getBlock()).getPath();
                    if (name.endsWith("_ore")) {
                        ores.computeIfAbsent(name, key -> new ArrayList<>()).add(pos.getY());
                    }
                }
            }
        }
        StringBuilder result = new StringBuilder();
        for (Map.Entry<String, List<Integer>> entry : ores.entrySet()) {
            entry.getValue().sort(null);
            result.append(String.format("%s: %.1f (y %d), ", entry.getKey(), entry.getValue().size() / (double) chunks,
                    entry.getValue().get(entry.getValue().size() / 2)));
        }
        return result.toString();
    }

    /** Teleports the player above the closest water that lies higher than the sea. */
    private static String goToPond(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos best = null;
        int found = 0;
        for (int x = -140; x <= 140; x += 4) {
            for (int z = -140; z <= 140; z += 4) {
                BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, player.blockPosition().offset(x, 0, z)).below();
                if (level.getFluidState(top).isSource() && top.getY() > level.getSeaLevel()) {
                    found++;
                    if (best == null || top.distSqr(player.blockPosition().atY(top.getY())) < best.distSqr(player.blockPosition().atY(best.getY()))) {
                        best = top;
                    }
                }
            }
        }
        if (best == null) {
            throw new AssertionError("no pond");
        }
        player.teleportTo(level, best.getX(), best.getY() + 28, best.getZ(), 0.0F, 90.0F);
        return best.toShortString() + ", samples " + found;
    }

    /** Clicks with an item on top of a block, like a player would. */
    private static String useItem(ServerPlayer player, String item, BlockPos pos) {
        ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(item)), 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        InteractionResult result = player.gameMode.useItemOn(player, player.level(), stack, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos).add(0.0, 0.5, 0.0), Direction.UP, pos, false));
        return result + ", left " + player.getMainHandItem().getCount();
    }

    private static String expect(ServerPlayer player, String what, String value) {
        String found = switch (what) {
            case "dimension" -> player.level().dimension().location().getPath();
            case "day" -> String.valueOf(player.level().isDay());
            case "block" -> BuiltInRegistries.BLOCK.getKey(player.level().getBlockState(player.blockPosition()).getBlock()).getPath();
            default -> throw new IllegalArgumentException(what);
        };
        if (!found.equals(value)) {
            throw new AssertionError(what + " is " + found + " instead of " + value);
        }
        return "ok";
    }
}

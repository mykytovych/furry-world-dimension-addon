package io.github.mykytovych.furrydimension.dev;

import io.github.mykytovych.furrydimension.FurryDimension;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Checks that look at the running game. They throw an error when something is wrong. */
final class Checks {
    private Checks() {
    }

    static String run(String name, ServerPlayer player) {
        return switch (name) {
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
}

package io.github.mykytovych.furrydimension.dev;

import com.mojang.datafixers.util.Pair;
import io.github.mykytovych.furrydimension.FurryDimension;
import io.github.mykytovych.furrydimension.block.MoodStatueBlock;
import io.github.mykytovych.furrydimension.entity.ChieftainEntity;
import io.github.mykytovych.furrydimension.registry.ModBlocks;
import io.github.mykytovych.furrydimension.registry.WoodBlocks;
import io.github.mykytovych.furrydimension.world.BiomeKind;
import io.github.mykytovych.furrydimension.world.Captives;
import io.github.mykytovych.furrydimension.world.ModDimensions;
import io.github.mykytovych.furryworld.world.ReputationEvents;
import io.github.mykytovych.furryworld.world.Settlements;
import java.util.ArrayList;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.locale.Language;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.AbstractBedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Checks that look at the running game. They throw an error when something is wrong. */
final class Checks {
    private Checks() {
    }

    static String run(String name, ServerPlayer player) {
        String[] words = name.split(" ");
        return switch (words[0]) {
            case "terrain" -> measureTerrain(player.level());
            case "goto" -> goTo(player, words[1], Integer.parseInt(words[2]));
            case "leaves" -> checkLeaves(player);
            case "pond" -> goToPond(player);
            case "use" -> useItem(player, words[1], new BlockPos(Integer.parseInt(words[2]), Integer.parseInt(words[3]), Integer.parseInt(words[4])));
            case "where" -> (player.isSleeping() ? "asleep " + player.getSleepTimer() + ", " : "") + "health " + player.getHealth() + ", " + player.level().dimension().identifier().getPath() + " " + player.blockPosition().toShortString() + ", time "
                    + player.level().getDefaultClockTime() + ", in portal block " + player.level().getBlockState(player.blockPosition());
            case "expect" -> expect(player, words[1], words[2]);
            case "sleep" -> sleep(player);
            case "structure" -> goToStructure(player, words[1], Integer.parseInt(words[2]));
            case "settlement" -> checkSettlement(player);
            case "mobs" -> countMobs(player, Integer.parseInt(words[1]));
            case "inside" -> goInside(player, words);
            case "boss" -> player.level().getEntitiesOfClass(ChieftainEntity.class, player.getBoundingBox().inflate(60)).stream()
                    .map(boss -> "health " + boss.getHealth() + "/" + boss.getMaxHealth() + ", target " + boss.getTarget() + ", at " + boss.blockPosition())
                    .toList().toString();
            case "layouts" -> listLayouts(player.level().getServer().getLevel(ModDimensions.FURRY_DIMENSION), words[1], Integer.parseInt(words[2]));
            case "statues" -> solveStatues(player);
            case "captives" -> talkToCaptives(player, words[1].equals("free"));
            case "recipes" -> checkRecipes(player.level());
            case "saplings" -> growSaplings(player);
            case "advancements" -> listAdvancements(player);
            case "translations" -> checkTranslations();
            case "boss_pose" -> poseChieftain(player);
            case "speed" -> measureGeneration(player.level().getServer(), words[1]);
            case "block" -> expectBlock(player, new BlockPos(Integer.parseInt(words[1]), Integer.parseInt(words[2]), Integer.parseInt(words[3])), words[4]);
            case "item" -> useInAir(player, words[1]);
            case "below" -> expectBelow(player, Integer.parseInt(words[1]));
            case "effects" -> player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(16)).stream()
                    .map(entity -> entity.getType().getDescriptionId() + " " + entity.getActiveEffects()).toList().toString();
            case "ore_drops" -> countOreDrops(player);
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
        ServerLevel level = player.level();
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
    /** What ores drop without Fortune: the least, the average and the most out of many tries. */
    private static String countOreDrops(ServerPlayer player) {
        StringBuilder result = new StringBuilder();
        for (Block block : ourBlocks()) {
            String name = BuiltInRegistries.BLOCK.getKey(block).getPath();
            if (!name.endsWith("_ore")) {
                continue;
            }
            IntSummaryStatistics counts = new IntSummaryStatistics();
            String item = "";
            for (int i = 0; i < 500; i++) {
                List<ItemStack> drops = Block.getDrops(block.defaultBlockState(), player.level(), player.blockPosition(), null, player,
                        new ItemStack(Items.NETHERITE_PICKAXE));
                counts.accept(drops.stream().mapToInt(ItemStack::getCount).sum());
                item = drops.isEmpty() ? "nothing" : BuiltInRegistries.ITEM.getKey(drops.getFirst().getItem()).getPath();
            }
            result.append(String.format("%s: %d-%d %s (%.1f), ", name, counts.getMin(), counts.getMax(), item, counts.getAverage()));
        }
        return result.toString();
    }

    private static String checkLoot(ServerPlayer player) {
        List<String> empty = new ArrayList<>();
        ItemStack tool = new ItemStack(Items.NETHERITE_PICKAXE);
        for (Block block : ourBlocks()) {
            BlockState state = block.defaultBlockState();
            if (state.getDestroySpeed(player.level(), BlockPos.ZERO) < 0 || block instanceof LiquidBlock) {
                continue;
            }
            List<ItemStack> drops = Block.getDrops(state, player.level(), player.blockPosition(), null, player, tool);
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
                String biome = biomeAt(level, x >> 2, z >> 2).unwrapKey().orElseThrow().identifier().getPath();
                int height = level.getChunkSource().getGenerator().getFirstFreeHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level,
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
        ServerLevel level = player.level().getServer().getLevel(ModDimensions.FURRY_DIMENSION);
        for (int radius = 0; radius < 8000; radius += 100) {
            for (int angle = 0; angle < 360; angle += 15) {
                int x = (int) (radius * Math.cos(Math.toRadians(angle)));
                int z = (int) (radius * Math.sin(Math.toRadians(angle)));
                boolean inside = true;
                for (int side = 0; side < 8 && inside; side++) {
                    int dx = (int) (90 * Math.cos(side * Math.PI / 4));
                    int dz = (int) (90 * Math.sin(side * Math.PI / 4));
                    inside = biomeAt(level, x + dx >> 2, z + dz >> 2).unwrapKey().orElseThrow().identifier().getPath().startsWith(biome);
                }
                if (inside) {
                    int height = level.getChunkSource().getGenerator().getFirstFreeHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, level,
                            level.getChunkSource().randomState());
                    player.teleportTo(level, x + 0.5, height + above, z + 0.5, Set.of(), 45.0F, 35.0F, true);
                    return biome + " at " + x + " " + height + " " + z;
                }
            }
        }
        throw new AssertionError("no " + biome);
    }

    /** Natural leaves that are going to decay right after the tree has grown. */
    private static String checkLeaves(ServerPlayer player) {
        ServerLevel level = player.level();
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
        BlockPos ground = player.level().getHeightmapPos(Heightmap.Types.OCEAN_FLOOR, player.blockPosition());
        player.teleportTo(player.level(), player.getX(), ground.getY() + above, player.getZ(), Set.of(), player.getYRot(), player.getXRot(), true);
        return ground.toShortString();
    }

    /** How many blocks of each ore there are in a chunk on average, and how high most of them are. */
    private static String countOres(ServerPlayer player) {
        ServerLevel level = player.level();
        Map<String, List<Integer>> ores = new TreeMap<>();
        int chunks = 0;
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                BlockPos corner = new BlockPos((player.chunkPosition().x() + x) * 16, level.getMinY(), (player.chunkPosition().z() + z) * 16);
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
        ServerLevel level = player.level();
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
        player.teleportTo(level, best.getX(), best.getY() + 28, best.getZ(), Set.of(), 0.0F, 90.0F, true);
        return best.toShortString() + ", samples " + found;
    }

    /** Clicks with an item on top of a block, like a player would. */
    private static String useItem(ServerPlayer player, String item, BlockPos pos) {
        ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(item)), 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        InteractionResult result = player.gameMode.useItemOn(player, player.level(), stack, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos).add(0.0, 0.5, 0.0), Direction.UP, pos, false));
        return result + ", left " + player.getMainHandItem().getCount();
    }

    private static String expect(ServerPlayer player, String what, String value) {
        String found = switch (what) {
            case "dimension" -> player.level().dimension().identifier().getPath();
            case "day" -> String.valueOf(player.level().isBrightOutside());
            case "block" -> BuiltInRegistries.BLOCK.getKey(player.level().getBlockState(player.blockPosition()).getBlock()).getPath();
            default -> throw new IllegalArgumentException(what);
        };
        if (!found.equals(value)) {
            throw new AssertionError(what + " is " + found + " instead of " + value);
        }
        return "ok";
    }

    /** Teleports the player above the closest structure. */
    private static String goToStructure(ServerPlayer player, String name, int above) {
        ServerLevel level = player.level().getServer().getLevel(ModDimensions.FURRY_DIMENSION);
        Holder<Structure> structure = level.registryAccess().lookupOrThrow(Registries.STRUCTURE)
                .getOrThrow(ResourceKey.create(Registries.STRUCTURE, FurryDimension.id(name)));
        long start = System.currentTimeMillis();
        Pair<BlockPos, Holder<Structure>> found = level.getChunkSource().getGenerator()
                .findNearestMapStructure(level, HolderSet.direct(structure), player.blockPosition(), 100, false);
        if (found == null) {
            throw new AssertionError("no " + name);
        }
        StructureStart planned = level.structureManager().getStartForStructure(structure.value(),
                level.getChunk(found.getFirst().getX() >> 4, found.getFirst().getZ() >> 4));
        BlockPos center = planned.getPieces().getFirst().getBoundingBox().getCenter();
        level.getChunk(center);
        BlockPos top = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, center);
        player.teleportTo(level, center.getX() + 0.5, top.getY() + above, center.getZ() + 0.5, Set.of(), 45.0F, 50.0F, true);
        return name + " at " + center.toShortString() + ", pieces " + planned.getPieces().size() + ", " + (System.currentTimeMillis() - start) + " ms";
    }

    /** Whether Furry World takes the buildings under the player for a settlement of its own. */
    private static String checkSettlement(ServerPlayer player) {
        ServerLevel level = player.level();
        BlockPos stand = Settlements.findNearest(level, player.blockPosition(), 64).orElseThrow(() -> new AssertionError("no stand"));
        int parts = 0;
        Map<String, Integer> vanilla = new TreeMap<>();
        for (BlockPos pos : BlockPos.betweenClosed(stand.offset(-40, -3, -40), stand.offset(40, 16, 40))) {
            BlockState state = level.getBlockState(pos);
            if (!state.isAir() && ReputationEvents.isPartOfBuilding(level, pos, state)) {
                parts++;
                Identifier id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
                if (id.getNamespace().equals("minecraft") && (id.getPath().contains("oak") || id.getPath().contains("spruce") || id.getPath().contains("stone")
                        || id.getPath().contains("warped") || id.getPath().contains("birch") || id.getPath().contains("mangrove"))) {
                    vanilla.merge(id.getPath(), 1, Integer::sum);
                }
            }
        }
        Map<String, Integer> gifts = new TreeMap<>();
        for (String table : List.of("miner_gift", "lumberjack_gift")) {
            for (int i = 0; i < 200; i++) {
                level.getServer().reloadableRegistries()
                        .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath("furry_world", "gameplay/" + table)))
                        .getRandomItems(new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(stand))
                                .withParameter(LootContextParams.THIS_ENTITY, player).create(LootContextParamSets.GIFT))
                        .forEach(stack -> gifts.merge(BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath(), 1, Integer::sum));
            }
        }
        Map<String, Integer> residents = new TreeMap<>();
        level.getEntitiesOfClass(Mob.class, new AABB(stand).inflate(64)).forEach(mob ->
                residents.merge(BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getPath(), 1, Integer::sum));
        return "inhabited " + Settlements.isInhabited(level, stand) + ", residents " + Settlements.countResidents(level, stand) + ", beds "
                + Settlements.getSize(level, stand).beds().size() + ", radius " + Settlements.getSize(level, stand).radius() + ", building blocks " + parts
                + ", foreign " + vanilla + ", mobs " + residents + ", gifts " + gifts;
    }

    private static String countMobs(ServerPlayer player, int radius) {
        Map<String, Integer> counts = new TreeMap<>();
        player.level().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(radius))
                .forEach(mob -> counts.merge(BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getPath(), 1, Integer::sum));
        return counts.toString();
    }

    /** Moves the player into a piece of the structure around him. The position is given in the coordinates of the structure file. */
    private static String goInside(ServerPlayer player, String[] words) {
        ServerLevel level = player.level();
        List<String> names = new ArrayList<>();
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                for (StructureStart start : level.structureManager().startsForStructure(player.chunkPosition().x() + x, player.chunkPosition().z() + z,
                        structure -> true)) {
                    for (StructurePiece piece : start.getPieces()) {
                        PoolElementStructurePiece poolPiece = (PoolElementStructurePiece) piece;
                        String element = poolPiece.getElement().toString();
                        names.add(element.replaceAll(".*/", "").replaceAll("[\\])].*", ""));
                        if (element.contains("/" + words[1])) {
                            BlockPos offset = new BlockPos(Integer.parseInt(words[2]), Integer.parseInt(words[3]), Integer.parseInt(words[4]));
                            BlockPos pos = StructureTemplate.transform(offset, Mirror.NONE, poolPiece.getRotation(), BlockPos.ZERO).offset(poolPiece.getPosition());
                            float turn = poolPiece.getRotation().ordinal() * 90.0F + Float.parseFloat(words[5]);
                            player.teleportTo(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, Set.of(), turn, Float.parseFloat(words[6]), true);
                            return words[1] + " at " + pos.toShortString();
                        }
                    }
                }
            }
        }
        throw new AssertionError("no " + words[1] + " among " + names);
    }

    /** Plans the structure in many chunks without building it and shows which pieces it gets. */
    private static String listLayouts(ServerLevel level, String name, int amount) {
        Holder<Structure> structure = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(ResourceKey.create(Registries.STRUCTURE, FurryDimension.id(name)));
        StringBuilder result = new StringBuilder();
        int tried = 0;
        int found = 0;
        for (int chunk = 0; found < amount && chunk < 3000; chunk++) {
            tried++;
            ChunkPos pos = new ChunkPos(chunk % 55 * 9 - 250, chunk / 55 * 9 - 250);
            StructureStart start = structure.value().generate(structure, level.dimension(), level.registryAccess(), level.getChunkSource().getGenerator(),
                    level.getChunkSource().getGenerator().getBiomeSource(),
                    level.getChunkSource().randomState().createClimateSampler(SamplerContext.EMPTY_UNCACHED),
                    level.getChunkSource().randomState(), level.getStructureTemplateManager(), level.getSeed(), pos, level,
                    structure.value().biomes()::contains);
            if (start != null) {
                found++;
                Map<String, Integer> pieces = new TreeMap<>();
                for (StructurePiece piece : start.getPieces()) {
                    String element = ((PoolElementStructurePiece) piece).getElement().toString();
                    pieces.merge(element.replaceAll(".*/", "").replaceAll("[\\])].*", ""), 1, Integer::sum);
                }
                result.append(System.lineSeparator()).append(pieces);
            }
        }
        return found + " of " + tried + " places" + result;
    }

    /** Touches the statues until they are content. The seals have to stay until the last one is. */
    private static String solveStatues(ServerPlayer player) {
        ServerLevel level = player.level();
        List<BlockPos> statues = new ArrayList<>();
        List<BlockPos> seals = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(player.blockPosition().offset(-20, -8, -20), player.blockPosition().offset(20, 8, 20))) {
            if (level.getBlockState(pos).is(ModBlocks.MOOD_STATUE.get())) {
                statues.add(pos.immutable());
            } else if (level.getBlockState(pos).is(ModBlocks.TEAR_SEAL.get())) {
                seals.add(pos.immutable());
            }
        }
        GameType mode = player.gameMode.getGameModeForPlayer();
        player.setGameMode(GameType.SURVIVAL);
        int touches = 0;
        for (BlockPos pos : statues) {
            while (level.getBlockState(pos).getValue(MoodStatueBlock.MOOD) != level.getBlockState(pos).getValue(MoodStatueBlock.WISH)) {
                if (!level.getBlockState(seals.getFirst()).is(ModBlocks.TEAR_SEAL.get())) {
                    throw new AssertionError("the seal is gone too early");
                }
                level.getBlockState(pos).useWithoutItem(level, player, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
                touches++;
            }
        }
        player.setGameMode(mode);
        long left = seals.stream().filter(pos -> level.getBlockState(pos).is(ModBlocks.TEAR_SEAL.get())).count();
        if (left > 0) {
            throw new AssertionError(left + " seals are left");
        }
        return statues.size() + " statues, " + seals.size() + " seals, " + touches + " touches";
    }

    /** Clicks on all captives and on the stand. */
    private static String talkToCaptives(ServerPlayer player, boolean expectFree) {
        ServerLevel level = player.level();
        GameType mode = player.gameMode.getGameModeForPlayer();
        player.setGameMode(GameType.SURVIVAL);
        BlockPos stand = Settlements.findNearest(level, player.blockPosition(), 64).orElseThrow(() -> new AssertionError("no stand"));
        List<Mob> captives = level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(20), Captives::isCaptive);
        boolean standClosed = NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(player, InteractionHand.MAIN_HAND, stand,
                new BlockHitResult(Vec3.atCenterOf(stand), Direction.UP, stand, false))).isCanceled();
        captives.forEach(captive -> player.interactOn(captive, InteractionHand.MAIN_HAND, Vec3.ZERO));
        player.setGameMode(mode);
        long left = captives.stream().filter(Captives::isCaptive).count();
        if (captives.isEmpty() || !standClosed || (left == 0) != expectFree) {
            throw new AssertionError("captives " + captives.size() + ", left " + left + ", stand closed " + standClosed);
        }
        return captives.size() + " captives, left " + left + ", reputation " + Settlements.getReputation(level, stand, player.getUUID());
    }

    private static final String[][] CRAFTS = {
            // The grid row by row, then the result. Items without a namespace are ours, and # stands for one of the three kinds.
            {"#_cobblestone #_cobblestone #_cobblestone/#_cobblestone - #_cobblestone/#_cobblestone #_cobblestone #_cobblestone", "minecraft:furnace"},
            {"#_cobblestone #_cobblestone #_cobblestone/- minecraft:stick -/- minecraft:stick -", "minecraft:stone_pickaxe"},
            {"#_cobblestone/minecraft:stick/-", null},
            {"minecraft:stick/#_cobblestone", "minecraft:lever"},
            {"#_cobblestone #_cobblestone #_cobblestone/#_cobblestone minecraft:bow #_cobblestone/#_cobblestone minecraft:redstone #_cobblestone", "minecraft:dispenser"},
            {"#_planks #_planks #_planks/#_cobblestone minecraft:iron_ingot #_cobblestone/#_cobblestone minecraft:redstone #_cobblestone", "minecraft:piston"},
            {"- minecraft:blaze_rod -/#_cobblestone #_cobblestone #_cobblestone", "minecraft:brewing_stand"},
            {"minecraft:redstone_torch minecraft:redstone minecraft:redstone_torch/#_stone #_stone #_stone", "minecraft:repeater"},
            {"- minecraft:iron_ingot -/#_stone #_stone #_stone", "minecraft:stonecutter"},
            {"#_stone #_stone/#_stone #_stone", "#_stone_bricks"},
            {"#_cobblestone -  -/#_cobblestone #_cobblestone -/#_cobblestone #_cobblestone #_cobblestone", "#_cobblestone_stairs"},
            {"#_log", "#_planks"},
            {"stripped_#_wood", "#_planks"},
            {"#_planks/#_planks", "minecraft:stick"},
            {"#_planks #_planks/#_planks #_planks", "minecraft:crafting_table"},
            {"#_planks #_planks #_planks/#_planks - #_planks/#_planks #_planks #_planks", "minecraft:chest"},
            {"#_planks #_planks/#_planks #_planks/#_planks #_planks", "#_door"},
            {"#_planks #_planks #_planks/#_planks #_planks #_planks", "#_trapdoor"},
            {"#_planks - #_planks/#_planks #_planks #_planks", "#_boat"},
            {"minecraft:chest #_boat", "#_chest_boat"},
            {"#_planks #_planks #_planks/#_planks #_planks #_planks/- minecraft:stick -", "#_sign"},
            {"minecraft:iron_chain - minecraft:iron_chain/stripped_#_log stripped_#_log stripped_#_log/stripped_#_log stripped_#_log stripped_#_log", "#_hanging_sign"},
            {"fiery_marshmallow/minecraft:stick", "marshmallow_torch"},
            {"- minecraft:stick -/minecraft:stick fiery_marshmallow minecraft:stick/#_log #_log #_log", "minecraft:campfire"},
            {"minecraft:gunpowder minecraft:blaze_powder fiery_marshmallow", "minecraft:fire_charge"},
            {"fiery_marshmallow_block", "fiery_marshmallow"},
    };

    private static ItemStack stack(String name) {
        Identifier id = name.contains(":") ? Identifier.parse(name) : FurryDimension.id(name);
        return name.equals("-") ? ItemStack.EMPTY : new ItemStack(BuiltInRegistries.ITEM.getOptional(id).orElseThrow(() -> new AssertionError("no " + id)));
    }

    /** Crafts and smelts typical things from the blocks of every kind. */
    private static String checkRecipes(ServerLevel level) {
        int count = 0;
        for (BiomeKind kind : BiomeKind.values()) {
            for (String[] craft : CRAFTS) {
                String[] rows = craft[0].replace("#", kind.getSerializedName()).split("/");
                List<ItemStack> grid = new ArrayList<>();
                int width = rows[0].trim().split(" +").length;
                for (String row : rows) {
                    for (String cell : row.trim().split(" +")) {
                        grid.add(stack(cell));
                    }
                }
                CraftingInput input = CraftingInput.of(width, rows.length, grid);
                ItemStack result = level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, level)
                        .map(recipe -> recipe.value().assemble(input)).orElse(ItemStack.EMPTY);
                ItemStack expected = craft[1] == null ? ItemStack.EMPTY : stack(craft[1].replace("#", kind.getSerializedName()));
                if (!result.is(expected.getItem())) {
                    throw new AssertionError(craft[0] + " gives " + result + " instead of " + expected);
                }
                count++;
            }
            String name = kind.getSerializedName();
            for (String[] smelt : new String[][] {{name + "_cobblestone", name + "_stone"}, {name + "_stone", "minecraft:smooth_stone"},
                    {name + "_iron_ore", "minecraft:iron_ingot"}, {name + "_marshmallow_ore", "fiery_marshmallow"}, {name + "_log", "minecraft:charcoal"},
                    {name + "_owonite_ore", "furry_world:owonite"}, {name + "_uwunite_ore", "furry_world:uwunite"},
                    {name + "_totonite_ore", "furry_world:totonite"}, {name + "_redstone_ore", "minecraft:redstone"},
                    {name + "_lapis_ore", "minecraft:lapis_lazuli"}, {name + "_emerald_ore", "minecraft:emerald"}}) {
                SingleRecipeInput input = new SingleRecipeInput(stack(smelt[0]));
                ItemStack result = level.recipeAccess().getRecipeFor(RecipeType.SMELTING, input, level)
                        .map(recipe -> recipe.value().assemble(input)).orElse(ItemStack.EMPTY);
                if (!result.is(stack(smelt[1]).getItem())) {
                    throw new AssertionError(smelt[0] + " smelts into " + result);
                }
                count++;
            }
        }
        Object marshmallow = stack("fiery_marshmallow").get(DataComponents.COOKING_FUEL);
        Object coal = new ItemStack(Items.COAL).get(DataComponents.COOKING_FUEL);
        Object block = stack("fiery_marshmallow_block").get(DataComponents.COOKING_FUEL);
        Object coalBlock = new ItemStack(Items.COAL_BLOCK).get(DataComponents.COOKING_FUEL);
        if (!marshmallow.equals(coal) || !block.equals(coalBlock)) {
            throw new AssertionError("fuel " + marshmallow + " and " + block + " instead of " + coal + " and " + coalBlock);
        }
        return count + " recipes, fuel like coal";
    }

    /** Grows a tree of each kind with the growth code of the game. */
    private static String growSaplings(ServerPlayer player) {
        ServerLevel level = player.level();
        StringBuilder result = new StringBuilder();
        int index = 0;
        for (BiomeKind kind : BiomeKind.values()) {
            WoodBlocks wood = ModBlocks.WOODS.get(kind);
            BlockPos pos = player.blockPosition().offset(-14 + 14 * index++, 0, 14);
            level.setBlockAndUpdate(pos.below(), Blocks.GRASS_BLOCK.defaultBlockState());
            for (int attempt = 0; attempt < 20 && !level.getBlockState(pos).is(wood.log.get()); attempt++) {
                level.setBlockAndUpdate(pos, wood.sapling.get().defaultBlockState());
                wood.sapling.get().advanceTree(level, pos, level.getBlockState(pos), level.getRandom());
                wood.sapling.get().advanceTree(level, pos, level.getBlockState(pos), level.getRandom());
            }
            if (!level.getBlockState(pos).is(wood.log.get())) {
                throw new AssertionError(kind + " does not grow");
            }
            result.append(kind).append(" grew, ");
        }
        return result.toString();
    }

    private static String listAdvancements(ServerPlayer player) {
        List<String> done = new ArrayList<>();
        int all = 0;
        for (AdvancementHolder advancement : player.level().getServer().getAdvancements().getAllAdvancements()) {
            if (advancement.id().getNamespace().equals(FurryDimension.MOD_ID) && advancement.value().display().isPresent()) {
                all++;
                if (player.getAdvancements().getOrStartProgress(advancement).isDone()) {
                    done.add(advancement.id().getPath());
                }
            }
        }
        return done.size() + " of " + all + ": " + done;
    }

    /** Every block, item and entity needs a name. */
    private static String checkTranslations() {
        List<String> missing = new ArrayList<>();
        BuiltInRegistries.ITEM.stream().filter(item -> BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(FurryDimension.MOD_ID))
                .map(Item::getDescriptionId).filter(key -> !Language.getInstance().has(key)).forEach(missing::add);
        ourBlocks().stream().map(Block::getDescriptionId).filter(key -> !Language.getInstance().has(key)).forEach(missing::add);
        if (!missing.isEmpty()) {
            throw new AssertionError("no names for " + missing);
        }
        return "ok";
    }

    /** Puts the chieftain in front of the player and turns him to the camera. */
    private static String poseChieftain(ServerPlayer player) {
        ChieftainEntity chieftain = player.level().getEntitiesOfClass(ChieftainEntity.class, player.getBoundingBox().inflate(30), ChieftainEntity::isAlive)
                .getFirst();
        Vec3 ahead = player.position().add(Vec3.directionFromRotation(0.0F, player.getYRot()).scale(5.5));
        float turn = player.getYRot() + 160.0F;
        chieftain.snapTo(ahead.x, player.getY() - 3.0, ahead.z, turn, 0.0F);
        chieftain.setYBodyRot(turn);
        chieftain.setYHeadRot(turn);
        return "ok";
    }

    /** How long the game needs for new chunks. The place is far away from everything that exists already. */
    private static String measureGeneration(MinecraftServer server, String dimension) {
        ServerLevel level = dimension.equals("furry") ? server.getLevel(ModDimensions.FURRY_DIMENSION) : server.getLevel(Level.NETHER);
        StringBuilder result = new StringBuilder(dimension);
        for (int area = 0; area < 3; area++) {
            long start = System.nanoTime();
            for (int x = 0; x < 12; x++) {
                for (int z = 0; z < 12; z++) {
                    level.getChunk(2000 + area * 300 + x, -1500 + z);
                }
            }
            result.append(String.format(", %.1f ms per chunk", (System.nanoTime() - start) / 144e6));
        }
        return result.toString();
    }

    private static Holder<Biome> biomeAt(ServerLevel level, int quartX, int quartZ) {
        return level.getChunkSource().getGenerator().getBiomeSource().createUncachedResolver(level.getChunkSource().randomState()).getNoiseBiome(quartX, 20, quartZ);
    }

    private static String sleep(ServerPlayer player) {
        BlockState bed = player.level().getBlockState(player.blockPosition());
        return String.valueOf(player.startSleepInBed((AbstractBedBlock) bed.getBlock(), bed,
                player.level().environmentAttributes().getValue(EnvironmentAttributes.BED_RULE, player.blockPosition()), player.blockPosition()));
    }

    private static String expectBlock(ServerPlayer player, BlockPos pos, String name) {
        String found = BuiltInRegistries.BLOCK.getKey(player.level().getBlockState(pos).getBlock()).getPath();
        if (!found.equals(name)) {
            throw new AssertionError("there is " + found + " instead of " + name);
        }
        return "ok";
    }

    private static String expectBelow(ServerPlayer player, int height) {
        if (player.getY() >= height) {
            throw new AssertionError("the player is still at " + player.getY());
        }
        return "ok";
    }

    private static String useInAir(ServerPlayer player, String item) {
        ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(item)));
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        return String.valueOf(player.gameMode.useItem(player, player.level(), stack, InteractionHand.MAIN_HAND));
    }
}

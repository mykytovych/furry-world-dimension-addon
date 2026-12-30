package io.github.mykytovych.furrydimension.registry;

import io.github.mykytovych.furrydimension.FurryDimension;
import io.github.mykytovych.furrydimension.block.CrackedTearTileBlock;
import io.github.mykytovych.furrydimension.block.MarshmallowTorchBlock;
import io.github.mykytovych.furrydimension.block.MarshmallowWallTorchBlock;
import io.github.mykytovych.furrydimension.block.MoodMuralBlock;
import io.github.mykytovych.furrydimension.block.MoodStatueBlock;
import io.github.mykytovych.furrydimension.portal.FurryPortalBlock;
import io.github.mykytovych.furrydimension.world.BiomeKind;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(FurryDimension.MOD_ID);

    public static final Map<BiomeKind, StoneBlocks> STONES = new EnumMap<>(BiomeKind.class);
    public static final Map<BiomeKind, WoodBlocks> WOODS = new EnumMap<>(BiomeKind.class);

    static {
        for (BiomeKind kind : BiomeKind.values()) {
            STONES.put(kind, new StoneBlocks(kind));
            WOODS.put(kind, new WoodBlocks(kind));
        }
    }

    public static final DeferredBlock<Block> FIERY_MARSHMALLOW_BLOCK = register("fiery_marshmallow_block", Block::new, properties -> properties
            .mapColor(MapColor.COLOR_BROWN).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(5.0F, 6.0F),
            properties -> properties.cookingFuel(ContextIntProviders.COOKING_TIME_COAL_BLOCK));

    private static final UnaryOperator<BlockBehaviour.Properties> TORCH_PROPERTIES = properties -> properties
            .noCollision().instabreak().lightLevel(state -> 14).sound(BlockSoundSets.WOOD).pushReaction(PushReaction.POPPED);
    public static final DeferredBlock<MarshmallowTorchBlock> MARSHMALLOW_TORCH =
            registerWithoutItem("marshmallow_torch", MarshmallowTorchBlock::new, TORCH_PROPERTIES);
    public static final DeferredBlock<MarshmallowWallTorchBlock> MARSHMALLOW_WALL_TORCH = registerWithoutItem("marshmallow_wall_torch",
            properties -> new MarshmallowWallTorchBlock(wallVariant(properties, MARSHMALLOW_TORCH)), TORCH_PROPERTIES);

    /** The frame of the portals that the game builds itself. It drops nothing, or everybody could farm Owonite with portals. */
    public static final DeferredBlock<Block> DORMANT_OWONITE_BLOCK = register("dormant_owonite_block", Block::new, properties -> properties
            .mapColor(MapColor.TERRACOTTA_PINK).requiresCorrectToolForDrops().strength(5.0F, 6.0F).sound(BlockSoundSets.METAL).noLootTable());
    public static final DeferredBlock<FurryPortalBlock> FURRY_PORTAL = registerWithoutItem("furry_portal", FurryPortalBlock::new, properties -> properties
            .noCollision().strength(-1.0F).sound(BlockSoundSets.GLASS).lightLevel(state -> 11).pushReaction(PushReaction.IMMOVEABLE).noLootTable());

    // Parts of the temple of tears. Nobody gets the puzzle as a souvenir.
    public static final DeferredBlock<MoodStatueBlock> MOOD_STATUE = register("mood_statue", MoodStatueBlock::new, properties -> properties
            .mapColor(MapColor.TERRACOTTA_CYAN).strength(-1.0F, 3600000.0F).noLootTable().noOcclusion().lightLevel(state -> 5).pushReaction(PushReaction.IMMOVEABLE));
    public static final DeferredBlock<MoodMuralBlock> MOOD_MURAL = register("mood_mural", MoodMuralBlock::new, properties -> properties
            .mapColor(MapColor.TERRACOTTA_CYAN).strength(-1.0F, 3600000.0F).noLootTable().lightLevel(state -> 9).pushReaction(PushReaction.IMMOVEABLE));
    public static final DeferredBlock<Block> TEAR_SEAL = register("tear_seal", Block::new, properties -> properties
            .mapColor(MapColor.COLOR_CYAN).strength(-1.0F, 3600000.0F).noLootTable().sound(BlockSoundSets.GLASS).lightLevel(state -> 7).pushReaction(PushReaction.IMMOVEABLE));
    public static final DeferredBlock<Block> TEAR_TILES = register("tear_tiles", Block::new, properties -> properties
            .mapColor(MapColor.TERRACOTTA_CYAN).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5F, 6.0F));
    public static final DeferredBlock<CrackedTearTileBlock> CRACKED_TEAR_TILES = register("cracked_tear_tiles", CrackedTearTileBlock::new,
            properties -> properties.mapColor(MapColor.TERRACOTTA_CYAN).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops()
                    .strength(0.5F, 1.0F));

    private ModBlocks() {
    }

    static <B extends Block> DeferredBlock<B> register(String name, Function<BlockBehaviour.Properties, B> factory,
            UnaryOperator<BlockBehaviour.Properties> properties) {
        return register(name, factory, properties, UnaryOperator.identity());
    }

    static <B extends Block> DeferredBlock<B> register(String name, Function<BlockBehaviour.Properties, B> factory,
            UnaryOperator<BlockBehaviour.Properties> properties, UnaryOperator<Item.Properties> itemProperties) {
        DeferredBlock<B> block = registerWithoutItem(name, factory, properties);
        ModItems.ITEMS.registerSimpleBlockItem(block, itemProperties);
        return block;
    }

    static <B extends Block> DeferredBlock<B> registerDoor(String name, Function<BlockBehaviour.Properties, B> factory,
            UnaryOperator<BlockBehaviour.Properties> properties, UnaryOperator<Item.Properties> itemProperties) {
        DeferredBlock<B> block = registerWithoutItem(name, factory, properties);
        ModItems.ITEMS.registerItem(name, item -> new DoubleHighBlockItem(block.get(), item), item -> itemProperties.apply(item.useBlockDescriptionPrefix()));
        return block;
    }

    /** A block on a wall drops the same as the standing one. */
    static BlockBehaviour.Properties wallVariant(BlockBehaviour.Properties properties, DeferredBlock<?> standing) {
        return properties.overrideLootTable(standing.get().getLootTable());
    }

    static <B extends Block> DeferredBlock<B> registerWithoutItem(String name, Function<BlockBehaviour.Properties, B> factory,
            UnaryOperator<BlockBehaviour.Properties> properties) {
        return BLOCKS.registerBlock(name, factory, properties);
    }

    /** Without this the game would not keep the text of our signs. */
    public static void addSignsToBlockEntities(BlockEntityTypeAddBlocksEvent event) {
        for (WoodBlocks wood : WOODS.values()) {
            event.modify(BlockEntityTypes.SIGN, wood.sign.get(), wood.wallSign.get());
            event.modify(BlockEntityTypes.HANGING_SIGN, wood.hangingSign.get(), wood.wallHangingSign.get());
        }
    }
}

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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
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
            .mapColor(MapColor.COLOR_BROWN).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(5.0F, 6.0F));

    private static final UnaryOperator<BlockBehaviour.Properties> TORCH_PROPERTIES = properties -> properties
            .noCollission().instabreak().lightLevel(state -> 14).sound(SoundType.WOOD).pushReaction(PushReaction.DESTROY);
    public static final DeferredBlock<MarshmallowTorchBlock> MARSHMALLOW_TORCH =
            registerWithoutItem("marshmallow_torch", MarshmallowTorchBlock::new, TORCH_PROPERTIES);
    public static final DeferredBlock<MarshmallowWallTorchBlock> MARSHMALLOW_WALL_TORCH = registerWithoutItem("marshmallow_wall_torch",
            properties -> new MarshmallowWallTorchBlock(properties.lootFrom(MARSHMALLOW_TORCH)), TORCH_PROPERTIES);

    /** The frame of the portals that the game builds itself. It drops nothing, or everybody could farm Owonite with portals. */
    public static final DeferredBlock<Block> DORMANT_OWONITE_BLOCK = register("dormant_owonite_block", Block::new, properties -> properties
            .mapColor(MapColor.TERRACOTTA_PINK).requiresCorrectToolForDrops().strength(5.0F, 6.0F).sound(SoundType.METAL).noLootTable());
    public static final DeferredBlock<FurryPortalBlock> FURRY_PORTAL = registerWithoutItem("furry_portal", FurryPortalBlock::new, properties -> properties
            .noCollission().strength(-1.0F).sound(SoundType.GLASS).lightLevel(state -> 11).pushReaction(PushReaction.BLOCK).noLootTable());

    // Parts of the temple of tears. Nobody gets the puzzle as a souvenir.
    public static final DeferredBlock<MoodStatueBlock> MOOD_STATUE = register("mood_statue", MoodStatueBlock::new, properties -> properties
            .mapColor(MapColor.TERRACOTTA_CYAN).strength(-1.0F, 3600000.0F).noLootTable().noOcclusion().lightLevel(state -> 5).pushReaction(PushReaction.BLOCK));
    public static final DeferredBlock<MoodMuralBlock> MOOD_MURAL = register("mood_mural", MoodMuralBlock::new, properties -> properties
            .mapColor(MapColor.TERRACOTTA_CYAN).strength(-1.0F, 3600000.0F).noLootTable().lightLevel(state -> 9).pushReaction(PushReaction.BLOCK));
    public static final DeferredBlock<Block> TEAR_SEAL = register("tear_seal", Block::new, properties -> properties
            .mapColor(MapColor.COLOR_CYAN).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.GLASS).lightLevel(state -> 7).pushReaction(PushReaction.BLOCK));
    public static final DeferredBlock<Block> TEAR_TILES = register("tear_tiles", Block::new, properties -> properties
            .mapColor(MapColor.TERRACOTTA_CYAN).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5F, 6.0F));
    public static final DeferredBlock<CrackedTearTileBlock> CRACKED_TEAR_TILES = register("cracked_tear_tiles", CrackedTearTileBlock::new,
            properties -> properties.mapColor(MapColor.TERRACOTTA_CYAN).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops()
                    .strength(0.5F, 1.0F));

    private ModBlocks() {
    }

    static <B extends Block> DeferredBlock<B> register(String name, Function<BlockBehaviour.Properties, B> factory,
            UnaryOperator<BlockBehaviour.Properties> properties) {
        DeferredBlock<B> block = registerWithoutItem(name, factory, properties);
        ModItems.ITEMS.registerSimpleBlockItem(block);
        return block;
    }

    static <B extends Block> DeferredBlock<B> registerDoor(String name, Function<BlockBehaviour.Properties, B> factory,
            UnaryOperator<BlockBehaviour.Properties> properties) {
        DeferredBlock<B> block = registerWithoutItem(name, factory, properties);
        ModItems.ITEMS.registerItem(name, itemProperties -> new DoubleHighBlockItem(block.get(), itemProperties));
        return block;
    }

    static <B extends Block> DeferredBlock<B> registerWithoutItem(String name, Function<BlockBehaviour.Properties, B> factory,
            UnaryOperator<BlockBehaviour.Properties> properties) {
        return BLOCKS.registerBlock(name, blockProperties -> factory.apply(properties.apply(blockProperties)), BlockBehaviour.Properties.of());
    }

    /** Without this the game would not keep the text of our signs. */
    public static void addSignsToBlockEntities(BlockEntityTypeAddBlocksEvent event) {
        for (WoodBlocks wood : WOODS.values()) {
            event.modify(BlockEntityType.SIGN, wood.sign.get(), wood.wallSign.get());
            event.modify(BlockEntityType.HANGING_SIGN, wood.hangingSign.get(), wood.wallHangingSign.get());
        }
    }

    /** Lets players put saplings into flower pots and wood catch fire like in vanilla. */
    public static void setUpBlocks(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            FireBlock fire = (FireBlock) Blocks.FIRE;
            for (WoodBlocks wood : WOODS.values()) {
                ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(wood.sapling.getId(), wood.pottedSapling);
                for (DeferredBlock<?> trunk : new DeferredBlock<?>[] {wood.log, wood.wood, wood.strippedLog, wood.strippedWood}) {
                    fire.setFlammable(trunk.get(), 5, 5);
                }
                for (DeferredBlock<?> boards : new DeferredBlock<?>[] {wood.planks, wood.stairs, wood.slab, wood.fence, wood.fenceGate}) {
                    fire.setFlammable(boards.get(), 5, 20);
                }
                fire.setFlammable(wood.leaves.get(), 30, 60);
            }
            fire.setFlammable(FIERY_MARSHMALLOW_BLOCK.get(), 5, 5);
        });
    }
}

package io.github.mykytovych.furrydimension.registry;

import io.github.mykytovych.furrydimension.world.BiomeKind;
import java.util.function.UnaryOperator;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RedStoneOreBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;

/** The stone of one biome, everything made of it and the ores in it. The numbers are the same as in vanilla. */
public final class StoneBlocks {
    public final DeferredBlock<Block> stone;
    public final DeferredBlock<Block> cobblestone;
    public final DeferredBlock<Block> bricks;

    private final BiomeKind kind;

    StoneBlocks(BiomeKind kind) {
        this.kind = kind;
        String name = kind.getSerializedName();

        stone = ModBlocks.register(name + "_stone", Block::new, stone(1.5F, 6.0F));
        registerStairsAndSlab(name + "_stone", stone, 1.5F);
        ModBlocks.register(name + "_stone_button", properties -> new ButtonBlock(BlockSetType.STONE, 20, properties),
                properties -> properties.noCollision().strength(0.5F).pushReaction(PushReaction.POPPED));
        ModBlocks.register(name + "_stone_pressure_plate", properties -> new PressurePlateBlock(BlockSetType.STONE, properties),
                properties -> stone(0.5F, 0.5F).apply(properties).forceSolidOn().noCollision().pushReaction(PushReaction.POPPED));

        cobblestone = ModBlocks.register(name + "_cobblestone", Block::new, stone(2.0F, 6.0F));
        registerStairsAndSlab(name + "_cobblestone", cobblestone, 2.0F);
        ModBlocks.register(name + "_cobblestone_wall", WallBlock::new, properties -> stone(2.0F, 6.0F).apply(properties).forceSolidOn());

        bricks = ModBlocks.register(name + "_stone_bricks", Block::new, stone(1.5F, 6.0F));
        registerStairsAndSlab(name + "_stone_brick", bricks, 1.5F);
        ModBlocks.register(name + "_stone_brick_wall", WallBlock::new, properties -> stone(1.5F, 6.0F).apply(properties).forceSolidOn());

        registerOre("marshmallow", UniformInt.of(0, 2));
        registerOre("iron", ConstantInt.of(0));
        ModBlocks.register(name + "_redstone_ore", properties -> new RedStoneOreBlock(UniformInt.of(1, 5), properties),
                properties -> stone(3.0F, 3.0F).apply(properties).randomTicks().lightLevel(state -> state.getValue(RedStoneOreBlock.LIT) ? 9 : 0));
        registerOre("lapis", UniformInt.of(2, 5));
        registerOre("emerald", UniformInt.of(3, 7));
        registerOre("owonite", UniformInt.of(2, 5));
        registerOre("uwunite", UniformInt.of(3, 7));
        registerOre("totonite", UniformInt.of(2, 5));
    }

    private void registerStairsAndSlab(String name, DeferredBlock<Block> full, float strength) {
        ModBlocks.register(name + "_stairs", properties -> new StairBlock(full.get().defaultBlockState(), properties), stone(strength, 6.0F));
        ModBlocks.register(name + "_slab", SlabBlock::new, stone(2.0F, 6.0F));
    }

    private void registerOre(String mineral, IntProvider experience) {
        ModBlocks.register(kind.getSerializedName() + "_" + mineral + "_ore", properties -> new DropExperienceBlock(experience, properties),
                stone(3.0F, 3.0F));
    }

    private UnaryOperator<BlockBehaviour.Properties> stone(float hardness, float resistance) {
        return properties -> properties.mapColor(kind.stoneColor()).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops()
                .strength(hardness, resistance);
    }
}

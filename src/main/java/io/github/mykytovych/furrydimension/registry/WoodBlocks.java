package io.github.mykytovych.furrydimension.registry;

import io.github.mykytovych.furrydimension.FurryDimension;
import io.github.mykytovych.furrydimension.world.BiomeKind;
import java.util.Optional;
import java.util.function.UnaryOperator;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;

/** The tree of one biome and everything made of its wood. The numbers are the same as in vanilla. */
public final class WoodBlocks {
    public final DeferredBlock<RotatedPillarBlock> log;
    public final DeferredBlock<RotatedPillarBlock> wood;
    public final DeferredBlock<RotatedPillarBlock> strippedLog;
    public final DeferredBlock<RotatedPillarBlock> strippedWood;
    public final DeferredBlock<Block> planks;
    public final DeferredBlock<StairBlock> stairs;
    public final DeferredBlock<SlabBlock> slab;
    public final DeferredBlock<FenceBlock> fence;
    public final DeferredBlock<FenceGateBlock> fenceGate;
    public final DeferredBlock<DoorBlock> door;
    public final DeferredBlock<LeavesBlock> leaves;
    public final DeferredBlock<SaplingBlock> sapling;
    public final DeferredBlock<FlowerPotBlock> pottedSapling;
    public final DeferredBlock<StandingSignBlock> sign;
    public final DeferredBlock<WallSignBlock> wallSign;
    public final DeferredBlock<CeilingHangingSignBlock> hangingSign;
    public final DeferredBlock<WallHangingSignBlock> wallHangingSign;

    private final BiomeKind kind;

    WoodBlocks(BiomeKind kind) {
        this.kind = kind;
        String name = kind.getSerializedName();

        UnaryOperator<BlockBehaviour.Properties> trunk = properties -> wood(properties).strength(2.0F).sound(SoundType.CHERRY_WOOD);
        log = ModBlocks.register(name + "_log", RotatedPillarBlock::new, trunk);
        wood = ModBlocks.register(name + "_wood", RotatedPillarBlock::new, trunk);
        strippedLog = ModBlocks.register("stripped_" + name + "_log", RotatedPillarBlock::new, trunk);
        strippedWood = ModBlocks.register("stripped_" + name + "_wood", RotatedPillarBlock::new, trunk);

        UnaryOperator<BlockBehaviour.Properties> boards = properties -> wood(properties).strength(2.0F, 3.0F).sound(SoundType.CHERRY_WOOD);
        planks = ModBlocks.register(name + "_planks", Block::new, boards);
        stairs = ModBlocks.register(name + "_stairs", properties -> new StairBlock(planks.get().defaultBlockState(), properties), boards);
        slab = ModBlocks.register(name + "_slab", SlabBlock::new, boards);
        fence = ModBlocks.register(name + "_fence", FenceBlock::new, boards);
        fenceGate = ModBlocks.register(name + "_fence_gate", properties -> new FenceGateBlock(kind.woodType(), properties),
                properties -> wood(properties).strength(2.0F, 3.0F).forceSolidOn());
        door = ModBlocks.registerDoor(name + "_door", properties -> new DoorBlock(kind.blockSetType(), properties),
                properties -> wood(properties).strength(3.0F).noOcclusion().pushReaction(PushReaction.DESTROY));
        ModBlocks.register(name + "_trapdoor", properties -> new TrapDoorBlock(kind.blockSetType(), properties),
                properties -> wood(properties).strength(3.0F).noOcclusion().isValidSpawn(Blocks::never));
        ModBlocks.register(name + "_button", properties -> new ButtonBlock(kind.blockSetType(), 30, properties),
                properties -> properties.noCollission().strength(0.5F).pushReaction(PushReaction.DESTROY));
        ModBlocks.register(name + "_pressure_plate", properties -> new PressurePlateBlock(kind.blockSetType(), properties),
                properties -> wood(properties).forceSolidOn().noCollission().strength(0.5F).pushReaction(PushReaction.DESTROY));

        leaves = ModBlocks.register(name + "_leaves", LeavesBlock::new, properties -> properties.mapColor(kind.leavesColor()).strength(0.2F).randomTicks()
                .sound(SoundType.CHERRY_LEAVES).noOcclusion().isValidSpawn(Blocks::ocelotOrParrot).isSuffocating((state, level, pos) -> false)
                .isViewBlocking((state, level, pos) -> false).ignitedByLava().pushReaction(PushReaction.DESTROY).isRedstoneConductor((state, level, pos) -> false));
        TreeGrower grower = new TreeGrower(FurryDimension.id(name).toString(), Optional.empty(),
                Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE, FurryDimension.id(name + "_tree"))), Optional.empty());
        sapling = ModBlocks.register(name + "_sapling", properties -> new SaplingBlock(grower, properties), properties -> properties
                .mapColor(kind.leavesColor()).noCollission().randomTicks().instabreak().sound(SoundType.CHERRY_SAPLING).pushReaction(PushReaction.DESTROY));
        pottedSapling = ModBlocks.registerWithoutItem("potted_" + name + "_sapling",
                properties -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, sapling, properties),
                properties -> properties.instabreak().noOcclusion().pushReaction(PushReaction.DESTROY));

        UnaryOperator<BlockBehaviour.Properties> board = properties -> wood(properties).forceSolidOn().noCollission().strength(1.0F);
        sign = ModBlocks.registerWithoutItem(name + "_sign", properties -> new StandingSignBlock(kind.woodType(), properties), board);
        wallSign = ModBlocks.registerWithoutItem(name + "_wall_sign", properties -> new WallSignBlock(kind.woodType(), properties.lootFrom(sign)), board);
        hangingSign = ModBlocks.registerWithoutItem(name + "_hanging_sign", properties -> new CeilingHangingSignBlock(kind.woodType(), properties), board);
        wallHangingSign = ModBlocks.registerWithoutItem(name + "_wall_hanging_sign",
                properties -> new WallHangingSignBlock(kind.woodType(), properties.lootFrom(hangingSign)), board);
    }

    private BlockBehaviour.Properties wood(BlockBehaviour.Properties properties) {
        return properties.mapColor(kind.woodColor()).instrument(NoteBlockInstrument.BASS).ignitedByLava();
    }
}

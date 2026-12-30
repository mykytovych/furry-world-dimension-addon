package io.github.mykytovych.furrydimension.block;

import io.github.mykytovych.furrydimension.world.BiomeKind;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/** A glowing face in the wall. It shows which mood a statue should have. */
public class MoodMuralBlock extends Block {
    public static final EnumProperty<BiomeKind> MOOD = MoodStatueBlock.MOOD;

    public MoodMuralBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(MOOD, BiomeKind.OWO));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(MOOD);
    }
}

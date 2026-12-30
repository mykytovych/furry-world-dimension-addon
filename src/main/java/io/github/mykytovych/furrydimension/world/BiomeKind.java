package io.github.mykytovych.furrydimension.world;

import io.github.mykytovych.furrydimension.FurryDimension;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;

/** The three moods of the dimension. Each has a biome, a stone and a tree of its own. */
public enum BiomeKind implements StringRepresentable {
    OWO("owo", MapColor.COLOR_PINK, MapColor.TERRACOTTA_PINK, MapColor.TERRACOTTA_MAGENTA),
    UWU("uwu", MapColor.COLOR_ORANGE, MapColor.TERRACOTTA_ORANGE, MapColor.TERRACOTTA_WHITE),
    TOT("tot", MapColor.COLOR_CYAN, MapColor.WARPED_WART_BLOCK, MapColor.TERRACOTTA_CYAN);

    private final String name;
    private final MapColor leavesColor;
    private final MapColor woodColor;
    private final MapColor stoneColor;
    private final BlockSetType blockSetType;
    private final WoodType woodType;

    BiomeKind(String name, MapColor leavesColor, MapColor woodColor, MapColor stoneColor) {
        this.name = name;
        this.leavesColor = leavesColor;
        this.woodColor = woodColor;
        this.stoneColor = stoneColor;
        String id = FurryDimension.id(name).toString();
        blockSetType = BlockSetType.register(new BlockSetType(id, true, true, true, BlockSetType.PressurePlateSensitivity.EVERYTHING,
                SoundType.CHERRY_WOOD, SoundEvents.CHERRY_WOOD_DOOR_CLOSE, SoundEvents.CHERRY_WOOD_DOOR_OPEN,
                SoundEvents.CHERRY_WOOD_TRAPDOOR_CLOSE, SoundEvents.CHERRY_WOOD_TRAPDOOR_OPEN,
                SoundEvents.CHERRY_WOOD_PRESSURE_PLATE_CLICK_OFF, SoundEvents.CHERRY_WOOD_PRESSURE_PLATE_CLICK_ON,
                SoundEvents.CHERRY_WOOD_BUTTON_CLICK_OFF, SoundEvents.CHERRY_WOOD_BUTTON_CLICK_ON));
        woodType = WoodType.register(new WoodType(id, blockSetType, SoundType.CHERRY_WOOD, SoundType.CHERRY_WOOD_HANGING_SIGN,
                SoundEvents.CHERRY_WOOD_FENCE_GATE_CLOSE, SoundEvents.CHERRY_WOOD_FENCE_GATE_OPEN));
    }

    /** The name is used in ids and saves. */
    @Override
    public String getSerializedName() {
        return name;
    }

    public MapColor leavesColor() {
        return leavesColor;
    }

    public MapColor woodColor() {
        return woodColor;
    }

    public MapColor stoneColor() {
        return stoneColor;
    }

    public BlockSetType blockSetType() {
        return blockSetType;
    }

    public WoodType woodType() {
        return woodType;
    }
}

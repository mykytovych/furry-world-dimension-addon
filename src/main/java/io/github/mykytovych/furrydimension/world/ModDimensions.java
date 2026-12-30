package io.github.mykytovych.furrydimension.world;

import io.github.mykytovych.furrydimension.FurryDimension;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public final class ModDimensions {
    public static final ResourceKey<Level> FURRY_DIMENSION = ResourceKey.create(Registries.DIMENSION, FurryDimension.id("furry_dimension"));

    private ModDimensions() {
    }
}

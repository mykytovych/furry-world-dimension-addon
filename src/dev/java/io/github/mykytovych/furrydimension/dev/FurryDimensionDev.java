package io.github.mykytovych.furrydimension.dev;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = "furry_dimension_dev", dist = Dist.CLIENT)
public final class FurryDimensionDev {
    public FurryDimensionDev() {
        NeoForge.EVENT_BUS.register(new ScenarioPlayer());
    }
}

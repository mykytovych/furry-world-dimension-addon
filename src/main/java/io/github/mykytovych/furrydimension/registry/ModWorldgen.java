package io.github.mykytovych.furrydimension.registry;

import io.github.mykytovych.furrydimension.FurryDimension;
import io.github.mykytovych.furrydimension.worldgen.ConfiguredOrePlacement;
import io.github.mykytovych.furrydimension.worldgen.ConfiguredSpreadPlacement;
import io.github.mykytovych.furrydimension.worldgen.CrossedTrunkPlacer;
import io.github.mykytovych.furrydimension.worldgen.ShapedFoliagePlacer;
import io.github.mykytovych.furrydimension.worldgen.ShapedPondFeature;
import io.github.mykytovych.furrydimension.worldgen.SunkenStructure;
import io.github.mykytovych.furrydimension.worldgen.WeepingRockFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Types of worldgen things that the data files refer to. */
public final class ModWorldgen {
    private static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, FurryDimension.MOD_ID);
    private static final DeferredRegister<FoliagePlacerType<?>> FOLIAGE_PLACERS =
            DeferredRegister.create(Registries.FOLIAGE_PLACER_TYPE, FurryDimension.MOD_ID);
    private static final DeferredRegister<TrunkPlacerType<?>> TRUNK_PLACERS = DeferredRegister.create(Registries.TRUNK_PLACER_TYPE, FurryDimension.MOD_ID);
    private static final DeferredRegister<PlacementModifierType<?>> PLACEMENT_MODIFIERS =
            DeferredRegister.create(Registries.PLACEMENT_MODIFIER_TYPE, FurryDimension.MOD_ID);

    public static final DeferredHolder<FoliagePlacerType<?>, FoliagePlacerType<ShapedFoliagePlacer>> SHAPED_FOLIAGE =
            FOLIAGE_PLACERS.register("shaped", () -> new FoliagePlacerType<>(ShapedFoliagePlacer.CODEC));
    public static final DeferredHolder<TrunkPlacerType<?>, TrunkPlacerType<CrossedTrunkPlacer>> CROSSED_TRUNK =
            TRUNK_PLACERS.register("crossed", () -> new TrunkPlacerType<>(CrossedTrunkPlacer.CODEC));
    public static final DeferredHolder<PlacementModifierType<?>, PlacementModifierType<ConfiguredOrePlacement>> CONFIGURED_ORE =
            PLACEMENT_MODIFIERS.register("configured_ore", () -> () -> ConfiguredOrePlacement.CODEC);

    private static final DeferredRegister<StructureType<?>> STRUCTURES = DeferredRegister.create(Registries.STRUCTURE_TYPE, FurryDimension.MOD_ID);
    private static final DeferredRegister<StructurePlacementType<?>> STRUCTURE_PLACEMENTS =
            DeferredRegister.create(Registries.STRUCTURE_PLACEMENT, FurryDimension.MOD_ID);

    public static final DeferredHolder<StructureType<?>, StructureType<SunkenStructure>> SUNKEN_STRUCTURE =
            STRUCTURES.register("sunken", () -> () -> SunkenStructure.CODEC);
    public static final DeferredHolder<StructurePlacementType<?>, StructurePlacementType<ConfiguredSpreadPlacement>> CONFIGURED_SPREAD =
            STRUCTURE_PLACEMENTS.register("configured_spread", () -> () -> ConfiguredSpreadPlacement.CODEC);

    static {
        FEATURES.register("shaped_pond", ShapedPondFeature::new);
        FEATURES.register("weeping_rock", WeepingRockFeature::new);
    }

    private ModWorldgen() {
    }

    public static void register(IEventBus modEventBus) {
        FEATURES.register(modEventBus);
        FOLIAGE_PLACERS.register(modEventBus);
        TRUNK_PLACERS.register(modEventBus);
        PLACEMENT_MODIFIERS.register(modEventBus);
        STRUCTURES.register(modEventBus);
        STRUCTURE_PLACEMENTS.register(modEventBus);
    }
}

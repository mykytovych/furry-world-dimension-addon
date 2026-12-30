package io.github.mykytovych.furrydimension.worldgen;

import com.mojang.serialization.MapCodec;
import io.github.mykytovych.furrydimension.ServerConfig;
import io.github.mykytovych.furrydimension.registry.ModWorldgen;
import java.util.Locale;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Picks vein positions in a chunk using the count and heights from the config, like Furry World does for its own ores. */
public final class ConfiguredOrePlacement extends PlacementModifier {
    public static final MapCodec<ConfiguredOrePlacement> CODEC =
            StringRepresentable.fromEnum(Ore::values).fieldOf("ore").xmap(ConfiguredOrePlacement::new, placement -> placement.ore);

    private final Ore ore;

    private ConfiguredOrePlacement(Ore ore) {
        this.ore = ore;
    }

    @Override
    public Stream<BlockPos> getPositions(PlacementContext context, RandomSource random, BlockPos pos) {
        int first = ore.config.minY.get();
        int second = ore.config.maxY.get();
        int minY = Math.min(first, second);
        int range = Math.max(first, second) - minY;
        int half = range / 2;
        return IntStream.range(0, ore.veins.get()).mapToObj(i -> new BlockPos(
                pos.getX() + random.nextInt(16),
                // The sum of two rolls makes the middle of the range the most common height.
                minY + random.nextInt(half + 1) + random.nextInt(range - half + 1),
                pos.getZ() + random.nextInt(16)));
    }

    @Override
    public PlacementModifierType<?> type() {
        return ModWorldgen.CONFIGURED_ORE.get();
    }

    private enum Ore implements StringRepresentable {
        MARSHMALLOW(ServerConfig.MARSHMALLOW_ORE),
        IRON(ServerConfig.IRON_ORE),
        REDSTONE(ServerConfig.REDSTONE_ORE),
        LAPIS(ServerConfig.LAPIS_ORE),
        EMERALD(ServerConfig.EMERALD_ORE),
        OWONITE(ServerConfig.OWONITE_ORE),
        OWONITE_ELSEWHERE(ServerConfig.OWONITE_ORE, ServerConfig.OWONITE_ORE.veinsElsewhere),
        UWUNITE(ServerConfig.UWUNITE_ORE),
        UWUNITE_ELSEWHERE(ServerConfig.UWUNITE_ORE, ServerConfig.UWUNITE_ORE.veinsElsewhere),
        TOTONITE(ServerConfig.TOTONITE_ORE),
        TOTONITE_ELSEWHERE(ServerConfig.TOTONITE_ORE, ServerConfig.TOTONITE_ORE.veinsElsewhere);

        private final ServerConfig.Ore config;
        private final ModConfigSpec.IntValue veins;

        Ore(ServerConfig.Ore config) {
            this(config, config.veinsPerChunk);
        }

        Ore(ServerConfig.Ore config, ModConfigSpec.IntValue veins) {
            this.config = config;
            this.veins = veins;
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }
}

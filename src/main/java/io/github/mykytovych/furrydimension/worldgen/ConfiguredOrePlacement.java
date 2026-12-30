package io.github.mykytovych.furrydimension.worldgen;

import com.mojang.serialization.MapCodec;
import io.github.mykytovych.furrydimension.ServerConfig;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.InclusiveRange;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Picks vein positions in a chunk using the count and heights from the config, like Furry World does for its own ores. */
public final class ConfiguredOrePlacement implements PlacementModifier {
    public static final MapCodec<ConfiguredOrePlacement> CODEC =
            StringRepresentable.fromEnum(Ore::values).fieldOf("ore").xmap(ConfiguredOrePlacement::new, placement -> placement.ore);

    private final Ore ore;

    private ConfiguredOrePlacement(Ore ore) {
        this.ore = ore;
    }

    @Override
    public void modify(PlacementContext context, RandomSource random, BlockPos pos, Consumer<BlockPos> output) {
        int first = ore.config.minY.get();
        int second = ore.config.maxY.get();
        int minY = Math.min(first, second);
        int range = Math.max(first, second) - minY;
        int half = range / 2;
        for (int i = 0; i < ore.veins.get(); i++) {
            output.accept(new BlockPos(
                    pos.getX() + random.nextInt(16),
                    // The sum of two rolls makes the middle of the range the most common height.
                    minY + random.nextInt(half + 1) + random.nextInt(range - half + 1),
                    pos.getZ() + random.nextInt(16)));
        }
    }

    /** The veins of a chunk may start anywhere in it. */
    @Override
    public InclusiveRange<Integer> modifyXzDomain(InclusiveRange<Integer> inputDomain) {
        return new InclusiveRange<>(inputDomain.minInclusive(), inputDomain.maxInclusive() + 15);
    }

    @Override
    public MapCodec<ConfiguredOrePlacement> codec() {
        return CODEC;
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

package io.github.mykytovych.furrydimension.worldgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.mykytovych.furrydimension.ServerConfig;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.core.Vec3i;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;

/** The vanilla random spread, but the distances between dungeons come from the config. */
public class ConfiguredSpreadPlacement extends RandomSpreadStructurePlacement {
    public static final MapCodec<ConfiguredSpreadPlacement> CODEC = RecordCodecBuilder.mapCodec(instance -> placementCodec(instance)
            .and(StringRepresentable.fromEnum(Dungeon::values).fieldOf("dungeon").forGetter(placement -> placement.dungeon))
            .apply(instance, ConfiguredSpreadPlacement::new));

    /** The game wants the codec of the vanilla class here. */
    @SuppressWarnings("unchecked")
    private static final MapCodec<RandomSpreadStructurePlacement> ERASED_CODEC =
            (MapCodec<RandomSpreadStructurePlacement>) (MapCodec<? extends RandomSpreadStructurePlacement>) CODEC;

    private final Dungeon dungeon;

    public ConfiguredSpreadPlacement(Vec3i locateOffset, FrequencyReductionMethod frequencyReductionMethod, float frequency, int salt,
            Optional<ExclusionZone> exclusionZone, Dungeon dungeon) {
        // The spacing and separation given here are never used, see the overrides below.
        super(locateOffset, frequencyReductionMethod, frequency, salt, exclusionZone, 1, 0, RandomSpreadType.LINEAR);
        this.dungeon = dungeon;
    }

    @Override
    public int spacing() {
        return dungeon.config.spacing.get();
    }

    @Override
    public int separation() {
        return Math.min(dungeon.config.separation.get(), spacing() - 1);
    }

    @Override
    public ChunkPos getPotentialStructureChunk(long seed, int chunkX, int chunkZ) {
        return new RandomSpreadStructurePlacement(spacing(), separation(), spreadType(), salt()).getPotentialStructureChunk(seed, chunkX, chunkZ);
    }

    @Override
    public MapCodec<RandomSpreadStructurePlacement> codec() {
        return ERASED_CODEC;
    }

    public enum Dungeon implements StringRepresentable {
        WOLF_DEN(ServerConfig.WOLF_DENS),
        TEMPLE_OF_TEARS(ServerConfig.TEMPLES_OF_TEARS),
        CAPTURED_SETTLEMENT(ServerConfig.CAPTURED_SETTLEMENTS);

        private final ServerConfig.Spread config;

        Dungeon(ServerConfig.Spread config) {
            this.config = config;
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }
}

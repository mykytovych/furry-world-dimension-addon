package io.github.mykytovych.furrydimension;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Numbers of the mod that players can change. */
public final class ServerConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    static {
        BUILDER.comment("Ores of the furry dimension. Changes only affect newly generated chunks.",
                "Veins appear between min_y and max_y, most often in the middle.").push("ores");
    }

    public static final Ore MARSHMALLOW_ORE = new Ore("marshmallow", "Fiery marshmallow, the local coal.", 22, 0, 140);
    public static final Ore IRON_ORE = new Ore("iron", "Iron.", 12, -48, 90);
    public static final Ore REDSTONE_ORE = new Ore("redstone", "Redstone.", 8, -64, 24);
    public static final Ore LAPIS_ORE = new Ore("lapis", "Lapis lazuli.", 4, -64, 64);
    public static final Ore EMERALD_ORE = new Ore("emerald", "Emeralds. Their veins are tiny.", 6, -32, 110);
    public static final MineralOre OWONITE_ORE = new MineralOre("owonite", "Owonite. Its home is the OwO biome.", 12, 4, -64, 70);
    public static final MineralOre UWUNITE_ORE = new MineralOre("uwunite", "UwUnite. Its home is the UwU biome.", 5, 2, -64, 40);
    public static final MineralOre TOTONITE_ORE = new MineralOre("totonite", "ToTonite. Its home is the ToT biome. Here it does not need any water nearby.", 12, 4, -64, 62);

    static {
        BUILDER.pop();
        BUILDER.comment("The portal to the furry dimension.").push("portal");
    }

    public static final ModConfigSpec.IntValue PORTAL_DELAY = BUILDER
            .comment("How many ticks a player has to stand in the portal. 20 ticks are a second. In creative mode it is always 1.")
            .defineInRange("delay", 60, 1, 1200);

    public static final ModConfigSpec.IntValue PORTAL_SEARCH_RADIUS = BUILDER
            .comment("A portal leads to an existing one on the other side if it is not farther away than this many blocks. Otherwise a new one appears.")
            .defineInRange("search_radius", 64, 8, 128);

    static {
        BUILDER.pop();
        BUILDER.comment("Dungeons. Changes of the distances only affect newly generated chunks.").push("dungeons");
    }

    public static final Spread WOLF_DENS = new Spread("wolf_dens", "Dens of barbarian wolves.", 24, 8);
    public static final Spread TEMPLES_OF_TEARS = new Spread("temples_of_tears", "Flooded temples in the ToT biome.", 14, 5);
    public static final Spread CAPTURED_SETTLEMENTS = new Spread("captured_settlements", "Settlements that barbarian wolves have taken.", 24, 8);

    static {
        BUILDER.pop();
        BUILDER.comment("The chieftain of the barbarians and his horn. Changes of his strength apply when he is loaded again.").push("chieftain");
    }

    public static final ModConfigSpec.IntValue CHIEFTAIN_HEALTH = BUILDER
            .comment("His health. A player has 20.")
            .defineInRange("health", 120, 1, 1024);

    public static final ModConfigSpec.IntValue CHIEFTAIN_DAMAGE = BUILDER
            .comment("The damage of his club on normal difficulty.")
            .defineInRange("damage", 8, 0, 100);

    public static final ModConfigSpec.IntValue CHIEFTAIN_PACK_SIZE = BUILDER
            .comment("How many wolves come when he howls. He does it twice in a fight.")
            .defineInRange("pack_size", 2, 0, 16);

    public static final ModConfigSpec.IntValue HORN_RADIUS = BUILDER
            .comment("How far away, in blocks, wolves are afraid of the horn.")
            .defineInRange("horn_radius", 24, 1, 64);

    public static final ModConfigSpec.IntValue HORN_DURATION = BUILDER
            .comment("How many seconds wolves stay slow and weak.")
            .defineInRange("horn_duration", 15, 1, 600);

    public static final ModConfigSpec.IntValue HORN_COOLDOWN = BUILDER
            .comment("How many seconds a player has to wait before blowing the horn again.")
            .defineInRange("horn_cooldown", 60, 0, 3600);

    static {
        BUILDER.pop();
        BUILDER.comment("The Comforting Tear from the temples.").push("comforting_tear");
    }

    public static final ModConfigSpec.IntValue TEAR_HEALING = BUILDER
            .comment("How many seconds of Regeneration II it gives.")
            .defineInRange("healing", 6, 1, 600);

    public static final ModConfigSpec.IntValue TEAR_BREATHING = BUILDER
            .comment("How many seconds of Water Breathing it gives.")
            .defineInRange("water_breathing", 60, 1, 3600);

    public static final ModConfigSpec.IntValue TEAR_COOLDOWN = BUILDER
            .comment("How many seconds a player has to wait before the next use.")
            .defineInRange("cooldown", 90, 0, 3600);

    static {
        BUILDER.pop();
        BUILDER.comment("Residents that wolves keep in captured settlements.").push("captives");
    }

    public static final ModConfigSpec.IntValue CAPTIVE_GUARD_RADIUS = BUILDER
            .comment("A captive cannot be freed while a wolf is closer than this many blocks.")
            .defineInRange("guard_radius", 32, 0, 128);

    public static final ModConfigSpec.IntValue CAPTIVE_REPUTATION = BUILDER
            .comment("Reputation in his settlement for every freed captive.")
            .defineInRange("reputation", 15, 0, 1000);

    static {
        BUILDER.pop();
    }

    static final ModConfigSpec SPEC = BUILDER.build();

    private ServerConfig() {
    }

    /** How far apart structures of one kind are. */
    public static final class Spread {
        public final ModConfigSpec.IntValue spacing;
        public final ModConfigSpec.IntValue separation;

        private Spread(String name, String comment, int average, int smallest) {
            BUILDER.comment(comment).push(name);
            spacing = BUILDER.comment("Average distance between them, in chunks. Many places are too steep or wet, so they are rarer than this.")
                    .worldRestart().defineInRange("spacing", average, 4, 4096);
            separation = BUILDER.comment("Smallest distance between them, in chunks. It has to be lower than spacing.").worldRestart()
                    .defineInRange("separation", smallest, 0, 4095);
            BUILDER.pop();
        }
    }

    /** How often an ore appears and where. */
    public static class Ore {
        public final ModConfigSpec.IntValue veinsPerChunk;
        public final ModConfigSpec.IntValue minY;
        public final ModConfigSpec.IntValue maxY;

        private Ore(String name, String comment, int veins, int low, int high) {
            BUILDER.comment(comment).push(name);
            veinsPerChunk = BUILDER.comment("How many veins there are in a chunk. 0 turns the ore off.").defineInRange("veins_per_chunk", veins, 0, 128);
            minY = BUILDER.comment("The lowest place.").defineInRange("min_y", low, -64, 319);
            maxY = BUILDER.comment("The highest place.").defineInRange("max_y", high, -64, 319);
            BUILDER.pop();
        }
    }

    /** An ore that has a home biome and is rarer in the others. */
    public static final class MineralOre extends Ore {
        public final ModConfigSpec.IntValue veinsElsewhere;

        private MineralOre(String name, String comment, int veins, int elsewhere, int low, int high) {
            super(name, comment, veins, low, high);
            BUILDER.push(name);
            veinsElsewhere = BUILDER.comment("How many veins there are in a chunk of the other two biomes. 0 keeps the ore at home.")
                    .defineInRange("veins_per_chunk_elsewhere", elsewhere, 0, 128);
            BUILDER.pop();
        }
    }
}

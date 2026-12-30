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
    public static final Ore OWONITE_ORE = new Ore("owonite", "Owonite in OwO stone.", 12, -64, 70);
    public static final Ore UWUNITE_ORE = new Ore("uwunite", "UwUnite in UwU stone.", 5, -64, 40);
    public static final Ore TOTONITE_ORE = new Ore("totonite", "ToTonite in ToT stone. Here it does not need any water nearby.", 12, -64, 62);

    static {
        BUILDER.pop();
    }

    static final ModConfigSpec SPEC = BUILDER.build();

    private ServerConfig() {
    }

    /** How often an ore appears and where. */
    public static final class Ore {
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
}

package io.github.mykytovych.furrydimension.registry;

import io.github.mykytovych.furrydimension.FurryDimension;
import io.github.mykytovych.furrydimension.world.BiomeKind;
import java.util.function.Supplier;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;

/** The game keeps kinds of boats in an enum. NeoForge adds ours to it, see META-INF/enumextensions.json. */
public final class BoatTypes {
    public static final EnumProxy<Boat.Type> OWO = create(BiomeKind.OWO);
    public static final EnumProxy<Boat.Type> UWU = create(BiomeKind.UWU);
    public static final EnumProxy<Boat.Type> TOT = create(BiomeKind.TOT);

    private BoatTypes() {
    }

    private static EnumProxy<Boat.Type> create(BiomeKind kind) {
        Supplier<Block> planks = () -> ModBlocks.WOODS.get(kind).planks.get();
        return new EnumProxy<>(Boat.Type.class, planks, FurryDimension.id(kind.getSerializedName()).toString(),
                (Supplier<?>) () -> ModItems.BOATS.get(kind).get(), (Supplier<?>) () -> ModItems.CHEST_BOATS.get(kind).get(),
                (Supplier<?>) () -> Items.STICK, false);
    }

    static Boat.Type of(BiomeKind kind) {
        return switch (kind) {
            case OWO -> OWO.getValue();
            case UWU -> UWU.getValue();
            case TOT -> TOT.getValue();
        };
    }
}

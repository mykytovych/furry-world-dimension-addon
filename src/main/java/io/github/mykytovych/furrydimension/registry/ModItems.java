package io.github.mykytovych.furrydimension.registry;

import io.github.mykytovych.furrydimension.FurryDimension;
import io.github.mykytovych.furrydimension.item.ChieftainHornItem;
import io.github.mykytovych.furrydimension.item.ComfortingTearItem;
import io.github.mykytovych.furrydimension.world.BiomeKind;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SignItem;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FurryDimension.MOD_ID);

    public static final DeferredItem<Item> FIERY_MARSHMALLOW = ITEMS.registerSimpleItem("fiery_marshmallow");
    public static final DeferredItem<StandingAndWallBlockItem> MARSHMALLOW_TORCH = ITEMS.registerItem("marshmallow_torch",
            properties -> new StandingAndWallBlockItem(ModBlocks.MARSHMALLOW_TORCH.get(), ModBlocks.MARSHMALLOW_WALL_TORCH.get(), properties, Direction.DOWN));

    public static final Map<BiomeKind, DeferredItem<BoatItem>> BOATS = new EnumMap<>(BiomeKind.class);
    public static final Map<BiomeKind, DeferredItem<BoatItem>> CHEST_BOATS = new EnumMap<>(BiomeKind.class);

    static {
        for (BiomeKind kind : BiomeKind.values()) {
            String name = kind.getSerializedName();
            ITEMS.registerItem(name + "_sign", properties -> new SignItem(properties.stacksTo(16), wood(kind).sign.get(), wood(kind).wallSign.get()));
            ITEMS.registerItem(name + "_hanging_sign",
                    properties -> new HangingSignItem(wood(kind).hangingSign.get(), wood(kind).wallHangingSign.get(), properties.stacksTo(16)));
            BOATS.put(kind, ITEMS.registerItem(name + "_boat", properties -> new BoatItem(false, BoatTypes.of(kind), properties.stacksTo(1))));
            CHEST_BOATS.put(kind, ITEMS.registerItem(name + "_chest_boat", properties -> new BoatItem(true, BoatTypes.of(kind), properties.stacksTo(1))));
        }
    }

    public static final DeferredItem<ChieftainHornItem> CHIEFTAIN_HORN = ITEMS.registerItem("chieftain_horn",
            properties -> new ChieftainHornItem(properties.stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredItem<ComfortingTearItem> COMFORTING_TEAR = ITEMS.registerItem("comforting_tear",
            properties -> new ComfortingTearItem(properties.stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredItem<DeferredSpawnEggItem> CHIEFTAIN_SPAWN_EGG = ITEMS.registerItem("barbarian_chieftain_spawn_egg",
            properties -> new DeferredSpawnEggItem(ModEntities.BARBARIAN_CHIEFTAIN, 0x2B2A33, 0xC0392B, properties));

    private ModItems() {
    }

    private static WoodBlocks wood(BiomeKind kind) {
        return ModBlocks.WOODS.get(kind);
    }
}

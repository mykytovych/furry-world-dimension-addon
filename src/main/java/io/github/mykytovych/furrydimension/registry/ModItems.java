package io.github.mykytovych.furrydimension.registry;

import io.github.mykytovych.furrydimension.FurryDimension;
import io.github.mykytovych.furrydimension.item.ChieftainHornItem;
import io.github.mykytovych.furrydimension.item.ComfortingTearItem;
import io.github.mykytovych.furrydimension.world.BiomeKind;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FurryDimension.MOD_ID);

    public static final DeferredItem<Item> FIERY_MARSHMALLOW = ITEMS.registerSimpleItem("fiery_marshmallow",
            properties -> properties.cookingFuel(ContextIntProviders.COOKING_TIME_COAL));
    public static final DeferredItem<StandingAndWallBlockItem> MARSHMALLOW_TORCH = ITEMS.registerItem("marshmallow_torch",
            properties -> new StandingAndWallBlockItem(ModBlocks.MARSHMALLOW_TORCH.get(), ModBlocks.MARSHMALLOW_WALL_TORCH.get(), Direction.DOWN, properties),
            Item.Properties::useBlockDescriptionPrefix);

    public static final Map<BiomeKind, DeferredItem<BoatItem>> BOATS = new EnumMap<>(BiomeKind.class);
    public static final Map<BiomeKind, DeferredItem<BoatItem>> CHEST_BOATS = new EnumMap<>(BiomeKind.class);

    static {
        for (BiomeKind kind : BiomeKind.values()) {
            String name = kind.getSerializedName();
            ITEMS.registerItem(name + "_sign",
                    properties -> new StandingAndWallBlockItem(wood(kind).sign.get(), wood(kind).wallSign.get(), Direction.DOWN, properties),
                    properties -> properties.useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE).stacksTo(16).signText());
            ITEMS.registerItem(name + "_hanging_sign",
                    properties -> new HangingSignItem(wood(kind).hangingSign.get(), wood(kind).wallHangingSign.get(), properties),
                    properties -> properties.useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_HANGING_SIGNS).stacksTo(16).signText());
            BOATS.put(kind, registerBoat(name + "_boat", ModEntities.BOATS.get(kind)));
            CHEST_BOATS.put(kind, registerBoat(name + "_chest_boat", ModEntities.CHEST_BOATS.get(kind)));
        }
    }

    public static final DeferredItem<ChieftainHornItem> CHIEFTAIN_HORN = ITEMS.registerItem("chieftain_horn",
            ChieftainHornItem::new, properties -> properties.stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<ComfortingTearItem> COMFORTING_TEAR = ITEMS.registerItem("comforting_tear",
            ComfortingTearItem::new, properties -> properties.stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<SpawnEggItem> CHIEFTAIN_SPAWN_EGG = ITEMS.registerItem("barbarian_chieftain_spawn_egg",
            SpawnEggItem::new, properties -> properties.spawns(ModEntities.BARBARIAN_CHIEFTAIN.get()));

    private ModItems() {
    }

    private static DeferredItem<BoatItem> registerBoat(String name, Supplier<? extends EntityType<? extends AbstractBoat>> type) {
        return ITEMS.registerItem(name, BoatItem::new, properties -> properties.cookingFuel(ContextIntProviders.COOKING_TIME_BOATS).stacksTo(1)
                .spawns(type.get()).dispensed(DispenseBehaviorIds.BOAT));
    }

    private static WoodBlocks wood(BiomeKind kind) {
        return ModBlocks.WOODS.get(kind);
    }
}

package io.github.mykytovych.furrydimension.registry;

import io.github.mykytovych.furrydimension.FurryDimension;
import io.github.mykytovych.furrydimension.entity.ChieftainEntity;
import io.github.mykytovych.furrydimension.world.BiomeKind;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.entity.vehicle.boat.ChestBoat;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, FurryDimension.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<ChieftainEntity>> BARBARIAN_CHIEFTAIN = ENTITY_TYPES.register("barbarian_chieftain",
            id -> EntityType.Builder.of(ChieftainEntity::new, MobCategory.MONSTER).sized(0.95F, 2.6F).eyeHeight(2.2F).clientTrackingRange(10)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));

    public static final Map<BiomeKind, DeferredHolder<EntityType<?>, EntityType<Boat>>> BOATS = new EnumMap<>(BiomeKind.class);
    public static final Map<BiomeKind, DeferredHolder<EntityType<?>, EntityType<ChestBoat>>> CHEST_BOATS = new EnumMap<>(BiomeKind.class);

    static {
        for (BiomeKind kind : BiomeKind.values()) {
            String name = kind.getSerializedName();
            BOATS.put(kind, registerBoat(name + "_boat", (type, level) -> new Boat(type, level, () -> ModItems.BOATS.get(kind).get())));
            CHEST_BOATS.put(kind, registerBoat(name + "_chest_boat", (type, level) -> new ChestBoat(type, level, () -> ModItems.CHEST_BOATS.get(kind).get())));
        }
    }

    private ModEntities() {
    }

    /** The numbers are those of vanilla boats. */
    private static <T extends AbstractBoat> DeferredHolder<EntityType<?>, EntityType<T>> registerBoat(String name, EntityType.EntityFactory<T> factory) {
        return ENTITY_TYPES.register(name, id -> EntityType.Builder.of(factory, MobCategory.MISC).noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F)
                .clientTrackingRange(10).build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    }

    public static void createAttributes(EntityAttributeCreationEvent event) {
        event.put(BARBARIAN_CHIEFTAIN.get(), ChieftainEntity.createAttributes().build());
    }
}

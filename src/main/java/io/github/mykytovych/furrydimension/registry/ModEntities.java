package io.github.mykytovych.furrydimension.registry;

import io.github.mykytovych.furrydimension.FurryDimension;
import io.github.mykytovych.furrydimension.entity.ChieftainEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, FurryDimension.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<ChieftainEntity>> BARBARIAN_CHIEFTAIN = ENTITY_TYPES.register("barbarian_chieftain",
            () -> EntityType.Builder.of(ChieftainEntity::new, MobCategory.MONSTER).sized(0.95F, 2.6F).eyeHeight(2.2F).clientTrackingRange(10)
                    .build("barbarian_chieftain"));

    private ModEntities() {
    }

    public static void createAttributes(EntityAttributeCreationEvent event) {
        event.put(BARBARIAN_CHIEFTAIN.get(), ChieftainEntity.createAttributes().build());
    }
}

package io.github.mykytovych.furrydimension.registry;

import com.mojang.serialization.MapCodec;
import io.github.mykytovych.furrydimension.FurryDimension;
import io.github.mykytovych.furrydimension.loot.ReplaceItemsModifier;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModLootModifiers {
    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, FurryDimension.MOD_ID);

    static {
        TYPES.register("replace_items", () -> ReplaceItemsModifier.CODEC);
    }

    private ModLootModifiers() {
    }
}

package io.github.mykytovych.furrydimension;

import com.mojang.logging.LogUtils;
import io.github.mykytovych.furrydimension.registry.ModBlocks;
import io.github.mykytovych.furrydimension.registry.ModCreativeTabs;
import io.github.mykytovych.furrydimension.registry.ModEntities;
import io.github.mykytovych.furrydimension.registry.ModItems;
import io.github.mykytovych.furrydimension.registry.ModLootModifiers;
import io.github.mykytovych.furrydimension.registry.ModPoiTypes;
import io.github.mykytovych.furrydimension.registry.ModTriggers;
import io.github.mykytovych.furrydimension.registry.ModWorldgen;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(FurryDimension.MOD_ID)
public final class FurryDimension {
    public static final String MOD_ID = "furry_dimension";
    public static final Logger LOGGER = LogUtils.getLogger();

    public FurryDimension(IEventBus modEventBus, ModContainer modContainer) {
        ModBlocks.BLOCKS.register(modEventBus);
        ModEntities.ENTITY_TYPES.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModCreativeTabs.TABS.register(modEventBus);
        ModPoiTypes.TYPES.register(modEventBus);
        ModLootModifiers.TYPES.register(modEventBus);
        ModTriggers.TYPES.register(modEventBus);
        ModWorldgen.register(modEventBus);
        modEventBus.addListener(ModEntities::createAttributes);
        modEventBus.addListener(ModBlocks::addSignsToBlockEntities);
        modEventBus.addListener(ModBlocks::setUpBlocks);

        modContainer.registerConfig(ModConfig.Type.SERVER, ServerConfig.SPEC);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}

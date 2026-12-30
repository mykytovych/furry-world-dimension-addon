package io.github.mykytovych.furrydimension;

import com.mojang.logging.LogUtils;
import io.github.mykytovych.furrydimension.registry.ModBlocks;
import io.github.mykytovych.furrydimension.registry.ModCreativeTabs;
import io.github.mykytovych.furrydimension.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(FurryDimension.MOD_ID)
public final class FurryDimension {
    public static final String MOD_ID = "furry_dimension";
    public static final Logger LOGGER = LogUtils.getLogger();

    public FurryDimension(IEventBus modEventBus) {
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModCreativeTabs.TABS.register(modEventBus);
        modEventBus.addListener(ModBlocks::addSignsToBlockEntities);
        modEventBus.addListener(ModBlocks::setUpBlocks);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}

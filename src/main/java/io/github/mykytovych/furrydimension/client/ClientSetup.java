package io.github.mykytovych.furrydimension.client;

import io.github.mykytovych.furrydimension.FurryDimension;
import io.github.mykytovych.furrydimension.registry.ModEntities;
import io.github.mykytovych.furrydimension.world.BiomeKind;
import net.minecraft.client.renderer.Sheets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = FurryDimension.MOD_ID, value = Dist.CLIENT)
final class ClientSetup {
    private ClientSetup() {
    }

    @SubscribeEvent
    static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.BARBARIAN_CHIEFTAIN.get(), ChieftainRenderer::new);
    }

    @SubscribeEvent
    static void onSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (BiomeKind kind : BiomeKind.values()) {
                Sheets.addWoodType(kind.woodType());
            }
        });
    }
}

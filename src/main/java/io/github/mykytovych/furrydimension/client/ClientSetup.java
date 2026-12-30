package io.github.mykytovych.furrydimension.client;

import io.github.mykytovych.furrydimension.FurryDimension;
import io.github.mykytovych.furrydimension.registry.ModEntities;
import io.github.mykytovych.furrydimension.world.BiomeKind;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;

@Mod(value = FurryDimension.MOD_ID, dist = Dist.CLIENT)
public final class ClientSetup {
    private static final DependentDeferredRegister.EntityRenderers RENDERERS = DependentDeferredRegister.createEntityRenderers(FurryDimension.MOD_ID);

    static {
        RENDERERS.registerRenderer(ModEntities.BARBARIAN_CHIEFTAIN, ChieftainRenderer::new);
        for (BiomeKind kind : BiomeKind.values()) {
            RENDERERS.registerRenderer(ModEntities.BOATS.get(kind), context -> new FurryBoatRenderer(context, ModelLayers.CHERRY_BOAT, "boat/", kind));
            RENDERERS.registerRenderer(ModEntities.CHEST_BOATS.get(kind),
                    context -> new FurryBoatRenderer(context, ModelLayers.CHERRY_CHEST_BOAT, "chest_boat/", kind));
        }
    }

    public ClientSetup(IEventBus modEventBus) {
        RENDERERS.register(modEventBus);
    }
}

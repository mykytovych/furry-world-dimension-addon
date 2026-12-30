package io.github.mykytovych.furrydimension.client;

import io.github.mykytovych.furrydimension.FurryDimension;
import io.github.mykytovych.furrydimension.entity.ChieftainEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/** A big wolf with a crown and a cape. He moves like the others, so the animations are those of Furry World. */
class ChieftainRenderer extends GeoEntityRenderer<ChieftainEntity> {
    private static final float SCALE = 1.35F;

    ChieftainRenderer(EntityRendererProvider.Context context) {
        super(context, new Model());
        withScale(SCALE);
        shadowRadius = 0.7F;
    }

    private static final class Model extends DefaultedEntityGeoModel<ChieftainEntity> {
        private static final ResourceLocation ANIMATIONS = ResourceLocation.fromNamespaceAndPath("furry_world", "animations/entity/wolf.animation.json");

        private Model() {
            super(FurryDimension.id("barbarian_chieftain"), "head");
        }

        @Override
        public ResourceLocation getAnimationResource(ChieftainEntity chieftain) {
            return ANIMATIONS;
        }
    }
}

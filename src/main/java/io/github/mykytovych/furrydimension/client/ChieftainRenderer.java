package io.github.mykytovych.furrydimension.client;

import com.geckolib.constant.DefaultAnimations;
import com.geckolib.model.DefaultedEntityGeoModel;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import io.github.mykytovych.furrydimension.FurryDimension;
import io.github.mykytovych.furrydimension.entity.ChieftainEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

/** A big wolf with a crown and a cape. He moves like the others, so the animations are those of Furry World. */
class ChieftainRenderer<R extends LivingEntityRenderState & GeoRenderState> extends GeoEntityRenderer<ChieftainEntity, R> {
    private static final float SCALE = 1.35F;

    ChieftainRenderer(EntityRendererProvider.Context context) {
        super(context, new DefaultedEntityGeoModel<ChieftainEntity>(FurryDimension.id("barbarian_chieftain"))
                .withAltAnimations(Identifier.fromNamespaceAndPath("furry_world", "wolf")));
        withScale(SCALE);
        shadowRadius = 0.7F;
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<R> renderPass, BoneSnapshots bones) {
        DefaultAnimations.hardcodedHeadRotation(renderPass, bones, "head");
    }
}

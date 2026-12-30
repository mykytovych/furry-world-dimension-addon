package io.github.mykytovych.furrydimension.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.mykytovych.furrydimension.FurryDimension;
import io.github.mykytovych.furrydimension.world.BiomeKind;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.boat.BoatModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.AbstractBoatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Unit;

/** The vanilla boat, but with a texture of ours. The vanilla renderer takes the texture from the name of the model. */
class FurryBoatRenderer extends AbstractBoatRenderer {
    private final Model.Simple waterPatchModel;
    private final EntityModel<BoatRenderState> model;

    FurryBoatRenderer(EntityRendererProvider.Context context, ModelLayerLocation vanillaModel, String folder, BiomeKind kind) {
        super(context, FurryDimension.id("textures/entity/" + folder + kind.getSerializedName() + ".png"));
        waterPatchModel = new Model.Simple(context.bakeLayer(ModelLayers.BOAT_WATER_PATCH), texture -> RenderTypes.waterMask());
        model = new BoatModel(context.bakeLayer(vanillaModel));
    }

    @Override
    protected EntityModel<BoatRenderState> model() {
        return model;
    }

    @Override
    protected void submitTypeAdditions(BoatRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords) {
        if (!state.isUnderWater) {
            submitNodeCollector.submitModel(waterPatchModel, Unit.INSTANCE, poseStack, texture, lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        }
    }
}

package com.salo.visuals.client;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

public class BikeFeatureRenderer extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    private final ModelPart bike;

    public BikeFeatureRenderer(PlayerEntityRenderer renderer, ModelPart bike) {
        super(renderer);
        this.bike = bike;
    }

    @Override
    public void render(PlayerEntityRenderState state, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        if (!ModConfig.get().bike) return;

        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
        matrices.translate(0.0, 0.0, 0.25);
        matrices.scale(1.35F, 1.35F, 1.35F);

        // Трюк: сальто в воздухе (клавиша G)
        if (BikeClientState.flipTicks > 0) {
            float p = 1.0F - BikeClientState.flipTicks / 20.0F;
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-360.0F * p));
        }

        // Колёса крутятся, когда идёшь
        float spin = state.limbFrequency * 6.2831F;
        bike.getChild("wheelFront").roll = spin;
        bike.getChild("wheelBack").roll = spin;

        bike.render(matrices,
            vertexConsumers.getBuffer(RenderLayer.getEntitySolid(Identifier.of("salo", "textures/entity/bike.png"))),
            light, 0, 0xFFFFFFFF);

        matrices.pop();
    }
}

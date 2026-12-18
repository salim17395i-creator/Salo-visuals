package com.salo.visuals.client;

import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;

public class BikeModel {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Identifier.of("salo", "bike"), "main");

    public static TexturedModelData createBodyLayer() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();

        root.addChild("frame", ModelPartBuilder.create().uv(0, 0)
            .cuboid(-1.5F, 3.0F, -7.0F, 3.0F, 1.5F, 14.0F), ModelTransform.NONE);
        root.addChild("seat", ModelPartBuilder.create().uv(0, 16)
            .cuboid(-2.0F, 4.5F, -6.5F, 4.0F, 1.5F, 5.0F), ModelTransform.NONE);
        root.addChild("column", ModelPartBuilder.create().uv(20, 4)
            .cuboid(-0.5F, 6.0F, 6.5F, 1.0F, 3.0F, 1.0F), ModelTransform.NONE);
        root.addChild("handle", ModelPartBuilder.create().uv(20, 0)
            .cuboid(-3.0F, 8.5F, 6.5F, 6.0F, 1.0F, 1.0F), ModelTransform.NONE);

        root.addChild("wheelFront", ModelPartBuilder.create().uv(0, 22)
            .cuboid(-0.5F, -4.0F, -0.5F, 1.0F, 8.0F, 1.0F), ModelTransform.pivot(0.0F, 4.0F, 7.0F));
        root.addChild("wheelBack", ModelPartBuilder.create().uv(4, 22)
            .cuboid(-0.5F, -4.0F, -0.5F, 1.0F, 8.0F, 1.0F), ModelTransform.pivot(0.0F, 4.0F, -7.0F));

        return TexturedModelData.of(data, 64, 32);
    }
}

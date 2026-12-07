package com.example.bossbeetle.client;

import com.example.bossbeetle.BeetleCarEntity;
import com.example.bossbeetle.BossBeetleMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Rhinoceros-beetle shaped car. UV grid is 128x128 (texture PNG is 1024x1024). Front = -z. */
public class BeetleCarModel extends EntityModel<BeetleCarEntity> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(BossBeetleMod.MOD_ID, "beetle_car"), "main");

    private static final float[] LEG_Z = {-7f, 2f, 11f};
    private final ModelPart root;
    private final ModelPart[] legs = new ModelPart[6];   // 0-2 right, 3-5 left

    public BeetleCarModel(ModelPart root) {
        this.root = root;
        for (int i = 0; i < 3; i++) {
            legs[i] = root.getChild("right_leg_" + i);
            legs[i + 3] = root.getChild("left_leg_" + i);
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        r.addOrReplaceChild("shell", CubeListBuilder.create().texOffs(0, 0).addBox(-10f, -9f, -13f, 20f, 9f, 26f), PartPose.offset(0f, 8f, 2f));
        r.addOrReplaceChild("underbody", CubeListBuilder.create().texOffs(0, 36).addBox(-9f, 0f, -12f, 18f, 6f, 24f), PartPose.offset(0f, 8f, 2f));
        r.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 67).addBox(-6f, -3.5f, -10f, 12f, 7f, 10f), PartPose.offset(0f, 9f, -9f));
        r.addOrReplaceChild("horn", CubeListBuilder.create().texOffs(48, 67).addBox(-1.5f, -1.5f, -14f, 3f, 3f, 14f),
                PartPose.offsetAndRotation(0f, 6f, -18f, -0.5f, 0f, 0f));
        for (int i = 0; i < 3; i++) {
            r.addOrReplaceChild("right_leg_" + i, CubeListBuilder.create().texOffs(0, 85).addBox(-1f, 0f, -1f, 2f, 14f, 2f),
                    PartPose.offsetAndRotation(-9f, 12.5f, LEG_Z[i], 0f, 0f, 0.6f));
            r.addOrReplaceChild("left_leg_" + i, CubeListBuilder.create().texOffs(0, 85).mirror().addBox(-1f, 0f, -1f, 2f, 14f, 2f),
                    PartPose.offsetAndRotation(9f, 12.5f, LEG_Z[i], 0f, 0f, -0.6f));
        }
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(BeetleCarEntity e, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        float amount = Math.min(1f, limbSwingAmount * 2f);
        for (int i = 0; i < 6; i++) {
            float phase = ((i % 3) % 2 == 0 ? 0f : (float) Math.PI) + (i >= 3 ? (float) Math.PI : 0f);
            legs[i].xRot = Mth.cos(limbSwing * 1.3f + phase) * 0.9f * amount
                    + Mth.sin(ageInTicks * 0.08f + i) * 0.03f;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int light, int overlay,
                               float r, float g, float b, float a) {
        this.root.render(poseStack, buffer, light, overlay, r, g, b, a);
    }
}

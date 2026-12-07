package com.example.bossbeetle.client;

import com.example.bossbeetle.BossBeetleMod;
import com.example.bossbeetle.BossEntity;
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

/** Player-sized humanoid with bowed ("O" shaped) legs: thigh angled out, shin angled back in. */
public class BossModel extends EntityModel<BossEntity> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(BossBeetleMod.MOD_ID, "boss"), "main");

    private final ModelPart root, head, rightArm, leftArm, rightThigh, leftThigh;

    public BossModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightThigh = root.getChild("right_thigh");
        this.leftThigh = root.getChild("left_thigh");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        r.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4f, -8f, -4f, 8f, 8f, 8f), PartPose.ZERO);
        r.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-4f, 0f, -2f, 8f, 12f, 4f), PartPose.ZERO);
        r.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-3f, -2f, -2f, 4f, 12f, 4f), PartPose.offset(-5f, 2f, 0f));
        r.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1f, -2f, -2f, 4f, 12f, 4f), PartPose.offset(5f, 2f, 0f));

        float out = 0.26f, in = 0.52f;   // bow-leg angles (radians)
        PartDefinition rt = r.addOrReplaceChild("right_thigh", CubeListBuilder.create().texOffs(0, 16).addBox(-2f, 0f, -2f, 4f, 6f, 4f),
                PartPose.offsetAndRotation(-2.2f, 12f, 0f, 0f, 0f, out));
        rt.addOrReplaceChild("shin", CubeListBuilder.create().texOffs(0, 26).addBox(-2f, 0f, -2f, 4f, 6f, 4f),
                PartPose.offsetAndRotation(0f, 6f, 0f, 0f, 0f, -in));
        PartDefinition lt = r.addOrReplaceChild("left_thigh", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-2f, 0f, -2f, 4f, 6f, 4f),
                PartPose.offsetAndRotation(2.2f, 12f, 0f, 0f, 0f, -out));
        lt.addOrReplaceChild("shin", CubeListBuilder.create().texOffs(0, 26).mirror().addBox(-2f, 0f, -2f, 4f, 6f, 4f),
                PartPose.offsetAndRotation(0f, 6f, 0f, 0f, 0f, in));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(BossEntity e, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        float deg = (float) Math.PI / 180f;
        this.head.yRot = netHeadYaw * deg;
        this.head.xRot = headPitch * deg;
        float swing = limbSwing * 0.6662f;
        this.rightThigh.xRot = Mth.cos(swing) * 1.2f * limbSwingAmount;
        this.leftThigh.xRot = Mth.cos(swing + (float) Math.PI) * 1.2f * limbSwingAmount;
        this.rightArm.xRot = Mth.cos(swing + (float) Math.PI) * 1.0f * limbSwingAmount;
        this.leftArm.xRot = Mth.cos(swing) * 1.0f * limbSwingAmount;
        this.rightArm.zRot = 0.04f + Mth.sin(ageInTicks * 0.067f) * 0.03f;
        this.leftArm.zRot = -0.04f - Mth.sin(ageInTicks * 0.067f) * 0.03f;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int light, int overlay,
                               float r, float g, float b, float a) {
        this.root.render(poseStack, buffer, light, overlay, r, g, b, a);
    }
}

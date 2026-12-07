package com.example.bossbeetle.client;

import com.example.bossbeetle.BeetleCarEntity;
import com.example.bossbeetle.BossBeetleMod;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class BeetleCarRenderer extends MobRenderer<BeetleCarEntity, BeetleCarModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(BossBeetleMod.MOD_ID, "textures/entity/beetle_car.png");

    public BeetleCarRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new BeetleCarModel(ctx.bakeLayer(BeetleCarModel.LAYER)), 1.0f);
        this.addLayer(new BeetleCarEyesLayer(this));
    }

    @Override
    public ResourceLocation getTextureLocation(BeetleCarEntity entity) {
        return TEXTURE;
    }
}

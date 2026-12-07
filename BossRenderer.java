package com.example.bossbeetle.client;

import com.example.bossbeetle.BossBeetleMod;
import com.example.bossbeetle.BossEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class BossRenderer extends MobRenderer<BossEntity, BossModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(BossBeetleMod.MOD_ID, "textures/entity/boss.png");

    public BossRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new BossModel(ctx.bakeLayer(BossModel.LAYER)), 0.4f);
    }

    @Override
    public ResourceLocation getTextureLocation(BossEntity entity) {
        return TEXTURE;
    }
}

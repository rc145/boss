package com.example.bossbeetle.client;

import com.example.bossbeetle.BeetleCarEntity;
import com.example.bossbeetle.BossBeetleMod;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

/** Headlights = the beetle's glowing eyes (fullbright, so they light up in the dark). */
public class BeetleCarEyesLayer extends EyesLayer<BeetleCarEntity, BeetleCarModel> {
    private static final RenderType EYES = RenderType.eyes(
            new ResourceLocation(BossBeetleMod.MOD_ID, "textures/entity/beetle_car_eyes.png"));

    public BeetleCarEyesLayer(RenderLayerParent<BeetleCarEntity, BeetleCarModel> parent) {
        super(parent);
    }

    @Override
    public RenderType renderType() {
        return EYES;
    }
}

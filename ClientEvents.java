package com.example.bossbeetle.client;

import com.example.bossbeetle.BossBeetleMod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BossBeetleMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientEvents {
    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(BossModel.LAYER, BossModel::createBodyLayer);
        event.registerLayerDefinition(BeetleCarModel.LAYER, BeetleCarModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(BossBeetleMod.BOSS.get(), BossRenderer::new);
        event.registerEntityRenderer(BossBeetleMod.BEETLE_CAR.get(), BeetleCarRenderer::new);
    }
}

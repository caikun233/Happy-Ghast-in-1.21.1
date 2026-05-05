package io.github.caikun233.happyghast.client;

import io.github.caikun233.happyghast.client.model.GhastlingModel;
import io.github.caikun233.happyghast.client.model.HappyGhastModel;
import io.github.caikun233.happyghast.client.renderer.GhastlingRenderer;
import io.github.caikun233.happyghast.client.renderer.HappyGhastRenderer;
import io.github.caikun233.happyghast.client.renderer.ModModelLayers;
import io.github.caikun233.happyghast.registry.ModEntityTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import static io.github.caikun233.happyghast.HappyGhastMod.MOD_ID;

@EventBusSubscriber(modid = MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {

    @SubscribeEvent
    public static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ModModelLayers.HAPPY_GHAST, HappyGhastModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.GHASTLING, GhastlingModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntityTypes.HAPPY_GHAST.get(), HappyGhastRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.GHASTLING.get(), GhastlingRenderer::new);
    }
}

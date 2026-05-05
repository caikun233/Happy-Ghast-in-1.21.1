package io.github.caikun233.happyghast.client.renderer;

import io.github.caikun233.happyghast.HappyGhastMod;
import io.github.caikun233.happyghast.client.model.GhastlingModel;
import io.github.caikun233.happyghast.entity.GhastlingEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class GhastlingRenderer extends MobRenderer<GhastlingEntity, GhastlingModel> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(HappyGhastMod.MOD_ID, "textures/entity/ghastling/ghastling.png");

    public GhastlingRenderer(EntityRendererProvider.Context context) {
        super(context, new GhastlingModel(context.bakeLayer(ModModelLayers.GHASTLING)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(GhastlingEntity entity) {
        return TEXTURE;
    }
}

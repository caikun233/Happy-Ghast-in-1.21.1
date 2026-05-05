package io.github.caikun233.happyghast.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.caikun233.happyghast.HappyGhastMod;
import io.github.caikun233.happyghast.client.model.HappyGhastModel;
import io.github.caikun233.happyghast.entity.HappyGhastEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

public class HappyGhastRenderer extends MobRenderer<HappyGhastEntity, HappyGhastModel> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(HappyGhastMod.MOD_ID, "textures/entity/happy_ghast/happy_ghast.png");
    private static final ResourceLocation HARNESS_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(HappyGhastMod.MOD_ID, "textures/entity/happy_ghast/harness.png");

    public HappyGhastRenderer(EntityRendererProvider.Context context) {
        super(context, new HappyGhastModel(context.bakeLayer(ModModelLayers.HAPPY_GHAST)), 2.0F);
        this.addLayer(new HarnessLayer(this));
    }

    @Override
    public ResourceLocation getTextureLocation(HappyGhastEntity entity) {
        return TEXTURE;
    }

    private class HarnessLayer extends RenderLayer<HappyGhastEntity, HappyGhastModel> {
        public HarnessLayer(HappyGhastRenderer renderer) {
            super(renderer);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
                           HappyGhastEntity entity, float limbSwing, float limbSwingAmount,
                           float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (!entity.hasHarness()) return;
            int color = entity.getHarnessColor();
            float r = ((color >> 16) & 0xFF) / 255.0F;
            float g = ((color >> 8) & 0xFF) / 255.0F;
            float b = (color & 0xFF) / 255.0F;
            int argb = net.minecraft.util.FastColor.ARGB32.color(255, (int)(r * 255), (int)(g * 255), (int)(b * 255));
            this.getParentModel().renderToBuffer(poseStack,
                    bufferSource.getBuffer(RenderType.entityCutoutNoCull(HARNESS_TEXTURE)),
                    packedLight,
                    net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,
                    argb);
        }
    }
}

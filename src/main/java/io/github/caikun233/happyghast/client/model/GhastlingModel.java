package io.github.caikun233.happyghast.client.model;

import io.github.caikun233.happyghast.entity.GhastlingEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class GhastlingModel extends EntityModel<GhastlingEntity> {
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart[] tentacles;

    public GhastlingModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.tentacles = new ModelPart[9];
        for (int i = 0; i < 9; i++) {
            this.tentacles[i] = this.body.getChild("tentacle_" + i);
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition parts = mesh.getRoot();

        PartDefinition body = parts.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -4.0F, 8, 8, 8),
                PartPose.offset(0.0F, 17.0F, 0.0F));

        // 9 tentacles arranged in 3x3 grid under the body
        int idx = 0;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                float x = (col - 1) * 2.5F;
                float z = (row - 1) * 2.5F;
                body.addOrReplaceChild("tentacle_" + idx,
                        CubeListBuilder.create().texOffs(0, 16).addBox(-0.5F, 0.0F, -0.5F, 1, 3, 1),
                        PartPose.offset(x, 4.0F, z));
                idx++;
            }
        }

        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(GhastlingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        // Tentacle wave animation
        for (int i = 0; i < tentacles.length; i++) {
            tentacles[i].xRot = Mth.cos(ageInTicks * 0.1F + i * 0.5F) * 0.1F;
        }
        // Gentle bob
        this.body.y = 17.0F + Mth.sin(ageInTicks * 0.05F) * 0.5F;
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack, com.mojang.blaze3d.vertex.VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}

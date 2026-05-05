package io.github.caikun233.happyghast.client.model;

import io.github.caikun233.happyghast.entity.HappyGhastEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;

public class HappyGhastModel extends EntityModel<HappyGhastEntity> {
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart goggles;
    private final ModelPart[] tentacles;

    public HappyGhastModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.goggles = this.body.getChild("goggles");
        this.tentacles = new ModelPart[9];
        for (int i = 0; i < 9; i++) {
            this.tentacles[i] = this.body.getChild("tentacle_" + i);
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition parts = mesh.getRoot();

        // Body: 16x16x16 cube centered
        PartDefinition body = parts.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -8.0F, -8.0F, 16, 16, 16),
                PartPose.offset(0.0F, 8.0F, 0.0F));

        // Goggles on front face
        body.addOrReplaceChild("goggles",
                CubeListBuilder.create().texOffs(64, 0).addBox(-6.0F, -3.0F, -9.0F, 12, 4, 1),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        // 9 tentacles in 3x3 grid beneath body
        int idx = 0;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                float x = (col - 1) * 5.0F;
                float z = (row - 1) * 5.0F;
                body.addOrReplaceChild("tentacle_" + idx,
                        CubeListBuilder.create().texOffs(0, 32).addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2),
                        PartPose.offset(x, 8.0F, z));
                idx++;
            }
        }

        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(HappyGhastEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        // Tentacle wave
        for (int i = 0; i < tentacles.length; i++) {
            tentacles[i].xRot = Mth.cos(ageInTicks * 0.1F + i * 0.5F) * 0.15F;
            tentacles[i].zRot = Mth.sin(ageInTicks * 0.08F + i * 0.4F) * 0.1F;
        }
        // Goggles animation: down when ridden
        if (entity.isGogglesDown()) {
            goggles.y = Mth.lerp(0.1F, goggles.y, 3.0F);
        } else {
            goggles.y = Mth.lerp(0.1F, goggles.y, 0.0F);
        }
        // Gentle float bob
        this.body.y = 8.0F + Mth.sin(ageInTicks * 0.04F) * 0.8F;
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack, com.mojang.blaze3d.vertex.VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}

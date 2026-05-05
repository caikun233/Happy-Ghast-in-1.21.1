package io.github.caikun233.happyghast.client.renderer;

import io.github.caikun233.happyghast.HappyGhastMod;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;

public class ModModelLayers {
    public static final ModelLayerLocation HAPPY_GHAST = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(HappyGhastMod.MOD_ID, "happy_ghast"), "main");
    public static final ModelLayerLocation GHASTLING = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(HappyGhastMod.MOD_ID, "ghastling"), "main");
}

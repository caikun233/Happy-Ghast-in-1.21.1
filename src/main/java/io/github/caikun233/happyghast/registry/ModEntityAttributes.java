package io.github.caikun233.happyghast.registry;

import io.github.caikun233.happyghast.HappyGhastMod;
import io.github.caikun233.happyghast.entity.GhastlingEntity;
import io.github.caikun233.happyghast.entity.HappyGhastEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

@EventBusSubscriber(modid = HappyGhastMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class ModEntityAttributes {

    @SubscribeEvent
    public static void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
        event.put(ModEntityTypes.GHASTLING.get(), GhastlingEntity.createAttributes().build());
        event.put(ModEntityTypes.HAPPY_GHAST.get(), HappyGhastEntity.createAttributes().build());
    }
}

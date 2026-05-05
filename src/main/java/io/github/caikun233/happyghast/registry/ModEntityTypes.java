package io.github.caikun233.happyghast.registry;

import io.github.caikun233.happyghast.HappyGhastMod;
import io.github.caikun233.happyghast.entity.GhastlingEntity;
import io.github.caikun233.happyghast.entity.HappyGhastEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModEntityTypes {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, HappyGhastMod.MOD_ID);

    public static final Supplier<EntityType<GhastlingEntity>> GHASTLING = ENTITY_TYPES.register(
            "ghastling",
            () -> EntityType.Builder.<GhastlingEntity>of(GhastlingEntity::new, MobCategory.CREATURE)
                    .sized(0.9F, 0.9F)
                    .clientTrackingRange(10)
                    .build("ghastling")
    );

    public static final Supplier<EntityType<HappyGhastEntity>> HAPPY_GHAST = ENTITY_TYPES.register(
            "happy_ghast",
            () -> EntityType.Builder.<HappyGhastEntity>of(HappyGhastEntity::new, MobCategory.CREATURE)
                    .sized(4.0F, 4.0F)
                    .stepSize(1.0F)
                    .clientTrackingRange(12)
                    .build("happy_ghast")
    );
}

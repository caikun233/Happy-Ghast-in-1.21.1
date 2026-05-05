package io.github.caikun233.happyghast.registry;

import io.github.caikun233.happyghast.HappyGhastMod;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, HappyGhastMod.MOD_ID);

    public static final Supplier<SoundEvent> DRIED_GHAST_IDLE =
            register("dried_ghast_idle");
    public static final Supplier<SoundEvent> DRIED_GHAST_HYDRATE =
            register("dried_ghast_hydrate");
    public static final Supplier<SoundEvent> DRIED_GHAST_CONVERT =
            register("dried_ghast_convert");

    public static final Supplier<SoundEvent> HAPPY_GHAST_AMBIENT =
            register("happy_ghast_ambient");
    public static final Supplier<SoundEvent> HAPPY_GHAST_HURT =
            register("happy_ghast_hurt");
    public static final Supplier<SoundEvent> HAPPY_GHAST_DEATH =
            register("happy_ghast_death");

    public static final Supplier<SoundEvent> GHASTLING_AMBIENT =
            register("ghastling_ambient");
    public static final Supplier<SoundEvent> GHASTLING_HURT =
            register("ghastling_hurt");

    private static Supplier<SoundEvent> register(String name) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(HappyGhastMod.MOD_ID, name);
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(id));
    }
}

package io.github.caikun233.happyghast.registry;

import io.github.caikun233.happyghast.HappyGhastMod;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(BuiltInRegistries.CREATIVE_MODE_TAB, HappyGhastMod.MOD_ID);

    public static final Supplier<CreativeModeTab> HAPPY_GHAST_TAB = CREATIVE_MODE_TABS.register(
            "happy_ghast_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.happy_ghast"))
                    .icon(ModItems.HARNESS::get)
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.DRIED_GHAST.get());
                        output.accept(ModItems.HARNESS.get());
                    })
                    .build()
    );
}

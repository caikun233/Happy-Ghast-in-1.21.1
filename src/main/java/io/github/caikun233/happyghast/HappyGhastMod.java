package io.github.caikun233.happyghast;

import io.github.caikun233.happyghast.registry.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(HappyGhastMod.MOD_ID)
public class HappyGhastMod {
    public static final String MOD_ID = "happy_ghast";

    public HappyGhastMod(IEventBus modEventBus) {
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModEntityTypes.ENTITY_TYPES.register(modEventBus);
        ModSounds.SOUNDS.register(modEventBus);
        ModCreativeModeTabs.CREATIVE_MODE_TABS.register(modEventBus);
    }
}

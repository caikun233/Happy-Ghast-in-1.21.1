package io.github.caikun233.happyghast.registry;

import io.github.caikun233.happyghast.HappyGhastMod;
import io.github.caikun233.happyghast.item.HarnessItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(HappyGhastMod.MOD_ID);

    public static final DeferredItem<BlockItem> DRIED_GHAST = ITEMS.register(
            "dried_ghast",
            () -> new BlockItem(ModBlocks.DRIED_GHAST.get(), new Item.Properties())
    );

    public static final DeferredItem<HarnessItem> HARNESS = ITEMS.register(
            "harness",
            () -> new HarnessItem(new Item.Properties().stacksTo(1))
    );
}

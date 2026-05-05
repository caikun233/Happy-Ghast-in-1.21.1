package io.github.caikun233.happyghast.registry;

import io.github.caikun233.happyghast.HappyGhastMod;
import io.github.caikun233.happyghast.block.DriedGhastBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(HappyGhastMod.MOD_ID);

    public static final DeferredBlock<DriedGhastBlock> DRIED_GHAST = BLOCKS.register(
            "dried_ghast",
            () -> new DriedGhastBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_WHITE)
                            .strength(1.0F, 1.0F)
                            .sound(SoundType.BONE_BLOCK)
                            .randomTicks()
                            .noOcclusion()
            )
    );
}

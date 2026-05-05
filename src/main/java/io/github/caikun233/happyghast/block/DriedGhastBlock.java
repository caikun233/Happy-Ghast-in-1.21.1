package io.github.caikun233.happyghast.block;

import io.github.caikun233.happyghast.entity.GhastlingEntity;
import io.github.caikun233.happyghast.registry.ModEntityTypes;
import io.github.caikun233.happyghast.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;

public class DriedGhastBlock extends Block {
    public static final IntegerProperty HYDRATION = IntegerProperty.create("hydration", 0, 4);

    public DriedGhastBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(HYDRATION, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HYDRATION);
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return state.getValue(HYDRATION) < 4;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int hydration = state.getValue(HYDRATION);
        if (hydration >= 4) return;

        // Check if submerged in water (self or adjacent)
        boolean inWater = isInOrAdjacentToWater(level, pos);
        if (!inWater) return;

        int newHydration = hydration + 1;
        level.setBlock(pos, state.setValue(HYDRATION, newHydration), Block.UPDATE_ALL);
        level.playSound(null, pos, ModSounds.DRIED_GHAST_HYDRATE.get(), SoundSource.BLOCKS, 1.0F, 1.0F);

        if (newHydration >= 4) {
            // Spawn ghastling and remove block
            level.playSound(null, pos, ModSounds.DRIED_GHAST_CONVERT.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            level.removeBlock(pos, false);
            GhastlingEntity ghastling = ModEntityTypes.GHASTLING.get().create(level);
            if (ghastling != null) {
                ghastling.moveTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 0.0F, 0.0F);
                level.addFreshEntity(ghastling);
            }
        }
    }

    private boolean isInOrAdjacentToWater(Level level, BlockPos pos) {
        // Check the block itself
        FluidState fluid = level.getFluidState(pos);
        if (fluid.is(Fluids.WATER) || fluid.is(Fluids.FLOWING_WATER)) return true;
        // Check adjacent blocks
        for (BlockPos adjacent : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
            FluidState adj = level.getFluidState(adjacent);
            if (adj.is(Fluids.WATER) || adj.is(Fluids.FLOWING_WATER)) return true;
        }
        return false;
    }
}

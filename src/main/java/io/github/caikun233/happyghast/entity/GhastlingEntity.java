package io.github.caikun233.happyghast.entity;

import io.github.caikun233.happyghast.registry.ModEntityTypes;
import io.github.caikun233.happyghast.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class GhastlingEntity extends AgeableMob {
    private static final EntityDataAccessor<Integer> TICKS_SINCE_SPAWN =
            SynchedEntityData.defineId(GhastlingEntity.class, EntityDataSerializers.INT);

    // About 20 minutes at 20 tps = 24000 ticks
    private static final int GROW_UP_TICKS = 24000;

    public GhastlingEntity(EntityType<? extends GhastlingEntity> type, Level level) {
        super(type, level);
        this.noCulling = true;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 10.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TICKS_SINCE_SPAWN, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new FollowMobGoal(this, 1.0, 3.0F, 7.0F));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            int ticks = this.entityData.get(TICKS_SINCE_SPAWN) + 1;
            this.entityData.set(TICKS_SINCE_SPAWN, ticks);
            if (ticks >= GROW_UP_TICKS) {
                this.growUp();
            }
        }
    }

    private void growUp() {
        if (!this.level().isClientSide && this.level() instanceof ServerLevel serverLevel) {
            HappyGhastEntity happyGhast = ModEntityTypes.HAPPY_GHAST.get().create(serverLevel);
            if (happyGhast != null) {
                happyGhast.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
                happyGhast.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(this.blockPosition()), MobSpawnType.CONVERSION, null);
                serverLevel.addFreshEntity(happyGhast);
            }
            this.discard();
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(Items.SNOWBALL)) {
            // Snowballs speed up growth significantly
            if (!this.level().isClientSide) {
                int ticks = this.entityData.get(TICKS_SINCE_SPAWN);
                // Each snowball reduces remaining time by 1200 ticks (1 minute)
                this.entityData.set(TICKS_SINCE_SPAWN, Math.min(ticks + 1200, GROW_UP_TICKS));
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.SNOWBALL);
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        // Ghastlings cannot breed
        return null;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("TicksSinceSpawn", this.entityData.get(TICKS_SINCE_SPAWN));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(TICKS_SINCE_SPAWN, tag.getInt("TicksSinceSpawn"));
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return ModSounds.GHASTLING_AMBIENT.get();
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
        return ModSounds.GHASTLING_HURT.get();
    }
}

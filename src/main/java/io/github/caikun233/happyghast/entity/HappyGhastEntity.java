package io.github.caikun233.happyghast.entity;

import io.github.caikun233.happyghast.item.HarnessItem;
import io.github.caikun233.happyghast.registry.ModSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.EnumSet;
import java.util.List;

public class HappyGhastEntity extends FlyingMob {
    // NBT key for harness color
    public static final String TAG_HARNESS_COLOR = "HarnessColor";
    public static final String TAG_HAS_HARNESS = "HasHarness";

    private static final EntityDataAccessor<Boolean> HAS_HARNESS =
            SynchedEntityData.defineId(HappyGhastEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> HARNESS_COLOR =
            SynchedEntityData.defineId(HappyGhastEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> GOGGLES_DOWN =
            SynchedEntityData.defineId(HappyGhastEntity.class, EntityDataSerializers.BOOLEAN);

    // Healing timers
    private int healTimer = 0;
    private static final int BASE_HEAL_INTERVAL = 100;    // 5s base
    private static final int FAST_HEAL_INTERVAL = 20;     // 1s fast

    public HappyGhastEntity(EntityType<? extends HappyGhastEntity> type, Level level) {
        super(type, level);
        this.noCulling = true;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return FlyingMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.FLYING_SPEED, 0.6)
                .add(Attributes.FOLLOW_RANGE, 48.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(HAS_HARNESS, false);
        builder.define(HARNESS_COLOR, HarnessItem.DEFAULT_COLOR);
        builder.define(GOGGLES_DOWN, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(2, new RandomFloatAroundGoal(this));
        this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
    }

    // ---- Harness ----

    public boolean hasHarness() {
        return this.entityData.get(HAS_HARNESS);
    }

    public int getHarnessColor() {
        return this.entityData.get(HARNESS_COLOR);
    }

    public void equipHarness(ItemStack stack) {
        this.entityData.set(HAS_HARNESS, true);
        if (stack.getItem() instanceof HarnessItem dyeable) {
            this.entityData.set(HARNESS_COLOR, dyeable.getColor(stack));
        } else {
            this.entityData.set(HARNESS_COLOR, HarnessItem.DEFAULT_COLOR);
        }
    }

    // ---- Goggles ----

    public boolean isGogglesDown() {
        return this.entityData.get(GOGGLES_DOWN);
    }

    // ---- Interaction ----

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.getItem() instanceof HarnessItem && !this.hasHarness()) {
            if (!this.level().isClientSide) {
                this.equipHarness(stack);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                this.level().playSound(null, this.blockPosition(), ModSounds.HAPPY_GHAST_AMBIENT.get(), SoundSource.NEUTRAL, 1.0F, 1.0F);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        // Only rideable if harness is equipped
        if (this.hasHarness() && !this.isVehicle()) {
            if (!this.level().isClientSide) {
                player.startRiding(this);
                this.entityData.set(GOGGLES_DOWN, true);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    // ---- Passengers ----

    @Override
    public int getMaxPassengers() {
        return 4;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().size() < this.getMaxPassengers() && this.hasHarness();
    }

    @Override
    public void onPassengerTurned(Entity passenger) {
        // Update goggles state
        this.entityData.set(GOGGLES_DOWN, this.isVehicle());
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float partialTick) {
        List<Entity> passengers = this.getPassengers();
        int idx = passengers.indexOf(passenger);
        float bodyHalfWidth = dimensions.width() / 2.0F;
        return switch (idx) {
            case 0 -> new Vec3(0, dimensions.height() - 0.5, 0);
            case 1 -> new Vec3(-bodyHalfWidth + 0.5, dimensions.height() - 0.5, 0);
            case 2 -> new Vec3(bodyHalfWidth - 0.5, dimensions.height() - 0.5, 0);
            case 3 -> new Vec3(0, dimensions.height() - 0.5, -bodyHalfWidth + 0.5);
            default -> new Vec3(0, dimensions.height(), 0);
        };
    }

    // ---- Flight control ----

    @Override
    public void travel(Vec3 travelVector) {
        if (this.isVehicle() && this.isAlive()) {
            Entity pilot = this.getFirstPassenger();
            if (pilot instanceof Player player && player.level().isClientSide == this.level().isClientSide) {
                // Get pilot input
                float forward = player.zza;
                float strafe = player.xxa;
                float yRot = player.getYRot();
                this.setYRot(yRot);
                this.yRotO = this.getYRot();

                // Vertical: space = up, shift = down
                double dy = 0.0;
                if (player.getAbilities().flying) {
                    // creative flight handled elsewhere
                } else {
                    if (isPlayerJumping(player)) dy = 0.1;
                    else if (player.isShiftKeyDown()) dy = -0.1;
                }

                Vec3 movement = new Vec3(strafe * 0.2, dy, forward * 0.2);
                this.moveRelative(0.1F, movement);
                this.move(MoverType.SELF, this.getDeltaMovement());
                Vec3 delta = this.getDeltaMovement().scale(0.9);
                this.setDeltaMovement(delta.x, dy != 0 ? dy * 0.9 : delta.y * 0.6, delta.z);
                return;
            }
        }
        super.travel(travelVector);
    }

    // ---- Healing ----

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.isAlive()) {
            healTimer++;
            boolean inRain = this.level().isRaining() && this.level().canSeeSky(this.blockPosition());
            boolean highAltitude = this.getY() >= 192.0;
            int healInterval = (inRain || highAltitude) ? FAST_HEAL_INTERVAL : BASE_HEAL_INTERVAL;

            if (healTimer >= healInterval) {
                healTimer = 0;
                if (this.getHealth() < this.getMaxHealth()) {
                    this.heal(1.0F);
                }
            }
        }
    }

    // ---- Sounds ----

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return ModSounds.HAPPY_GHAST_AMBIENT.get();
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
        return ModSounds.HAPPY_GHAST_HURT.get();
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return ModSounds.HAPPY_GHAST_DEATH.get();
    }

    // ---- NBT ----

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean(TAG_HAS_HARNESS, this.hasHarness());
        tag.putInt(TAG_HARNESS_COLOR, this.getHarnessColor());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains(TAG_HAS_HARNESS)) {
            this.entityData.set(HAS_HARNESS, tag.getBoolean(TAG_HAS_HARNESS));
        }
        if (tag.contains(TAG_HARNESS_COLOR)) {
            this.entityData.set(HARNESS_COLOR, tag.getInt(TAG_HARNESS_COLOR));
        }
    }

    // Reflection helper to access LivingEntity#jumping (protected in 1.21.1)
    private static final Field JUMPING_FIELD;
    static {
        Field f = null;
        try {
            f = net.minecraft.world.entity.LivingEntity.class.getDeclaredField("jumping");
            f.setAccessible(true);
        } catch (NoSuchFieldException e) {
            // field not found; jump detection will be disabled
        }
        JUMPING_FIELD = f;
    }

    private static boolean isPlayerJumping(Player player) {
        if (JUMPING_FIELD == null) return false;
        try {
            return JUMPING_FIELD.getBoolean(player);
        } catch (IllegalAccessException e) {
            return false;
        }
    }

    static class RandomFloatAroundGoal extends Goal {
        private final HappyGhastEntity ghast;

        public RandomFloatAroundGoal(HappyGhastEntity ghast) {
            this.ghast = ghast;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            MoveControl moveControl = this.ghast.getMoveControl();
            if (!moveControl.hasWanted()) {
                return true;
            }
            double dx = moveControl.getWantedX() - this.ghast.getX();
            double dy = moveControl.getWantedY() - this.ghast.getY();
            double dz = moveControl.getWantedZ() - this.ghast.getZ();
            double distSq = dx * dx + dy * dy + dz * dz;
            return distSq < 1.0 || distSq > 3600.0;
        }

        @Override
        public boolean canContinueToUse() {
            return false;
        }

        @Override
        public void start() {
            RandomSource random = this.ghast.getRandom();
            double x = this.ghast.getX() + (random.nextFloat() * 2.0F - 1.0F) * 16.0F;
            double y = this.ghast.getY() + (random.nextFloat() * 2.0F - 1.0F) * 16.0F;
            double z = this.ghast.getZ() + (random.nextFloat() * 2.0F - 1.0F) * 16.0F;
            this.ghast.getMoveControl().setWantedPosition(x, y, z, 1.0);
        }
    }
}

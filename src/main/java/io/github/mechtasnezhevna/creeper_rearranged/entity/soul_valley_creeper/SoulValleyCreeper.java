package io.github.mechtasnezhevna.creeper_rearranged.entity.soul_valley_creeper;

import io.github.mechtasnezhevna.creeper_rearranged.entity.VariantCreeper;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Soul Valley Creeper (灵魂谷力怕) - a creeper that roams the soul sand valley and survives its own
 * blast. While its soul is burning it behaves like a vanilla creeper and detonates after a 3 second
 * fuse; the blast never kills it, it just loses its soul. In that soul-lost state it moves slower,
 * keeps at least 8 blocks away from anything hostile and, every 10 to 100 seconds, picks a random
 * creature more than 6 blocks away to wind up and ram, dealing 6 / 8 / 10 damage by difficulty
 * without ever drawing the victim's hostility.
 */
public class SoulValleyCreeper extends VariantCreeper implements GeoEntity {
    /** How far (squared) a hostile target may approach before the soul-lost creeper flees. */
    public static final double FLEE_RANGE_SQUARED = 64.0;
    /** Slower walk speed of the soul-lost state (vanilla creeper walks at 0.25). */
    public static final double SOUL_LOST_SPEED = 0.18;
    /** Fuse length in ticks; the 3 second swell with the vanilla-style white flash. */
    public static final int FUSE_TICKS = 60;
    /** Damage of the ram on easy, normal and hard difficulty. */
    public static final float RAM_DAMAGE_EASY = 6.0F;
    public static final float RAM_DAMAGE_NORMAL = 8.0F;
    public static final float RAM_DAMAGE_HARD = 10.0F;
    /** Max health on easy, normal and hard difficulty. */
    public static final double MAX_HEALTH_EASY = 12.0;
    public static final double MAX_HEALTH_NORMAL = 16.0;
    public static final double MAX_HEALTH_HARD = 18.0;
    /** Charge cycle: a random 10 to 100 second countdown between charges. */
    public static final int CHARGE_COUNTDOWN_MIN = 200;
    public static final int CHARGE_COUNTDOWN_MAX = 2000;
    /** The ram target must be more than 6 blocks and no further than 32 blocks away. */
    public static final double CHARGE_TARGET_MIN_DISTANCE_SQUARED = 36.0;
    public static final double CHARGE_TARGET_MAX_DISTANCE_SQUARED = 1024.0;
    /** Phase lengths: 2 second wind-up, 1.5 second rear-up, at most 3 seconds of sprinting. */
    public static final int WIND_UP_TICKS = 40;
    public static final int REAR_UP_TICKS = 30;
    public static final int SPRINT_TIMEOUT_TICKS = 60;
    /** Ram contact is a hit when the bounding boxes touch with this extra reach. */
    public static final double CHARGE_HIT_INFLATE = 0.5;
    /** Chase speed of the ram. */
    public static final double CHARGE_SPRINT_SPEED = 1.6;
    /** How long the animation controller blends between two animations. */
    private static final int ANIMATION_TRANSITION_TICKS = 5;
    private static final String ANIMATION_CONTROLLER = "soul_valley_creeper";
    private static final String ANIMATION_IDLE = "animation.soul_valley_creeper.idle_0";
    private static final String ANIMATION_MOVE = "animation.soul_valley_creeper.move_0";
    private static final String ANIMATION_IDLE_1 = "animation.soul_valley_creeper.idle_1";
    private static final String ANIMATION_WALK_1 = "animation.soul_valley_creeper.walk_1";
    private static final String ANIMATION_WIND_UP = "animation.soul_valley_creeper.wind_up";
    private static final String ANIMATION_SPRINT = "animation.soul_valley_creeper.sprint";
    private static final String ANIMATION_REAR_UP = "animation.soul_valley_creeper.rear_up";

    private static final EntityDataAccessor<Boolean> DATA_SOUL_LOST =
        SynchedEntityData.defineId(SoulValleyCreeper.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_FUSING =
        SynchedEntityData.defineId(SoulValleyCreeper.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_CHARGE_ACTION =
        SynchedEntityData.defineId(SoulValleyCreeper.class, EntityDataSerializers.INT);

    /** What the soul-lost creeper is doing right now, mirrored to the client for the animation. */
    public enum ChargeAction {
        NONE, WIND_UP, SPRINTING, REAR_UP
    }

    /** Server-side fuse progress in ticks. */
    private int fuseTicks;
    /** Client-side tick on which the fuse was seen to start, for swelling the model. */
    private int fuseStartTick;
    /** Server-side ticks left until the next charge may start. */
    private int chargeCountdown;
    /** Server-side ticks left of the current wind-up. */
    private int windUpTicks;
    /** Server-side ticks left of the current rear-up. */
    private int rearUpTicks;
    /** Server-side ticks the ram may keep chasing its target. */
    private int sprintTicks;
    /** Server-side target of the current charge. */
    @Nullable
    private LivingEntity chargeTarget;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public SoulValleyCreeper(EntityType<? extends SoulValleyCreeper> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new SoulValleyCreeperSwellGoal(this));
        this.goalSelector.addGoal(3, new SoulValleyFleeGoal(this));
        this.goalSelector.addGoal(3, new AvoidEntityGoal<>(this, Ocelot.class, 6.0F, 1.0, 1.2));
        this.goalSelector.addGoal(3, new AvoidEntityGoal<>(this, Cat.class, 6.0F, 1.0, 1.2));
        this.goalSelector.addGoal(4, new SoulValleyChargeGoal(this));
        this.goalSelector.addGoal(5, new MeleeAttackGoal(this, 1.0, false) {
            @Override
            public boolean canUse() {
                return !SoulValleyCreeper.this.isSoulLost() && super.canUse();
            }
        });
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SOUL_LOST, false);
        builder.define(DATA_FUSING, false);
        builder.define(DATA_CHARGE_ACTION, ChargeAction.NONE.ordinal());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.isSoulLost()) {
            tag.putBoolean("soul_lost", true);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setSoulLost(tag.getBoolean("soul_lost"));
        if (this.isSoulLost()) {
            this.resetChargeCountdown();
        }
    }

    @Override
    public SpawnGroupData finalizeSpawn(
        ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData
    ) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
        double maxHealth = switch (difficulty.getDifficulty()) {
            case EASY -> MAX_HEALTH_EASY;
            case NORMAL -> MAX_HEALTH_NORMAL;
            default -> MAX_HEALTH_HARD;
        };
        AttributeInstance attribute = this.getAttribute(Attributes.MAX_HEALTH);
        if (attribute != null) {
            attribute.setBaseValue(maxHealth);
        }
        this.setHealth((float) maxHealth);
        return data;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.isAlive()) {
            this.tickFuse();
            this.tickChargeCycle();
        }
    }

    // --- Fusion and the self-surviving blast ---

    public boolean isSoulLost() {
        return this.entityData.get(DATA_SOUL_LOST);
    }

    private void setSoulLost(boolean soulLost) {
        this.entityData.set(DATA_SOUL_LOST, soulLost);
    }

    public boolean isFusing() {
        return this.entityData.get(DATA_FUSING);
    }

    private void setFusing(boolean fusing) {
        this.entityData.set(DATA_FUSING, fusing);
        if (fusing && this.level().isClientSide) {
            this.fuseStartTick = this.tickCount;
        }
    }

    /**
     * Swallows the vanilla swell signal: the swell stays zero so the vanilla explosion never fires
     * and the renderer never inflates on its own, and a positive signal starts our own synced fuse
     * instead. A negative signal cancels the fuse exactly like a vanilla creeper whose target
     * escaped, except a flint-and-steel ignited fuse always burns to the end.
     */
    @Override
    public void setSwellDir(int state) {
        if (state > 0) {
            if (!this.isSoulLost() && !this.isFusing()) {
                this.startFuse();
            }
            return;
        }
        if (state < 0 && this.isFusing() && !this.isIgnited()) {
            this.cancelFuse();
        }
        super.setSwellDir(state);
    }

    private void startFuse() {
        this.setFusing(true);
        this.fuseTicks = FUSE_TICKS;
        if (!this.level().isClientSide) {
            this.playSound(SoundEvents.CREEPER_PRIMED, 1.0F, 0.5F);
            this.gameEvent(GameEvent.PRIME_FUSE);
        }
    }

    private void cancelFuse() {
        this.setFusing(false);
        this.fuseTicks = 0;
    }

    private void tickFuse() {
        if (!this.isFusing()) {
            return;
        }
        if (--this.fuseTicks <= 0) {
            this.selfDetonate();
        }
    }

    /** Explodes with the vanilla creeper blast, survives it, and enters the soul-lost state. */
    private void selfDetonate() {
        this.setFusing(false);
        float radius = this.isPowered() ? 6.0F : 3.0F;
        this.level().explode(this, this.getX(), this.getY(), this.getZ(), radius, Level.ExplosionInteraction.MOB);
        this.enterSoulLost();
    }

    private void enterSoulLost() {
        this.setSoulLost(true);
        this.setChargeAction(ChargeAction.NONE);
        this.chargeTarget = null;
        this.resetChargeCountdown();
        AttributeInstance movementSpeed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (movementSpeed != null) {
            movementSpeed.setBaseValue(SOUL_LOST_SPEED);
        }
    }

    /** Progress of the fuse from 0 to 1, driving the model's swell and the white flash. */
    @Override
    public float getSwelling(float partialTicks) {
        if (this.isFusing()) {
            if (this.level().isClientSide) {
                return Mth.clamp((this.tickCount - this.fuseStartTick + partialTicks) / (float) FUSE_TICKS, 0.0F, 1.0F);
            }
            return Mth.clamp((float) (FUSE_TICKS - this.fuseTicks) / (float) FUSE_TICKS, 0.0F, 1.0F);
        }
        return 0.0F;
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.isSoulLost() && player.getItemInHand(hand).is(ItemTags.CREEPER_IGNITERS)) {
            return InteractionResult.PASS;
        }
        return super.mobInteract(player, hand);
    }

    // --- The soul-lost charge cycle ---

    public ChargeAction getChargeAction() {
        return ChargeAction.values()[this.entityData.get(DATA_CHARGE_ACTION)];
    }

    public void setChargeAction(ChargeAction action) {
        this.entityData.set(DATA_CHARGE_ACTION, action.ordinal());
    }

    public boolean isCharging() {
        return this.getChargeAction() != ChargeAction.NONE;
    }

    /** The creature this soul valley creeper is currently charging at, if any. */
    @Nullable
    public LivingEntity getChargeTarget() {
        return this.chargeTarget;
    }

    public int getChargeCountdown() {
        return this.chargeCountdown;
    }

    public void resetChargeCountdown() {
        this.chargeCountdown = this.random.nextInt(CHARGE_COUNTDOWN_MAX - CHARGE_COUNTDOWN_MIN + 1) + CHARGE_COUNTDOWN_MIN;
    }

    /** Picks a random living creature, never another creeper, between 6 and 32 blocks away. */
    @Nullable
    public LivingEntity pickChargeTarget() {
        List<LivingEntity> candidates = this.level().getEntitiesOfClass(
            LivingEntity.class,
            this.getBoundingBox().inflate(Math.sqrt(CHARGE_TARGET_MAX_DISTANCE_SQUARED)),
            entity -> {
                if (entity == this || !entity.isAlive() || entity.isSpectator() || entity instanceof Creeper) {
                    return false;
                }
                double distanceSquared = this.distanceToSqr(entity);
                return distanceSquared > CHARGE_TARGET_MIN_DISTANCE_SQUARED
                    && distanceSquared <= CHARGE_TARGET_MAX_DISTANCE_SQUARED;
            }
        );
        if (candidates.isEmpty()) {
            return null;
        }
        return candidates.get(this.random.nextInt(candidates.size()));
    }

    public void startCharge(LivingEntity target) {
        this.chargeTarget = target;
        this.setChargeAction(ChargeAction.WIND_UP);
        this.windUpTicks = WIND_UP_TICKS;
        this.getNavigation().stop();
    }

    /** The sprint phase of an ongoing charge: chase the target and ram it on contact. */
    public void tickChargeSprint() {
        LivingEntity target = this.chargeTarget;
        if (target == null || !target.isAlive()) {
            this.finishCharge(false);
            return;
        }
        if (this.distanceToSqr(target) > CHARGE_TARGET_MAX_DISTANCE_SQUARED) {
            this.finishCharge(false);
            return;
        }
        if (this.getBoundingBox().inflate(CHARGE_HIT_INFLATE).intersects(target.getBoundingBox())) {
            this.performChargeHit(target);
            return;
        }
        this.getNavigation().moveTo(target, CHARGE_SPRINT_SPEED);
    }

    /**
     * Rams the victim for 6 / 8 / 10 damage by difficulty. The victim never turns hostile toward
     * the soul valley creeper: the last-hurter is cleared and a target pointing at the creeper is
     * dropped, and the victim is shoved along the charge direction.
     */
    public void performChargeHit(LivingEntity target) {
        float damage = switch (this.level().getDifficulty()) {
            case EASY -> RAM_DAMAGE_EASY;
            case NORMAL -> RAM_DAMAGE_NORMAL;
            default -> RAM_DAMAGE_HARD;
        };
        if (target.hurt(this.damageSources().mobAttack(this), damage)) {
            target.setLastHurtByMob(null);
            if (target instanceof Mob mob && mob.getTarget() == this) {
                mob.setTarget(null);
            }
            Vec3 push = this.getDeltaMovement();
            target.setDeltaMovement(target.getDeltaMovement().add(push.x * 0.6, 0.25, push.z * 0.6));
        }
        this.finishCharge(true);
    }

    /**
     * Ends the current sprint (hit or miss) with the rear-up recovery; once the rear-up has played
     * the cycle calms down and restarts the 10 to 100 second countdown.
     */
    public void finishCharge(boolean hit) {
        switch (this.getChargeAction()) {
            case WIND_UP -> {
                // The wind-up never aborts; this only happens for a charge that never started.
                this.setChargeAction(ChargeAction.NONE);
                this.chargeTarget = null;
                this.resetChargeCountdown();
            }
            case SPRINTING -> {
                this.setChargeAction(ChargeAction.REAR_UP);
                this.rearUpTicks = REAR_UP_TICKS;
                this.getNavigation().stop();
            }
            default -> {
                this.setChargeAction(ChargeAction.NONE);
                this.chargeTarget = null;
                this.resetChargeCountdown();
            }
        }
    }

    private void tickChargeCycle() {
        if (this.isSoulLost() && this.chargeCountdown > 0) {
            this.chargeCountdown--;
        }
        switch (this.getChargeAction()) {
            case WIND_UP -> {
                if (--this.windUpTicks <= 0) {
                    this.setChargeAction(ChargeAction.SPRINTING);
                    this.sprintTicks = SPRINT_TIMEOUT_TICKS;
                }
            }
            case SPRINTING -> {
                if (--this.sprintTicks <= 0) {
                    this.finishCharge(false);
                }
            }
            case REAR_UP -> {
                if (--this.rearUpTicks <= 0) {
                    this.finishCharge(false);
                }
            }
            default -> {
            }
        }
    }

    // --- XP and GeckoLib ---

    /** A player or tamed wolf kill drops exactly 3 experience, replacing the vanilla creeper's 5. */
    @Override
    protected int getBaseExperienceReward() {
        return 3;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, ANIMATION_CONTROLLER, ANIMATION_TRANSITION_TICKS, this::animationPredicate));
    }

    private PlayState animationPredicate(AnimationState<SoulValleyCreeper> state) {
        if (this.isSoulLost()) {
            switch (this.getChargeAction()) {
                case WIND_UP -> state.getController().setAnimation(RawAnimation.begin().thenPlay(ANIMATION_WIND_UP));
                case SPRINTING -> state.getController().setAnimation(RawAnimation.begin().thenLoop(ANIMATION_SPRINT));
                case REAR_UP -> state.getController().setAnimation(RawAnimation.begin().thenPlay(ANIMATION_REAR_UP));
                default -> state.getController().setAnimation(
                    RawAnimation.begin().thenLoop(state.isMoving() ? ANIMATION_WALK_1 : ANIMATION_IDLE_1)
                );
            }
            return PlayState.CONTINUE;
        }
        state.getController().setAnimation(
            RawAnimation.begin().thenLoop(state.isMoving() ? ANIMATION_MOVE : ANIMATION_IDLE)
        );
        return PlayState.CONTINUE;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}

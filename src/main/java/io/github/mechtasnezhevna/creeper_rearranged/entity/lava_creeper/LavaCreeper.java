package io.github.mechtasnezhevna.creeper_rearranged.entity.lava_creeper;

import io.github.mechtasnezhevna.creeper_rearranged.entity.VariantCreeper;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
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
 * Lava Creeper - a creeper variant that lives in the basalt deltas and walks on lava like a
 * strider.
 *
 * <p>Instead of the creeper's sprint-and-detonate habit it is a ranged attacker: while its health
 * is at least 6 it stands its ground within 10 blocks and fires one small fireball every 5 seconds
 * (same projectile as a blaze), and after every three fireballs the next shot becomes a
 * randomly-sized magma cube three blocks ahead. Targets farther than 10 blocks away are closed on
 * by a submerge-erupt teleport with a 15-second cooldown, and below 6 health the only attack left
 * is a chase that ends in a 2-block self-destruction with the vanilla creeper blast. It is immune
 * to fire and cannot be damaged by snowballs, splash water bottles, rain or water, and its maximum
 * health depends on the difficulty (16 / 20 / 24).
 */
public class LavaCreeper extends VariantCreeper implements GeoEntity
{
    /** GeckoLib animation controller name. */
    public static final String ANIMATION_CONTROLLER = "lava_creeper_controller";
    /** Animation keys from {@code assets/creeper_rearranged/animations/entity/lava_creeper.animation.json}. */
    public static final String ANIMATION_IDLE = "animation.lava_creeper.idle";
    public static final String ANIMATION_MOVE = "animation.lava_creeper.move";
    public static final String ANIMATION_FIRE_BALL = "animation.lava_creeper.fire_ball";
    public static final String ANIMATION_CUBE = "animation.lava_creeper.cube";
    public static final String ANIMATION_SUBMERGE = "animation.lava_creeper.submerge";
    public static final String ANIMATION_ERUPT = "animation.lava_creeper.erupt";
    public static final String ANIMATION_SWELLING = "animation.lava_creeper.swelling";

    /** One-shot animations (fire_ball, cube, submerge, erupt) are all 1 second long. */
    private static final int ANIMATION_TICKS = 20;
    private static final int ANIMATION_TRANSITION_TICKS = 5;
    /**
     * The spit action is kept a few ticks longer than the animation so the client always gets to
     * play the cube one-shot in full even when entity-data sync arrives a couple of ticks late.
     */
    private static final int ACTION_HOLD_TICKS = 5;

    /** Fireball attack: one shot per 5 seconds, spawned 0.75 seconds into the 1-second animation. */
    private static final int FIREBALL_INTERVAL = 100;
    private static final int FIREBALL_SPAWN_TICK = 5;
    /** Fireballs fired before the next shot becomes the magma cube spit. */
    public static final int FIREBALLS_BEFORE_CUBE = 3;
    /** The mob stands its ground and fires while the target is within 10 blocks. */
    public static final double FIREBALL_RANGE_SQUARED = 100.0;
    /** The magma cube spit travels 3 blocks ahead of the mob. */
    private static final int MAGMA_CUBE_SPIT_RANGE = 3;

    /** Submerge teleport: beyond 10 blocks, landing within 5 blocks of the target, 15-second cooldown. */
    public static final double SUBMERGE_TRIGGER_RANGE_SQUARED = 100.0;
    private static final double SUBMERGE_LANDING_RANGE = 5.0;
    private static final int SUBMERGE_COOLDOWN = 300;

    /** Below this health the lava creeper only chases and detonates within 2 blocks. */
    public static final float EXPLODE_HEALTH_THRESHOLD = 6.0F;
    public static final double EXPLODE_RANGE_SQUARED = 4.0;

    /** Maximum health on easy / normal / hard difficulty. */
    private static final double MAX_HEALTH_EASY = 16.0;
    private static final double MAX_HEALTH_NORMAL = 20.0;
    private static final double MAX_HEALTH_HARD = 24.0;

    /** One-shot behaviour currently on the animation controller, synced to the client. */
    public enum Action
    {
        NONE, FIRING, SPITTING, SUBMERGING, ERUPTING
    }

    private static final EntityDataAccessor<Integer> DATA_ACTION =
        SynchedEntityData.defineId(LavaCreeper.class, EntityDataSerializers.INT);

    private final AnimatableInstanceCache animatableCache = GeckoLibUtil.createInstanceCache(this);

    /** Remaining ticks of the current action; server-side only, the client plays the full animation. */
    private int actionTicks;
    /** Ticks until the next fireball can be fired; decremented by {@link LavaCreeperFireballGoal}. */
    int fireballCooldown;
    /** Fireballs fired since the last magma cube spit; read by {@link LavaCreeperFireballGoal}. */
    int fireballCount;
    /** Ticks until the next submerge teleport is allowed; read by {@link LavaCreeperSubmergeGoal}. */
    int submergeCooldown;
    /** Where the magma cube lands: always 3 blocks directly ahead of the mob. */
    @Nullable
    private Vec3 magmaCubeDestination;

    public LavaCreeper(EntityType<? extends LavaCreeper> entityType, Level level)
    {
        super(entityType, level);
        this.setPathfindingMalus(PathType.LAVA, 0.0F);
        this.setPathfindingMalus(PathType.DANGER_FIRE, 0.0F);
        this.setPathfindingMalus(PathType.DAMAGE_FIRE, 0.0F);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder)
    {
        super.defineSynchedData(builder);
        builder.define(DATA_ACTION, Action.NONE.ordinal());
    }

    public Action getAction()
    {
        return Action.values()[this.entityData.get(DATA_ACTION)];
    }

    /** Whether a one-shot behaviour (fireball, spit, submerge or erupt) is currently running. */
    public boolean isBusy()
    {
        return this.getAction() != Action.NONE;
    }

    private void setAction(Action action)
    {
        this.entityData.set(DATA_ACTION, action.ordinal());
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers)
    {
        controllers.add(
            new AnimationController<>(this, ANIMATION_CONTROLLER, ANIMATION_TRANSITION_TICKS, this::animationPredicate)
        );
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache()
    {
        return this.animatableCache;
    }

    /**
     * The burning fuse always wins and plays the swelling loop. Otherwise the current one-shot
     * action drives its animation once; with nothing going on the mob loops idle or move like a
     * vanilla creeper. The fire_ball and cube animations are the only ones that ever reveal the
     * ball and cube bones, so the ball stays hidden outside the fireball behaviour.
     */
    private PlayState animationPredicate(AnimationState<LavaCreeper> state)
    {
        if (this.getSwellDir() > 0) {
            state.getController().setAnimation(RawAnimation.begin().thenLoop(ANIMATION_SWELLING));
            return PlayState.CONTINUE;
        }
        switch (this.getAction()) {
            case FIRING -> state.getController().setAnimation(RawAnimation.begin().thenPlay(ANIMATION_FIRE_BALL));
            case SPITTING -> state.getController().setAnimation(RawAnimation.begin().thenPlay(ANIMATION_CUBE));
            case SUBMERGING -> state.getController().setAnimation(RawAnimation.begin().thenPlay(ANIMATION_SUBMERGE));
            case ERUPTING -> state.getController().setAnimation(RawAnimation.begin().thenPlay(ANIMATION_ERUPT));
            default -> {
                String animation = state.isMoving() ? ANIMATION_MOVE : ANIMATION_IDLE;
                state.getController().setAnimation(RawAnimation.begin().thenLoop(animation));
            }
        }
        return PlayState.CONTINUE;
    }

    @Override
    public void tick()
    {
        super.tick();
        if (!this.level().isClientSide) {
            this.tickActions();
        }
        this.floatLavaCreeper();
    }

    /**
     * Drives the one-shot action state machine on the server: fireball spawns at 0.75 seconds of
     * the fire_ball animation, the magma cube lands when the cube animation ends, and the submerge
     * teleport happens the moment the submerge animation finishes.
     */
    private void tickActions()
    {
        if (this.submergeCooldown > 0) {
            this.submergeCooldown--;
        }
        Action action = this.getAction();
        if (action == Action.NONE) {
            return;
        }
        this.actionTicks--;
        switch (action) {
            case FIRING -> {
                if (this.actionTicks == FIREBALL_SPAWN_TICK) {
                    this.fireSmallFireball();
                }
                if (this.actionTicks <= 0) {
                    this.setAction(Action.NONE);
                }
            }
            case SPITTING -> {
                if (this.actionTicks == ACTION_HOLD_TICKS) {
                    this.spawnMagmaCube();
                }
                if (this.actionTicks <= 0) {
                    this.setAction(Action.NONE);
                }
            }
            case SUBMERGING -> {
                if (this.actionTicks <= 0) {
                    this.teleportNearTarget();
                    this.submergeCooldown = SUBMERGE_COOLDOWN;
                    this.startErupting();
                }
            }
            case ERUPTING -> {
                if (this.actionTicks <= 0) {
                    this.setAction(Action.NONE);
                }
            }
            default -> { }
        }
    }

    /** Starts the fire_ball animation; the actual projectile comes 0.75 seconds later. */
    void startFiring()
    {
        this.setAction(Action.FIRING);
        this.actionTicks = ANIMATION_TICKS;
        this.fireballCooldown = FIREBALL_INTERVAL;
    }

    /** Spawns the small fireball (same projectile as a blaze) aimed at the current target. */
    private void fireSmallFireball()
    {
        this.fireballCount++;
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || !this.canAttack(target)) {
            return;
        }
        SmallFireball fireball = new SmallFireball(
            this.level(),
            this,
            new Vec3(
                target.getX() - this.getX(),
                target.getY(0.5) - this.getY(0.5),
                target.getZ() - this.getZ()
            )
        );
        fireball.setPos(this.getX(), this.getY(0.5) + 0.5, this.getZ());
        this.level().addFreshEntity(fireball);
        // 1018 is the blaze shooting sound event, so the shot sounds exactly like a blaze fireball.
        this.level().levelEvent(null, 1018, this.blockPosition(), 0);
    }

    /**
     * After every three fireballs the next shot becomes the magma cube spit instead: the cube
     * animation plays in full (kept a few ticks longer than the animation so late-synced clients
     * still see the whole thing), then a randomly-sized magma cube lands 3 blocks ahead. Like a
     * fireball, the spit starts its own 5-second cooldown, so there is a proper gap between the
     * third fireball and the spit.
     */
    void startSpitting()
    {
        this.fireballCount = 0;
        this.setAction(Action.SPITTING);
        this.fireballCooldown = FIREBALL_INTERVAL;
        this.actionTicks = ANIMATION_TICKS + ACTION_HOLD_TICKS;
        this.computeMagmaCubeDestination();
    }

    /** The cube always lands 3 blocks directly ahead of the mob, at its feet level. */
    private void computeMagmaCubeDestination()
    {
        Vec3 look = this.getViewVector(1.0F);
        double dx = look.x;
        double dz = look.z;
        double length = Math.sqrt(dx * dx + dz * dz);
        if (length < 1.0E-4) {
            dx = 0.0;
            dz = -1.0;
        } else {
            dx /= length;
            dz /= length;
        }
        this.magmaCubeDestination = new Vec3(
            this.getX() + dx * MAGMA_CUBE_SPIT_RANGE,
            this.getY(),
            this.getZ() + dz * MAGMA_CUBE_SPIT_RANGE
        );
    }

    /** Lands a randomly-sized (1 to 3) magma cube where the cube animation ended. */
    private void spawnMagmaCube()
    {
        Vec3 destination = this.magmaCubeDestination;
        if (destination == null) {
            return;
        }
        MagmaCube cube = new MagmaCube(EntityType.MAGMA_CUBE, this.level());
        cube.setSize(this.random.nextInt(3), true);
        cube.moveTo(destination.x, destination.y, destination.z, this.getYRot(), 0.0F);
        this.level().addFreshEntity(cube);
        this.magmaCubeDestination = null;
    }

    /** Starts the submerge animation; the teleport happens when it finishes. */
    void startSubmerging()
    {
        this.setAction(Action.SUBMERGING);
        this.actionTicks = ANIMATION_TICKS;
    }

    /**
     * The submerge ended: teleport to a random spot within 5 blocks of the target, standing on the
     * ground or the lava surface below it, and start rising again with the erupt animation.
     */
    private void teleportNearTarget()
    {
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            this.startErupting();
            return;
        }
        double angle = this.random.nextDouble() * Math.PI * 2.0;
        double radius = this.random.nextDouble() * SUBMERGE_LANDING_RANGE;
        double x = target.getX() + Math.cos(angle) * radius;
        double z = target.getZ() + Math.sin(angle) * radius;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(Mth.floor(x), Mth.floor(target.getY() + 1.0), Mth.floor(z));
        double y = target.getY();
        while (cursor.getY() > this.level().getMinBuildHeight()) {
            BlockState state = this.level().getBlockState(cursor);
            if (state.isSolid() || state.getFluidState().is(FluidTags.LAVA)) {
                y = cursor.getY() + 1.0;
                break;
            }
            cursor.move(Direction.DOWN);
        }
        this.moveTo(x, y, z, this.getYRot(), 0.0F);
        this.getNavigation().stop();
        this.startErupting();
    }

    /** Starts the erupt animation after a submerge teleport. */
    private void startErupting()
    {
        this.setAction(Action.ERUPTING);
        this.actionTicks = ANIMATION_TICKS;
    }

    @Override
    protected void registerGoals()
    {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new LavaCreeperSwellGoal(this));
        this.goalSelector.addGoal(3, new LavaCreeperSubmergeGoal(this));
        this.goalSelector.addGoal(4, new LavaCreeperFireballGoal(this));
        this.goalSelector.addGoal(5, new LavaCreeperApproachGoal(this));
        this.goalSelector.addGoal(6, new AvoidEntityGoal<>(this, Ocelot.class, 6.0F, 1.0, 1.2));
        this.goalSelector.addGoal(6, new AvoidEntityGoal<>(this, Cat.class, 6.0F, 1.0, 1.2));
        this.goalSelector.addGoal(7, new LavaCreeperMeleeAttackGoal(this));
        this.goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
    }

    @Override
    public SpawnGroupData finalizeSpawn(
        ServerLevelAccessor level,
        DifficultyInstance difficulty,
        MobSpawnType spawnType,
        @Nullable SpawnGroupData spawnGroupData
    )
    {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
        this.applyDifficultyMaxHealth(difficulty.getDifficulty());
        return data;
    }

    /** 16 / 20 / 24 health on easy / normal / hard, then refills to the new maximum. */
    private void applyDifficultyMaxHealth(Difficulty difficulty)
    {
        double maxHealth = switch (difficulty) {
            case PEACEFUL, EASY -> MAX_HEALTH_EASY;
            case NORMAL -> MAX_HEALTH_NORMAL;
            default -> MAX_HEALTH_HARD;
        };
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(maxHealth);
        this.setHealth((float) maxHealth);
    }

    @Override
    public boolean canStandOnFluid(FluidState fluidState)
    {
        return fluidState.is(FluidTags.LAVA);
    }

    @Override
    public boolean checkSpawnObstruction(LevelReader level)
    {
        return level.isUnobstructed(this);
    }

    @Override
    protected PathNavigation createNavigation(Level level)
    {
        return new LavaCreeperPathNavigation(this, level);
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level)
    {
        if (level.getBlockState(pos).getFluidState().is(FluidTags.LAVA)) {
            return 10.0F;
        }
        return this.isInLava() ? Float.NEGATIVE_INFINITY : 0.0F;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos)
    {
        this.checkInsideBlocks();
        if (this.isInLava()) {
            this.resetFallDistance();
        } else {
            super.checkFallDamage(y, onGround, state, pos);
        }
    }

    /**
     * Stands on the lava surface with its whole bounding box in the air: the mob's feet rest
     * exactly at the lava surface, and whenever gravity pulls it down even slightly it is lifted
     * straight back to the surface. When its feet are sunk deeper into the lava (spawned inside a
     * pool, fell in) it is gently pushed up until it surfaces, then stands.
     */
    private void floatLavaCreeper()
    {
        BlockPos pos = this.blockPosition();
        FluidState fluid = this.level().getFluidState(pos);
        if (!fluid.is(FluidTags.LAVA)) {
            return;
        }
        double surface = pos.getY() + fluid.getHeight(this.level(), pos);
        if (this.getY() < surface - 0.25) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.5).add(0.0, 0.05, 0.0));
        } else {
            this.setOnGround(true);
            if (this.getY() < surface) {
                this.setPos(this.getX(), surface, this.getZ());
            }
            this.setDeltaMovement(this.getDeltaMovement().x, 0.0, this.getDeltaMovement().z);
        }
    }

    /**
     * Never jumps while on or in lava: like a strider the mob just stands and walks on the lava
     * surface, where there is no solid ground to jump off. On solid ground jumping works as usual.
     */
    @Override
    public void setJumping(boolean jumping)
    {
        if (!this.level().getFluidState(this.blockPosition()).is(FluidTags.LAVA)) {
            super.setJumping(jumping);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount)
    {
        if (source.getDirectEntity() instanceof Snowball) {
            return false;
        }
        return super.hurt(source, amount);
    }

    /**
     * Strider-style ground navigation that treats lava as walkable: lava nodes and fire-damage
     * nodes are valid and a lava block is a stable destination, so the mob can path straight
     * across the basalt deltas' lava fields.
     */
    private static class LavaCreeperPathNavigation extends GroundPathNavigation
    {
        private LavaCreeperPathNavigation(Mob mob, Level level)
        {
            super(mob, level);
        }

        @Override
        protected PathFinder createPathFinder(int maxVisitedNodes)
        {
            this.nodeEvaluator = new WalkNodeEvaluator();
            this.nodeEvaluator.setCanPassDoors(true);
            return new PathFinder(this.nodeEvaluator, maxVisitedNodes);
        }

        @Override
        protected boolean hasValidPathType(PathType pathType)
        {
            return pathType != PathType.LAVA && pathType != PathType.DAMAGE_FIRE && pathType != PathType.DANGER_FIRE
                ? super.hasValidPathType(pathType)
                : true;
        }

        @Override
        public boolean isStableDestination(BlockPos pos)
        {
            return this.level.getBlockState(pos).is(Blocks.LAVA) || super.isStableDestination(pos);
        }
    }
}

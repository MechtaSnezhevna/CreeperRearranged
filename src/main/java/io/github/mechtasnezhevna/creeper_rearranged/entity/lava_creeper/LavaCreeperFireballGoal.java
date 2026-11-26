package io.github.mechtasnezhevna.creeper_rearranged.entity.lava_creeper;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

/**
 * The lava creeper's ranged attack: once a target is within 10 blocks it stands its ground, faces
 * the target and fires one small fireball every 5 seconds. After every three fireballs the next
 * shot becomes the magma cube spit instead. The goal keeps control for the whole fire_ball and
 * cube animations - the actual timing and projectiles are driven by {@link LavaCreeper#tickActions()}.
 */
public class LavaCreeperFireballGoal extends Goal
{
    private final LavaCreeper lavaCreeper;

    public LavaCreeperFireballGoal(LavaCreeper lavaCreeper)
    {
        this.lavaCreeper = lavaCreeper;
        this.setFlags(EnumSet.of(Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse()
    {
        if (this.lavaCreeper.isBusy()
            || this.lavaCreeper.getSwellDir() > 0
            || this.lavaCreeper.getHealth() < LavaCreeper.EXPLODE_HEALTH_THRESHOLD) {
            return false;
        }
        LivingEntity target = this.lavaCreeper.getTarget();
        return target != null
            && target.isAlive()
            && this.lavaCreeper.canAttack(target)
            && this.lavaCreeper.distanceToSqr(target) <= LavaCreeper.FIREBALL_RANGE_SQUARED;
    }

    @Override
    public boolean canContinueToUse()
    {
        // Hold control through the fire_ball animation and the following magma cube spit.
        if (this.lavaCreeper.getAction() == LavaCreeper.Action.FIRING
            || this.lavaCreeper.getAction() == LavaCreeper.Action.SPITTING) {
            return true;
        }
        return this.canUse();
    }

    @Override
    public void start()
    {
        this.lavaCreeper.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick()
    {
        return true;
    }

    @Override
    public void tick()
    {
        LivingEntity target = this.lavaCreeper.getTarget();
        if (target != null && target.isAlive()) {
            this.lavaCreeper.getLookControl().setLookAt(target, 30.0F, 30.0F);
        }
        if (this.lavaCreeper.getAction() == LavaCreeper.Action.NONE
            && --this.lavaCreeper.fireballCooldown <= 0) {
            if (this.lavaCreeper.fireballCount >= LavaCreeper.FIREBALLS_BEFORE_CUBE) {
                this.lavaCreeper.startSpitting();
            } else {
                this.lavaCreeper.startFiring();
            }
        }
    }
}

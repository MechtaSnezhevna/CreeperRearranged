package io.github.mechtasnezhevna.creeper_rearranged.entity.lava_creeper;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

/**
 * The lava creeper's self-destruction, active only below 6 health: it locks onto the target,
 * waits until the target is within 2 blocks and runs the vanilla creeper fuse (the fuse itself is
 * handled by the creeper base class). At higher health it never swells on its own, but an ignited
 * fuse (flint and steel) keeps the goal in control so the mob stands still while it burns.
 */
public class LavaCreeperSwellGoal extends Goal
{
    private final LavaCreeper lavaCreeper;
    @Nullable
    private LivingEntity target;

    public LavaCreeperSwellGoal(LavaCreeper lavaCreeper)
    {
        this.lavaCreeper = lavaCreeper;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse()
    {
        if (this.lavaCreeper.getSwellDir() > 0) {
            return true;
        }
        if (this.lavaCreeper.getHealth() >= LavaCreeper.EXPLODE_HEALTH_THRESHOLD) {
            return false;
        }
        LivingEntity target = this.lavaCreeper.getTarget();
        return target != null && target.isAlive() && this.lavaCreeper.distanceToSqr(target) < LavaCreeper.EXPLODE_RANGE_SQUARED;
    }

    @Override
    public boolean canContinueToUse()
    {
        if (this.lavaCreeper.getSwellDir() > 0) {
            return true;
        }
        LivingEntity target = this.lavaCreeper.getTarget();
        return target != null && target.isAlive() && this.lavaCreeper.distanceToSqr(target) < LavaCreeper.EXPLODE_RANGE_SQUARED;
    }

    @Override
    public void start()
    {
        this.lavaCreeper.getNavigation().stop();
        this.target = this.lavaCreeper.getTarget();
    }

    @Override
    public void stop()
    {
        this.target = null;
    }

    @Override
    public boolean requiresUpdateEveryTick()
    {
        return true;
    }

    @Override
    public void tick()
    {
        if (this.target == null) {
            this.lavaCreeper.setSwellDir(-1);
        } else if (this.lavaCreeper.distanceToSqr(this.target) > 49.0) {
            this.lavaCreeper.setSwellDir(-1);
        } else if (!this.lavaCreeper.getSensing().hasLineOfSight(this.target)) {
            this.lavaCreeper.setSwellDir(-1);
        } else {
            this.lavaCreeper.setSwellDir(1);
        }
    }
}

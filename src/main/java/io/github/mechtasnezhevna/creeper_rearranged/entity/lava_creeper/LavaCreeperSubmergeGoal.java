package io.github.mechtasnezhevna.creeper_rearranged.entity.lava_creeper;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

/**
 * When the target is more than 10 blocks away the lava creeper sinks into the ground (submerge
 * animation), teleports to a random spot within 5 blocks of the target and rises again (erupt
 * animation). A completed submerge starts a 15-second cooldown before the next one; the goal holds
 * control for the whole sequence so the mob never moves while the animations play.
 */
public class LavaCreeperSubmergeGoal extends Goal
{
    private final LavaCreeper lavaCreeper;

    public LavaCreeperSubmergeGoal(LavaCreeper lavaCreeper)
    {
        this.lavaCreeper = lavaCreeper;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse()
    {
        if (this.lavaCreeper.isBusy()
            || this.lavaCreeper.getHealth() < LavaCreeper.EXPLODE_HEALTH_THRESHOLD
            || this.lavaCreeper.submergeCooldown > 0) {
            return false;
        }
        LivingEntity target = this.lavaCreeper.getTarget();
        return target != null
            && target.isAlive()
            && this.lavaCreeper.canAttack(target)
            && this.lavaCreeper.distanceToSqr(target) > LavaCreeper.SUBMERGE_TRIGGER_RANGE_SQUARED;
    }

    @Override
    public boolean canContinueToUse()
    {
        // Hold control through the submerge and erupt animations.
        if (this.lavaCreeper.getAction() == LavaCreeper.Action.SUBMERGING
            || this.lavaCreeper.getAction() == LavaCreeper.Action.ERUPTING) {
            return true;
        }
        if (this.lavaCreeper.getHealth() < LavaCreeper.EXPLODE_HEALTH_THRESHOLD || this.lavaCreeper.submergeCooldown > 0) {
            return false;
        }
        LivingEntity target = this.lavaCreeper.getTarget();
        return target != null
            && target.isAlive()
            && this.lavaCreeper.distanceToSqr(target) > LavaCreeper.SUBMERGE_TRIGGER_RANGE_SQUARED;
    }

    @Override
    public void start()
    {
        this.lavaCreeper.getNavigation().stop();
        this.lavaCreeper.startSubmerging();
    }

    @Override
    public boolean requiresUpdateEveryTick()
    {
        return true;
    }

    @Override
    public void tick()
    {
        // The submerge-erupt sequence is driven entirely by the lava creeper's action machine.
    }
}

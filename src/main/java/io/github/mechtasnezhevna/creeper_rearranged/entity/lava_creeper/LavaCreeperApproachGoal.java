package io.github.mechtasnezhevna.creeper_rearranged.entity.lava_creeper;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

/**
 * Walks the lava creeper toward its target until it reaches the 10-block fireball range. This is
 * the ranged attacker's way of closing distance: it never sprints after its target like a vanilla
 * creeper - the submerge teleport handles anything farther than 10 blocks, and once the submerge
 * is on cooldown this goal covers the gap.
 */
public class LavaCreeperApproachGoal extends Goal
{
    private final LavaCreeper lavaCreeper;

    public LavaCreeperApproachGoal(LavaCreeper lavaCreeper)
    {
        this.lavaCreeper = lavaCreeper;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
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
            && this.lavaCreeper.distanceToSqr(target) > LavaCreeper.FIREBALL_RANGE_SQUARED;
    }

    @Override
    public boolean canContinueToUse()
    {
        if (this.lavaCreeper.isBusy()
            || this.lavaCreeper.getSwellDir() > 0
            || this.lavaCreeper.getHealth() < LavaCreeper.EXPLODE_HEALTH_THRESHOLD) {
            return false;
        }
        LivingEntity target = this.lavaCreeper.getTarget();
        return target != null
            && target.isAlive()
            && this.lavaCreeper.distanceToSqr(target) > LavaCreeper.FIREBALL_RANGE_SQUARED;
    }

    @Override
    public void start()
    {
        LivingEntity target = this.lavaCreeper.getTarget();
        if (target != null) {
            this.lavaCreeper.getNavigation().moveTo(target, 1.0);
        }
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
        if (target == null || !target.isAlive()) {
            return;
        }
        this.lavaCreeper.getLookControl().setLookAt(target, 30.0F, 30.0F);
        if (this.lavaCreeper.getNavigation().isDone()) {
            this.lavaCreeper.getNavigation().moveTo(target, 1.0);
        }
    }
}

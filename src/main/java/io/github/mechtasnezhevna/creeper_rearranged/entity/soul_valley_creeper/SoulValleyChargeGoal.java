package io.github.mechtasnezhevna.creeper_rearranged.entity.soul_valley_creeper;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

/**
 * Drives the soul-lost charge cycle: every 10 to 100 seconds it picks a random creature more than
 * 6 blocks away (never another creeper) as the ram target, then plays wind-up, sprint and rear-up
 * through the entity's own phase timers. The goal only steers the sprint - the wind-up and the
 * rear-up keep the creeper standing still while they play.
 */
public class SoulValleyChargeGoal extends Goal
{
    private final SoulValleyCreeper soulValleyCreeper;

    public SoulValleyChargeGoal(SoulValleyCreeper soulValleyCreeper)
    {
        this.soulValleyCreeper = soulValleyCreeper;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse()
    {
        return this.soulValleyCreeper.isSoulLost()
            && this.soulValleyCreeper.getChargeAction() == SoulValleyCreeper.ChargeAction.NONE
            && this.soulValleyCreeper.getChargeCountdown() <= 0;
    }

    @Override
    public boolean canContinueToUse()
    {
        if (!this.soulValleyCreeper.isSoulLost()
            || this.soulValleyCreeper.getChargeAction() == SoulValleyCreeper.ChargeAction.NONE) {
            return false;
        }
        return this.soulValleyCreeper.getChargeAction() != SoulValleyCreeper.ChargeAction.SPRINTING
            || this.isChargeTargetValid();
    }

    @Override
    public void start()
    {
        LivingEntity target = this.soulValleyCreeper.pickChargeTarget();
        if (target != null) {
            this.soulValleyCreeper.startCharge(target);
        } else {
            this.soulValleyCreeper.resetChargeCountdown();
        }
    }

    @Override
    public void tick()
    {
        SoulValleyCreeper.ChargeAction action = this.soulValleyCreeper.getChargeAction();
        if (action == SoulValleyCreeper.ChargeAction.SPRINTING) {
            this.soulValleyCreeper.tickChargeSprint();
        } else if (action != SoulValleyCreeper.ChargeAction.NONE) {
            LivingEntity target = this.soulValleyCreeper.getChargeTarget();
            if (target != null) {
                this.soulValleyCreeper.getLookControl().setLookAt(target, 30.0F, 30.0F);
            }
        }
    }

    @Override
    public void stop()
    {
        this.soulValleyCreeper.finishCharge(false);
    }

    private boolean isChargeTargetValid()
    {
        LivingEntity target = this.soulValleyCreeper.getChargeTarget();
        return target != null && target.isAlive()
            && this.soulValleyCreeper.distanceToSqr(target) <= SoulValleyCreeper.CHARGE_TARGET_MAX_DISTANCE_SQUARED;
    }
}

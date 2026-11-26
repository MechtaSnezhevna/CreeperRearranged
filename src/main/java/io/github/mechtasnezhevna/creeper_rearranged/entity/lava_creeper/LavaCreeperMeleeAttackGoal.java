package io.github.mechtasnezhevna.creeper_rearranged.entity.lava_creeper;

import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;

/**
 * Below 6 health the lava creeper abandons its ranged attacks and chases the target like a vanilla
 * creeper, sprinting in to finish with the 2-block self-destruction handled by
 * {@link LavaCreeperSwellGoal}.
 */
public class LavaCreeperMeleeAttackGoal extends MeleeAttackGoal
{
    private final LavaCreeper lavaCreeper;

    public LavaCreeperMeleeAttackGoal(LavaCreeper lavaCreeper)
    {
        super(lavaCreeper, 1.0, false);
        this.lavaCreeper = lavaCreeper;
    }

    @Override
    public boolean canUse()
    {
        return this.lavaCreeper.getHealth() < LavaCreeper.EXPLODE_HEALTH_THRESHOLD && super.canUse();
    }

    @Override
    public boolean canContinueToUse()
    {
        return this.lavaCreeper.getHealth() < LavaCreeper.EXPLODE_HEALTH_THRESHOLD && super.canContinueToUse();
    }
}

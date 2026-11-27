package io.github.mechtasnezhevna.creeper_rearranged.entity.soul_valley_creeper;

import net.minecraft.world.entity.ai.goal.SwellGoal;

/**
 * The vanilla creeper swell goal, active only while the soul is still burning. Once the creeper is
 * soul-lost it never swells or detonates again; the charge and flee goals take over instead.
 */
public class SoulValleyCreeperSwellGoal extends SwellGoal
{
    private final SoulValleyCreeper soulValleyCreeper;

    public SoulValleyCreeperSwellGoal(SoulValleyCreeper soulValleyCreeper)
    {
        super(soulValleyCreeper);
        this.soulValleyCreeper = soulValleyCreeper;
    }

    @Override
    public boolean canUse()
    {
        return !this.soulValleyCreeper.isSoulLost() && super.canUse();
    }
}

package io.github.mechtasnezhevna.creeper_rearranged.entity.soul_valley_creeper;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

/**
 * The soul-lost creeper's flight: while anything hostile is within 8 blocks it walks away from it
 * and keeps at least 8 blocks of distance. It yields as soon as a charge is winding up or the
 * charge countdown reaches zero, and it stops once the target is far enough.
 */
public class SoulValleyFleeGoal extends Goal
{
    private final SoulValleyCreeper soulValleyCreeper;
    private double wantedX;
    private double wantedY;
    private double wantedZ;

    public SoulValleyFleeGoal(SoulValleyCreeper soulValleyCreeper)
    {
        this.soulValleyCreeper = soulValleyCreeper;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse()
    {
        LivingEntity target = this.soulValleyCreeper.getTarget();
        if (target == null || !target.isAlive()) {
            return false;
        }
        if (this.soulValleyCreeper.isCharging() || this.soulValleyCreeper.getChargeCountdown() <= 0) {
            return false;
        }
        if (this.soulValleyCreeper.distanceToSqr(target) >= SoulValleyCreeper.FLEE_RANGE_SQUARED) {
            return false;
        }
        Vec3 wantedPos = this.pickAwayPos(target);
        if (wantedPos == null) {
            return false;
        }
        this.wantedX = wantedPos.x;
        this.wantedY = wantedPos.y;
        this.wantedZ = wantedPos.z;
        return true;
    }

    @Override
    public boolean canContinueToUse()
    {
        LivingEntity target = this.soulValleyCreeper.getTarget();
        return target != null && target.isAlive()
            && !this.soulValleyCreeper.isCharging()
            && this.soulValleyCreeper.getChargeCountdown() > 0
            && this.soulValleyCreeper.distanceToSqr(target) < SoulValleyCreeper.FLEE_RANGE_SQUARED
            && !this.soulValleyCreeper.getNavigation().isDone();
    }

    @Override
    public void start()
    {
        this.soulValleyCreeper.getNavigation().moveTo(this.wantedX, this.wantedY, this.wantedZ, 1.0);
    }

    @Override
    public void stop()
    {
        this.soulValleyCreeper.getNavigation().stop();
    }

    /** A walkable spot roughly 10 blocks further away from the target, with a little jitter. */
    @Nullable
    private Vec3 pickAwayPos(LivingEntity target)
    {
        Vec3 away = this.soulValleyCreeper.position().subtract(target.position()).normalize();
        RandomSource random = this.soulValleyCreeper.getRandom();
        for (int i = 0; i < 10; i++) {
            BlockPos pos = BlockPos.containing(
                this.soulValleyCreeper.getX() + away.x * 10.0 + random.nextInt(7) - 3,
                this.soulValleyCreeper.getY() + random.nextInt(3) - 1,
                this.soulValleyCreeper.getZ() + away.z * 10.0 + random.nextInt(7) - 3
            );
            if (this.soulValleyCreeper.getWalkTargetValue(pos) >= 0.0F) {
                return Vec3.atBottomCenterOf(pos);
            }
        }
        return null;
    }
}


package com.punkhye.djobnogadje.entities;

import com.punkhye.djobnogadje.blocks.BatutBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public class BatutJumpGoal extends Goal {

    private final PathfinderMob mob;

    private BlockPos target;

    private int jumpTime;
    private long nextAllowedTime;

    private boolean arrived;
    private boolean finished;

    public BatutJumpGoal(PathfinderMob mob) {
        this.mob = mob;

        this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (mob.level().isClientSide()
                || mob.level().getGameTime() < nextAllowedTime) {
            return false;
        }

        // Random chance to start the trampoline behavior
        if (mob.getRandom().nextInt(100) != 0) {
            return false;
        }

        target = findNearestBatut();

        return target != null;
    }

    private BlockPos findNearestBatut() {
        BlockPos origin = mob.blockPosition();

        BlockPos nearest = null;
        double nearestDistance = Double.MAX_VALUE;

        for (BlockPos pos : BlockPos.betweenClosed(
                origin.offset(-12, -3, -12),
                origin.offset(12, 3, 12))) {

            if (mob.level().getBlockState(pos)
                    .getBlock() instanceof BatutBlock) {

                double distance = mob.distanceToSqr(
                        pos.getX() + 0.5,
                        pos.getY() + 0.5,
                        pos.getZ() + 0.5
                );

                if (distance < nearestDistance) {
                    nearestDistance = distance;
                    nearest = pos.immutable();
                }
            }
        }

        return nearest;
    }

    @Override
    public void start() {
        arrived = false;
        finished = false;

        mob.getNavigation().moveTo(
                target.getX() + 0.5,
                target.getY() + 1,
                target.getZ() + 0.5,
                1.0
        );
    }

    @Override
    public boolean canContinueToUse() {
        return !finished;
    }

    @Override
    public void tick() {

        if (!arrived) {

            if (mob.distanceToSqr(
                    target.getX() + 0.5,
                    target.getY() + 1,
                    target.getZ() + 0.5
            ) < 2.25
                    && mob.getBlockStateOn().getBlock() instanceof BatutBlock) {

                arrived = true;

                jumpTime = 400 + mob.getRandom().nextInt(201);

                mob.getNavigation().stop();

            } else if (mob.getNavigation().isDone()) {

                finished = true;

                nextAllowedTime =
                        mob.level().getGameTime() + 1200;

                BatutBlock.resetCharge(mob.getUUID());
            }

            return;
        }

        // priklyuchva s goal-a
        if (jumpTime-- <= 0) {

            finished = true;

            nextAllowedTime =
                    mob.level().getGameTime() + 1200;

            // resetva skoka
            BatutBlock.resetCharge(mob.getUUID());

            // maha se ot batuta
            double angle =
                    mob.getRandom().nextDouble() * Math.PI * 2;

            mob.getNavigation().moveTo(
                    mob.getX() + Math.cos(angle) * 5,
                    mob.getY(),
                    mob.getZ() + Math.sin(angle) * 5,
                    1.0
            );

            return;
        }

        // skacha na batuta
        if (mob.onGround()
                && mob.getBlockStateOn().getBlock() instanceof BatutBlock) {

            mob.getJumpControl().jump();
        }
    }

    @Override
    public void stop() {
        if (!arrived && !finished) {
            nextAllowedTime =
                    mob.level().getGameTime() + 1200;

            BatutBlock.resetCharge(mob.getUUID());
        }
    }
}

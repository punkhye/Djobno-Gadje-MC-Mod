
package com.punkhye.djobnogadje.entities;

import java.util.Comparator;
import java.util.EnumSet;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.core.particles.ParticleTypes;

public class SissFollowKsiorGoal extends Goal {

    private final SissEntity siss;
    private KsiorEntity target;

    private int pathCooldown;
    private int togetherTimer;
    private int nextHeartTime;

    private boolean spendingTimeTogether;

    public SissFollowKsiorGoal(SissEntity siss) {
        this.siss = siss;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        var ksiors = siss.level().getEntitiesOfClass(
                KsiorEntity.class,
                siss.getBoundingBox().inflate(16.0D),
                KsiorEntity::isAlive
        );

        target = ksiors.stream()
                .min(Comparator.comparingDouble(siss::distanceToSqr))
                .orElse(null);

        return target != null;
    }

    @Override
    public boolean canContinueToUse() {
        return target != null
                && target.isAlive()
                && siss.distanceToSqr(target) <= 256.0D;
    }

    @Override
    public void start() {
        pathCooldown = 0;
        spendingTimeTogether = false;
    }

    @Override
    public void stop() {
        siss.getNavigation().stop();
        target = null;
        spendingTimeTogether = false;
    }

    @Override
    public void tick() {
        if (target == null) return;

        siss.getLookControl().setLookAt(target, 30.0F, 30.0F);

        double distance = siss.distanceToSqr(target);

        if (spendingTimeTogether) {
            siss.getNavigation().stop();

            siss.getLookControl().setLookAt(target, 30.0F, 30.0F);
            target.getLookControl().setLookAt(siss, 30.0F, 30.0F);

            if (nextHeartTime <= 0) {
                if (siss.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {

                    serverLevel.sendParticles(
                            ParticleTypes.HEART,
                            siss.getX(),
                            siss.getY() + siss.getBbHeight() + 0.3D,
                            siss.getZ(),
                            5,
                            0.3D, 0.2D, 0.3D,
                            0.02D
                    );

                    serverLevel.sendParticles(
                            ParticleTypes.HEART,
                            target.getX(),
                            target.getY() + target.getBbHeight() + 0.3D,
                            target.getZ(),
                            5,
                            0.3D, 0.2D, 0.3D,
                            0.02D
                    );
                }

                nextHeartTime = 20;
            }

            nextHeartTime--;
            togetherTimer--;

            if (togetherTimer <= 0) {
                spendingTimeTogether = false;
                nextHeartTime = 0;
            }

            return;
        }

        if (distance > 6.25D) {
            if (--pathCooldown <= 0 || siss.getNavigation().isDone()) {
                siss.getNavigation().moveTo(target, 1.0D);
                pathCooldown = 10;
            }
        } else {
            siss.getNavigation().stop();

            if (togetherTimer <= 0) {
                spendingTimeTogether = true;
                togetherTimer = 100;
            }
        }

    }
}

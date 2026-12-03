
package com.punkhye.djobnogadje.entities;

import com.punkhye.djobnogadje.DjobnoGadje;

import java.util.Comparator;
import java.util.EnumSet;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class DiamondPickupGoal extends Goal {

    private final KsiorEntity mob;
    private ItemEntity target;

    private int pathCooldown;
    private int admireTimer;
    private boolean admiring;

    public DiamondPickupGoal(KsiorEntity mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (admiring) {
            return true;
        }

        var items = mob.level().getEntitiesOfClass(
                ItemEntity.class,
                mob.getBoundingBox().inflate(12.0D),
                item -> item.isAlive()
                        && item.getItem().is(Items.DIAMOND)
        );

        target = items.stream()
                .min(Comparator.comparingDouble(item -> mob.distanceToSqr(item)))
                .orElse(null);

        return target != null;
    }

    @Override
    public boolean canContinueToUse() {
        if (admiring) {
            return true;
        }

        return target != null
                && target.isAlive()
                && target.getItem().is(Items.DIAMOND)
                && mob.distanceToSqr(target) <= 144.0D;
    }

    @Override
    public void start() {
        pathCooldown = 0;
    }

    @Override
    public void stop() {
        mob.getNavigation().stop();

        if (admiring) {
            mob.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            admiring = false;
            admireTimer = 0;
        }

        target = null;
    }

    @Override
    public void tick() {

        if (admiring) {
            mob.getNavigation().stop();

            // Gleda diamanta v rukata si
            mob.getLookControl().setLookAt(
                    mob.getX(),
                    mob.getEyeY() - 0.3D,
                    mob.getZ(),
                    30.0F,
                    30.0F
            );

            admireTimer--;

            if (admireTimer <= 0) {
                mob.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);

                giveReward();

                admiring = false;
                target = null;
            }

            return;
        }

        if (target == null) {
            return;
        }

        mob.getLookControl().setLookAt(target, 30.0F, 30.0F);

        double dx = mob.getX() - target.getX();
        double dz = mob.getZ() - target.getZ();

        double horizontalDistance = Math.sqrt(dx * dx + dz * dz);
        double verticalDistance = Math.abs(mob.getY() - target.getY());

        // Vzima samo edin diamant
        if (horizontalDistance <= 1.5D && verticalDistance <= 2.0D) {

            var stack = target.getItem();

            if (stack.is(Items.DIAMOND)) {

                stack.shrink(1);

                if (stack.isEmpty()) {
                    target.discard();
                }

                // Zapochva razglezhdaneto
                mob.setItemSlot(
                        EquipmentSlot.MAINHAND,
                        new ItemStack(Items.DIAMOND)
                );

                mob.getNavigation().stop();

                admiring = true;
                admireTimer = 10 + mob.getRandom().nextInt(91);
            }

            return;
        }

        // Otiva kum diamanta
        if (--pathCooldown <= 0 || mob.getNavigation().isDone()) {
            mob.getNavigation().moveTo(target, 1.0D);
            pathCooldown = 10;
        }
    }

    private void giveReward() {

        if (!(mob.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        int chance = mob.getRandom().nextInt(100);

        if (chance < 50) {
            mob.spawnAtLocation(
                    serverLevel,
                    new ItemStack(DjobnoGadje.BATUT_BLOCK_ITEM.get())
            );
        } else if (chance < 75) {
            mob.spawnAtLocation(
                    serverLevel,
                    new ItemStack(DjobnoGadje.MUSIC_DISC_BATUT.get())
            );
        } else {
            mob.spawnAtLocation(
                    serverLevel,
                    new ItemStack(DjobnoGadje.MUSIC_DISC_DJOBNOGADJE.get())
            );
        }
    }
}


package com.punkhye.djobnogadje.entities;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;



public class KsiorEntity extends PathfinderMob {
    private int revengeTimer = 0;
    private int explosionCooldown = 0;

    public KsiorEntity(EntityType<? extends KsiorEntity> entityType, Level level) {
        super(entityType, level);

    }

    @Override
    protected void registerGoals() {

        // udriiiiiiiiii
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2D, true));

        // dvijeniq i pokoi
        this.goalSelector.addGoal(5, new RandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        // napada hostile mobs
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Monster.class, true) {
            @Override
            public boolean canUse() {
                return revengeTimer <= 0 && super.canUse();
            }
        });
        //vzima diamanti
        this.goalSelector.addGoal(2, new DiamondPickupGoal(this));

        //da iska da skacha na batut
        this.goalSelector.addGoal(3, new BatutJumpGoal(this));

    }




    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 500.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 5.0)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }


    public void startRevenge(Player player) {
        this.setTarget(player);
        this.revengeTimer = Integer.MAX_VALUE;
        this.explosionCooldown = 0;

        this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.50);
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(15.0);
        this.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(48.0);
        this.getNavigation().moveTo(player, 1.8D);
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (this.level().isClientSide() || revengeTimer <= 0 || !this.isAlive()) {
            return;
        }

        revengeTimer--;

        if (explosionCooldown > 0) {
            explosionCooldown--;
            return;
        }

        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.EXPLOSION_EMITTER,
                    this.getX(),
                    this.getY() + this.getBbHeight() / 2.0D,
                    this.getZ(),
                    3,
                    1.5D, 1.0D, 1.5D,
                    0.0D
            );

            serverLevel.sendParticles(
                    ParticleTypes.LARGE_SMOKE,
                    this.getX(),
                    this.getY() + this.getBbHeight() / 2.0D,
                    this.getZ(),
                    20,
                    1.5D, 1.0D, 1.5D,
                    0.05D
            );

            serverLevel.playSound(
                    null,
                    this.getX() + (this.getRandom().nextDouble() - 0.5D) * 8.0D,
                    this.getY() + this.getRandom().nextDouble() * 3.0D,
                    this.getZ() + (this.getRandom().nextDouble() - 0.5D) * 8.0D,
                    SoundEvents.GENERIC_EXPLODE.value(),
                    SoundSource.HOSTILE,
                    4.0F,
                    0.8F + this.getRandom().nextFloat() * 0.4F
            );
            explosionCooldown = 5;
        }
    }

}

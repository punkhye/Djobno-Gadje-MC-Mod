package com.punkhye.djobnogadje.entities;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "djobnogadje")
public class SissDeathHandler {

    @SubscribeEvent
    public static void onSissDeath(LivingDeathEvent event) {

        if (!(event.getEntity() instanceof SissEntity siss)) {
            return;
        }

        if (!(event.getSource().getEntity() instanceof Player player)) {
            return;
        }

        var ksiors = siss.level().getEntitiesOfClass(
                KsiorEntity.class,
                siss.getBoundingBox().inflate(32.0D),
                KsiorEntity::isAlive
        );

        for (KsiorEntity ksior : ksiors) {
            ksior.startRevenge(player);
        }
    }
}
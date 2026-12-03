package com.punkhye.djobnogadje.entities;

import com.punkhye.djobnogadje.DjobnoGadje;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, DjobnoGadje.MODID);

    public static final RegistryObject<EntityType<KsiorEntity>> KSIOR =
            ENTITY_TYPES.register("ksior", () ->
                    EntityType.Builder.of(KsiorEntity::new, MobCategory.CREATURE)
                            .sized(0.6F, 1.8F)
                            .build(ResourceKey.create(
                                    Registries.ENTITY_TYPE,
                                    ResourceLocation.fromNamespaceAndPath(
                                            DjobnoGadje.MODID, "ksior"
                                    )
                            ))
            );

    public static final RegistryObject<EntityType<SissEntity>> SISS =
            ENTITY_TYPES.register("siss", () ->
                    EntityType.Builder.of(SissEntity::new, MobCategory.CREATURE)
                            .sized(0.6F, 1.8F)
                            .build(ResourceKey.create(
                                    Registries.ENTITY_TYPE,
                                    ResourceLocation.fromNamespaceAndPath(
                                            DjobnoGadje.MODID, "siss"
                                    )
                            ))
            );

    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(KSIOR.get(), KsiorEntity.createAttributes().build());
        event.put(SISS.get(), SissEntity.createAttributes().build());
    }
}

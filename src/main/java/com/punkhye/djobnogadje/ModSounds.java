
package com.punkhye.djobnogadje;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModSounds {

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, DjobnoGadje.MODID);

    public static final RegistryObject<SoundEvent> BATUT_SONG =
            SOUND_EVENTS.register("batut_song", () ->
                    SoundEvent.createVariableRangeEvent(
                            ResourceLocation.fromNamespaceAndPath(
                                    DjobnoGadje.MODID,
                                    "batut_song"
                            )
                    )
            );

    public static final RegistryObject<SoundEvent> DJOBNO_GADJE =
            SOUND_EVENTS.register("djobno_gadje", () ->
                    SoundEvent.createVariableRangeEvent(
                            ResourceLocation.fromNamespaceAndPath(
                                    DjobnoGadje.MODID,
                                    "djobno_gadje"
                            )
                    )
            );
}

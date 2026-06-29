package com.scrili.capturepoint.sound;

import com.scrili.capturepoint.CapturePointMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class CapturePointSounds {

    public static final DeferredRegister<SoundEvent> SOUNDS =
        DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, CapturePointMod.MOD_ID);

    /** Played when a point is fully captured */
    public static final RegistryObject<SoundEvent> CAPTURE_COMPLETE = register("capture_complete");

    private static RegistryObject<SoundEvent> register(String name) {
        ResourceLocation loc = new ResourceLocation(CapturePointMod.MOD_ID, name);
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(loc));
    }
}

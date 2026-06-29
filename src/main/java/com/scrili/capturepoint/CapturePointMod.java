package com.scrili.capturepoint;

import com.scrili.capturepoint.network.PacketHandler;
import com.scrili.capturepoint.sound.CapturePointSounds;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(CapturePointMod.MOD_ID)
public class CapturePointMod {

    public static final String MOD_ID = "capturepoint";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    public CapturePointMod() {
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        bus.addListener(this::setup);
        CapturePointSounds.SOUNDS.register(bus);
    }

    private void setup(FMLCommonSetupEvent event) {
        PacketHandler.register();
        LOGGER.info("CapturePoint mod loaded");
    }
}

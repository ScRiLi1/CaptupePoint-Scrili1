package com.scrili.capturepoint.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Set;
import java.util.stream.Collectors;

@Mod.EventBusSubscriber(Dist.CLIENT)
public class CapturePointRenderer {

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Set<String> activeIds = ClientPointData.POINTS.stream()
            .map(p -> p.id())
            .collect(Collectors.toSet());

        // Tick animation for active points
        for (var p : ClientPointData.POINTS) {
            HudAnimState.tick(p.id(), p.progress());
        }

        // Clean up removed points
        HudAnimState.getIds().removeIf(id -> !activeIds.contains(id));
    }
}

package com.scrili.capturepoint.client;

import java.util.HashMap;
import java.util.Map;

/** Stores smoothly animated progress values per point id. */
public class HudAnimState {

    private static final Map<String, Float> animProgress = new HashMap<>();

    /** Call every client tick to lerp toward target */
    public static void tick(String id, float target) {
        float current = animProgress.getOrDefault(id, target);
        // lerp speed: ~10% per tick toward target
        animProgress.put(id, current + (target - current) * 0.15f);
    }

    public static float get(String id) {
        return animProgress.getOrDefault(id, 0f);
    }

    public static void remove(String id) {
        animProgress.remove(id);
    }

    public static java.util.Set<String> getIds() {
        return animProgress.keySet();
    }
}

package com.scrili.capturepoint.point;

import com.scrili.capturepoint.team.Team;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.*;

public class CapturePointManager {

    private static final Map<String, CapturePoint> points = new LinkedHashMap<>();

    public static CapturePoint create(String id, BlockPos center) {
        CapturePoint cp = new CapturePoint(id, center);
        points.put(id, cp);
        return cp;
    }

    public static boolean remove(String id) {
        return points.remove(id) != null;
    }

    public static CapturePoint get(String id) {
        return points.get(id);
    }

    public static Collection<CapturePoint> getAll() {
        return points.values();
    }

    public static boolean exists(String id) {
        return points.containsKey(id);
    }

    public static void clearAll() {
        points.clear();
    }

    /** Tick all points — called from server tick event */
    public static void tickAll(ServerLevel level) {
        List<ServerPlayer> players = level.players();

        for (CapturePoint cp : points.values()) {
            int red = 0, blue = 0;

            for (ServerPlayer player : players) {
                if (!cp.isInside(player.blockPosition())) continue;
                Team team = Team.ofPlayer(player.getUUID());
                if (team == Team.RED) red++;
                else if (team == Team.BLUE) blue++;
            }

            if (red == 0 && blue == 0) {
                cp.tickEmpty();
            } else {
                cp.tick(level, red, blue);
            }
            cp.setPlayerCounts(red, blue);
        }
    }
}

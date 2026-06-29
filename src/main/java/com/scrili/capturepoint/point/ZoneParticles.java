package com.scrili.capturepoint.point;

import com.scrili.capturepoint.team.Team;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.joml.Vector3f;

public class ZoneParticles {

    private static int tick = 0;

    /** Call from server tick. Spawns border particles every 10 ticks. */
    public static void tick(Level level) {
        if (!(level instanceof ServerLevel sl)) return;
        if (++tick % 10 != 0) return;

        for (CapturePoint cp : CapturePointManager.getAll()) {
            spawnBorder(sl, cp);
        }
    }

    private static void spawnBorder(ServerLevel level, CapturePoint cp) {
        int cx = cp.getCenter().getX();
        int cy = cp.getCenter().getY();
        int cz = cp.getCenter().getZ();
        int rx = cp.getRadiusX();
        int rz = cp.getRadiusZ();

        // Step: 1 particle per block up to radius 10, then scale up to avoid spam
        int step = Math.max(1, Math.max(rx, rz) / 10);

        Vector3f color = teamColor(cp.getOwner());
        DustParticleOptions dust = new DustParticleOptions(color, 1.0f);

        for (int i = -rx; i <= rx; i += step) {
            spawnAt(level, dust, cx + i, cy, cz - rz);
            spawnAt(level, dust, cx + i, cy, cz + rz);
        }
        for (int i = -rz + step; i < rz; i += step) {
            spawnAt(level, dust, cx - rx, cy, cz + i);
            spawnAt(level, dust, cx + rx, cy, cz + i);
        }
    }

    private static void spawnAt(ServerLevel level, DustParticleOptions dust, int x, int y, int z) {
        // Find the highest solid block at this X/Z and spawn just above it
        int topY = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, x, z);
        level.sendParticles(dust, x + 0.5, topY + 0.1, z + 0.5, 2, 0.2, 0.1, 0.2, 0);
    }

    private static Vector3f teamColor(Team owner) {
        if (owner == Team.RED)  return new Vector3f(1.0f, 0.2f, 0.2f);
        if (owner == Team.BLUE) return new Vector3f(0.2f, 0.4f, 1.0f);
        return new Vector3f(0.7f, 0.7f, 0.7f); // neutral — grey
    }
}

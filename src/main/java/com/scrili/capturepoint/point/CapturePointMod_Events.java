package com.scrili.capturepoint.point;

import com.scrili.capturepoint.sound.CapturePointSounds;
import com.scrili.capturepoint.team.Team;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import org.joml.Vector3f;

public class CapturePointMod_Events {

    public static void broadcastCapture(Level level, CapturePoint cp, Team team) {
        if (!(level instanceof ServerLevel sl)) return;
        sl.getServer().getPlayerList().broadcastSystemMessage(
            Component.literal(team.color + "[" + team.displayName + "] captured point [" + cp.getId() + "]!"),
            false
        );
        playAtPoint(sl, cp);
        spawnCaptureExplosion(sl, cp, team);
    }

    public static void broadcastLost(Level level, CapturePoint cp, Team lost, Team gained) {
        if (!(level instanceof ServerLevel sl)) return;
        sl.getServer().getPlayerList().broadcastSystemMessage(
            Component.literal(lost.color + "[" + lost.displayName + "] lost point [" + cp.getId() + "]! "
                + gained.color + "[" + gained.displayName + "] is now capturing it."),
            false
        );
    }

    private static void playAtPoint(ServerLevel level, CapturePoint cp) {
        var pos = cp.getCenter();
        level.playSound(null, pos.getX(), pos.getY(), pos.getZ(),
            CapturePointSounds.CAPTURE_COMPLETE.get(), SoundSource.MASTER, 1.0f, 1.0f);
    }

    private static void spawnCaptureExplosion(ServerLevel level, CapturePoint cp, Team team) {
        var pos = cp.getCenter();
        double cx = pos.getX() + 0.5;
        double cy = pos.getY() + 1.0;
        double cz = pos.getZ() + 0.5;

        Vector3f color = team == Team.RED
            ? new Vector3f(1.0f, 0.2f, 0.2f)
            : new Vector3f(0.2f, 0.4f, 1.0f);
        DustParticleOptions dust = new DustParticleOptions(color, 1.5f);

        // Big burst — 80 particles in all directions
        level.sendParticles(dust, cx, cy, cz, 80, 3.0, 3.0, 3.0, 0.3);

        // Vertical column burst
        level.sendParticles(dust, cx, cy, cz, 40, 0.5, 5.0, 0.5, 0.1);

        // Ring at ground level
        for (int i = 0; i < 16; i++) {
            double angle = i * Math.PI * 2 / 16;
            double rx = Math.cos(angle) * 3;
            double rz = Math.sin(angle) * 3;
            level.sendParticles(dust, cx + rx, cy, cz + rz, 5, 0.1, 0.5, 0.1, 0.05);
        }
    }
}

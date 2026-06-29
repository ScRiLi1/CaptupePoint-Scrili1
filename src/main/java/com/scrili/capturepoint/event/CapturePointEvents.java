package com.scrili.capturepoint.event;

import com.scrili.capturepoint.command.CapturePointCommand;
import com.scrili.capturepoint.network.PacketHandler;
import com.scrili.capturepoint.network.SyncPointsPacket;
import com.scrili.capturepoint.point.CapturePoint;
import com.scrili.capturepoint.point.CapturePointManager;
import com.scrili.capturepoint.point.ZoneParticles;
import com.scrili.capturepoint.save.CapturePointSave;
import com.scrili.capturepoint.team.Team;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber
public class CapturePointEvents {

    private static int syncTick = 0;

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        CapturePointSave.load(event.getServer());
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        CapturePointSave.save(event.getServer());
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CapturePointCommand.register(event.getDispatcher());
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;

        // Tick only in overworld to avoid multiple ticks per game tick
        var overworld = server.overworld();
        CapturePointManager.tickAll(overworld);
        ZoneParticles.tick(overworld);

        // Sync to clients every 10 ticks
        if (++syncTick % 10 == 0) {
            List<SyncPointsPacket.PointData> data = new ArrayList<>();
            for (CapturePoint cp : CapturePointManager.getAll()) {
                Team owner = cp.getOwner();
                Team capturer = cp.getCapturer();
                // locked per team: locked if prerequisite is not owned by that team
                String reqId = cp.getRequiredPointId();
                CapturePoint req = reqId != null ? CapturePointManager.get(reqId) : null;
                boolean lockedForRed  = req != null && req.getOwner() != Team.RED;
                boolean lockedForBlue = req != null && req.getOwner() != Team.BLUE;
                data.add(new SyncPointsPacket.PointData(
                    cp.getId(),
                    cp.getCenter().getX(), cp.getCenter().getY(), cp.getCenter().getZ(),
                    owner != null ? owner.ordinal() : -1,
                    capturer != null ? capturer.ordinal() : -1,
                    cp.getProgress(),
                    cp.getState().ordinal(),
                    cp.getRedCount(),
                    cp.getBlueCount(),
                    lockedForRed,
                    lockedForBlue,
                    cp.getDisplayName()
                ));
            }
            // Send individually to each player with their team ordinal
            for (var player : server.getPlayerList().getPlayers()) {
                Team playerTeam = Team.ofPlayer(player.getUUID());
                int teamOrd = playerTeam != null ? playerTeam.ordinal() : -1;
                PacketHandler.CHANNEL.send(
                    PacketDistributor.PLAYER.with(() -> player),
                    new SyncPointsPacket(data, teamOrd)
                );
            }
        }
    }
}

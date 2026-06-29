package com.scrili.capturepoint.client;

import com.scrili.capturepoint.network.SyncPointsPacket;
import com.scrili.capturepoint.point.CapturePoint;
import com.scrili.capturepoint.team.Team;

import java.util.ArrayList;
import java.util.List;

/** Stores capture point states on the client side for rendering. */
public class ClientPointData {

    public static final List<SyncPointsPacket.PointData> POINTS = new ArrayList<>();
    public static Team LOCAL_TEAM = null;

    public static void update(List<SyncPointsPacket.PointData> incoming, int localTeamOrdinal) {
        POINTS.clear();
        POINTS.addAll(incoming);
        Team[] teams = Team.values();
        LOCAL_TEAM = (localTeamOrdinal >= 0 && localTeamOrdinal < teams.length)
            ? teams[localTeamOrdinal] : null;
    }

    public static Team ownerOf(SyncPointsPacket.PointData p) {
        if (p.ownerOrdinal() < 0 || p.ownerOrdinal() >= Team.values().length) return null;
        return Team.values()[p.ownerOrdinal()];
    }

    public static Team capturerOf(SyncPointsPacket.PointData p) {
        if (p.capturerOrdinal() < 0 || p.capturerOrdinal() >= Team.values().length) return null;
        return Team.values()[p.capturerOrdinal()];
    }

    public static CapturePoint.State stateOf(SyncPointsPacket.PointData p) {
        var states = CapturePoint.State.values();
        if (p.stateOrdinal() < 0 || p.stateOrdinal() >= states.length) return CapturePoint.State.NEUTRAL;
        return states[p.stateOrdinal()];
    }
}

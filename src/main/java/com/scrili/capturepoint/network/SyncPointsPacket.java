package com.scrili.capturepoint.network;

import com.scrili.capturepoint.client.ClientPointData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class SyncPointsPacket {

    public record PointData(String id, int cx, int cy, int cz,
                            int ownerOrdinal, int capturerOrdinal,
                            float progress, int stateOrdinal,
                            int redCount, int blueCount,
                            boolean lockedForRed, boolean lockedForBlue,
                            String displayName) {}

    private final List<PointData> points;
    private final int localTeamOrdinal; // team of the receiving player (-1 = none)

    public SyncPointsPacket(List<PointData> points, int localTeamOrdinal) {
        this.points = points;
        this.localTeamOrdinal = localTeamOrdinal;
    }

    public static void encode(SyncPointsPacket pkt, FriendlyByteBuf buf) {
        buf.writeInt(pkt.localTeamOrdinal);
        buf.writeInt(pkt.points.size());
        for (PointData p : pkt.points) {
            buf.writeUtf(p.id());
            buf.writeInt(p.cx()); buf.writeInt(p.cy()); buf.writeInt(p.cz());
            buf.writeInt(p.ownerOrdinal()); buf.writeInt(p.capturerOrdinal());
            buf.writeFloat(p.progress()); buf.writeInt(p.stateOrdinal());
            buf.writeInt(p.redCount()); buf.writeInt(p.blueCount());
            buf.writeBoolean(p.lockedForRed()); buf.writeBoolean(p.lockedForBlue());
            buf.writeUtf(p.displayName());
        }
    }

    public static SyncPointsPacket decode(FriendlyByteBuf buf) {
        int localTeam = buf.readInt();
        int size = buf.readInt();
        List<PointData> list = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            list.add(new PointData(
                buf.readUtf(),
                buf.readInt(), buf.readInt(), buf.readInt(),
                buf.readInt(), buf.readInt(),
                buf.readFloat(), buf.readInt(),
                buf.readInt(), buf.readInt(),
                buf.readBoolean(), buf.readBoolean(),
                buf.readUtf()
            ));
        }
        return new SyncPointsPacket(list, localTeam);
    }

    public static void handle(SyncPointsPacket pkt, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> ClientPointData.update(pkt.points, pkt.localTeamOrdinal));
        ctx.get().setPacketHandled(true);
    }
}

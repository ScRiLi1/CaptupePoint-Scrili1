package com.scrili.capturepoint.save;

import com.google.gson.*;
import com.scrili.capturepoint.CapturePointMod;
import com.scrili.capturepoint.point.CapturePoint;
import com.scrili.capturepoint.point.CapturePointManager;
import com.scrili.capturepoint.team.Team;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;

import java.io.*;
import java.nio.file.*;
import java.util.UUID;

public class CapturePointSave {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Path getSavePath(MinecraftServer server) {
        return server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
            .resolve("capturepoints.json");
    }

    public static void save(MinecraftServer server) {
        JsonObject root = new JsonObject();

        // Save points
        JsonArray points = new JsonArray();
        for (CapturePoint cp : CapturePointManager.getAll()) {
            JsonObject obj = new JsonObject();
            obj.addProperty("id", cp.getId());
            obj.addProperty("x", cp.getCenter().getX());
            obj.addProperty("y", cp.getCenter().getY());
            obj.addProperty("z", cp.getCenter().getZ());
            obj.addProperty("displayName", cp.getDisplayName());
            obj.addProperty("speedMultiplier", cp.getCaptureSpeedMultiplier());
            obj.addProperty("radiusX", cp.getRadiusX());
            obj.addProperty("radiusZ", cp.getRadiusZ());
            if (cp.getRequiredPointId() != null)
                obj.addProperty("requires", cp.getRequiredPointId());
            if (cp.getOwner() != null)
                obj.addProperty("owner", cp.getOwner().name());
            points.add(obj);
        }
        root.add("points", points);

        // Save teams
        JsonObject teams = new JsonObject();
        for (Team t : Team.values()) {
            JsonArray members = new JsonArray();
            for (UUID uuid : t.getMembers()) members.add(uuid.toString());
            teams.add(t.name(), members);
        }
        root.add("teams", teams);

        try {
            Path path = getSavePath(server);
            Files.writeString(path, GSON.toJson(root));
            CapturePointMod.LOGGER.info("CapturePoints saved to {}", path);
        } catch (IOException e) {
            CapturePointMod.LOGGER.error("Failed to save capture points", e);
        }
    }

    public static void load(MinecraftServer server) {
        Path path = getSavePath(server);
        if (!Files.exists(path)) return;

        try {
            String json = Files.readString(path);
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();

            CapturePointManager.clearAll();
            Team.clearAll();

            // Load points
            for (JsonElement el : root.getAsJsonArray("points")) {
                JsonObject obj = el.getAsJsonObject();
                String id = obj.get("id").getAsString();
                int x = obj.get("x").getAsInt();
                int y = obj.get("y").getAsInt();
                int z = obj.get("z").getAsInt();
                CapturePoint cp = CapturePointManager.create(id, new BlockPos(x, y, z));

                if (obj.has("displayName")) cp.setDisplayName(obj.get("displayName").getAsString());
                if (obj.has("speedMultiplier")) cp.setCaptureSpeedMultiplier(obj.get("speedMultiplier").getAsFloat());
                if (obj.has("radiusX") && obj.has("radiusZ"))
                    cp.setRadius(obj.get("radiusX").getAsInt(), obj.get("radiusZ").getAsInt());
                if (obj.has("requires")) cp.setRequiredPointId(obj.get("requires").getAsString());
                if (obj.has("owner")) {
                    try { cp.setDefaultTeam(Team.valueOf(obj.get("owner").getAsString())); }
                    catch (IllegalArgumentException ignored) {}
                }
            }

            // Load teams
            if (root.has("teams")) {
                JsonObject teams = root.getAsJsonObject("teams");
                for (Team t : Team.values()) {
                    if (teams.has(t.name())) {
                        for (JsonElement el : teams.getAsJsonArray(t.name())) {
                            t.addMember(UUID.fromString(el.getAsString()));
                        }
                    }
                }
            }

            CapturePointMod.LOGGER.info("CapturePoints loaded from {}", path);
        } catch (Exception e) {
            CapturePointMod.LOGGER.error("Failed to load capture points", e);
        }
    }
}

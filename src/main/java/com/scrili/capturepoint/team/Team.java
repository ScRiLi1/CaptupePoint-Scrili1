package com.scrili.capturepoint.team;

import net.minecraft.ChatFormatting;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public enum Team {
    RED("Red", ChatFormatting.RED),
    BLUE("Blue", ChatFormatting.BLUE);

    public final String displayName;
    public final ChatFormatting color;
    private final Set<UUID> members = new HashSet<>();

    Team(String displayName, ChatFormatting color) {
        this.displayName = displayName;
        this.color = color;
    }

    public void addMember(UUID uuid) { members.add(uuid); }
    public void removeMember(UUID uuid) { members.remove(uuid); }
    public boolean hasMember(UUID uuid) { return members.contains(uuid); }
    public Set<UUID> getMembers() { return members; }

    public static Team ofPlayer(UUID uuid) {
        for (Team t : values()) {
            if (t.hasMember(uuid)) return t;
        }
        return null;
    }

    public static void clearAll() {
        for (Team t : values()) t.members.clear();
    }
}

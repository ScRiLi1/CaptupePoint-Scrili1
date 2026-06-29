package com.scrili.capturepoint.point;

import com.scrili.capturepoint.team.Team;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * Capture zone with configurable X/Z radius.
 */
public class CapturePoint {

    public enum State { NEUTRAL, CAPTURING, CAPTURED, CONTESTED, LOSING }

    public static final int DEFAULT_RADIUS = 5;
    private static final float CAPTURE_SPEED = 0.005f;
    private static final float DECAY_SPEED   = 0.0025f;

    private final String id;
    private final BlockPos center;
    private int radiusX = DEFAULT_RADIUS;
    private int radiusZ = DEFAULT_RADIUS;
    private String requiredPointId = null;
    private float captureSpeedMultiplier = 1.0f;
    private String displayName = null;

    private Team owner = null;
    private Team capturer = null;
    private float progress = 0f;
    private State state = State.NEUTRAL;
    private int redCount = 0;
    private int blueCount = 0;

    public CapturePoint(String id, BlockPos center) {
        this.id = id;
        this.center = center;
    }

    /** Assign this point to a team from the start (pre-captured) */
    public void setDefaultTeam(Team team) {
        this.owner = team;
        this.state = State.CAPTURED;
    }

    public void tick(Level level, int redCount, int blueCount) {
        // Check prerequisite point
        if (requiredPointId != null) {
            CapturePoint req = CapturePointManager.get(requiredPointId);
            Team dominant = redCount > blueCount ? Team.RED : Team.BLUE;
            // Dominant team must own the required point first
            if (req == null || req.getOwner() != dominant) {
                tickEmpty();
                return;
            }
        }
        if (redCount == blueCount) {
            if (redCount > 0) state = State.CONTESTED;
            return;
        }
        Team dominant = redCount > blueCount ? Team.RED : Team.BLUE;
        float delta = CAPTURE_SPEED * captureSpeedMultiplier * Math.abs(redCount - blueCount);

        if (owner == null) {
            if (capturer == null) capturer = dominant;
            if (capturer == dominant) {
                progress = Math.min(1f, progress + delta);                state = State.CAPTURING;
            } else {
                progress = Math.max(0f, progress - delta);
                if (progress == 0f) { capturer = dominant; state = State.CAPTURING; }
            }
            if (progress >= 1f) {
                owner = capturer; capturer = null; progress = 0f; state = State.CAPTURED;
                CapturePointMod_Events.broadcastCapture(level, this, owner);
            }
        } else if (owner == dominant) {
            state = State.CAPTURED;
        } else {
            // Enemy is contesting owner's point — drain progress, then directly capture
            state = State.LOSING;
            progress = Math.min(1f, progress + delta);
            if (progress >= 1f) {
                Team prev = owner;
                owner = dominant;   // direct capture, no neutral phase
                capturer = null;
                progress = 0f;
                state = State.CAPTURED;
                CapturePointMod_Events.broadcastLost(level, this, prev, dominant);
                CapturePointMod_Events.broadcastCapture(level, this, owner);
            }
        }
    }

    public void tickEmpty() {
        if (owner != null) {
            if (progress > 0f) {
                // Roll back enemy's capture progress when zone empties
                progress = Math.max(0f, progress - DECAY_SPEED);
                state = progress > 0f ? State.LOSING : State.CAPTURED;
            } else {
                state = State.CAPTURED;
            }
        } else if (progress > 0f) {
            // Roll back neutral capture progress
            progress = Math.max(0f, progress - DECAY_SPEED);
            state = progress > 0f ? State.CAPTURING : State.NEUTRAL;
            if (progress == 0f) capturer = null;
        } else {
            state = State.NEUTRAL;
        }
    }

    public boolean isInside(BlockPos pos) {
        return Math.abs(pos.getX() - center.getX()) < radiusX
            && Math.abs(pos.getZ() - center.getZ()) < radiusZ;
    }

    public void reset() { owner = null; capturer = null; progress = 0f; state = State.NEUTRAL; redCount = 0; blueCount = 0; }

    public String getId()      { return id; }
    public BlockPos getCenter(){ return center; }
    public Team getOwner()     { return owner; }
    public Team getCapturer()  { return capturer; }
    public float getProgress() { return progress; }
    public State getState()    { return state; }
    public int getRedCount()   { return redCount; }
    public int getBlueCount()  { return blueCount; }
    public void setPlayerCounts(int red, int blue) { this.redCount = red; this.blueCount = blue; }
    public int getRadiusX() { return radiusX; }
    public int getRadiusZ() { return radiusZ; }
    public void setRadius(int rx, int rz) { this.radiusX = Math.max(1, rx); this.radiusZ = Math.max(1, rz); }
    public String getRequiredPointId() { return requiredPointId; }
    public void setRequiredPointId(String id) { this.requiredPointId = id; }
    public String getDisplayName() { return displayName != null ? displayName : id; }
    public void setDisplayName(String name) { this.displayName = name; }
    public float getCaptureSpeedMultiplier() { return captureSpeedMultiplier; }
    public void setCaptureSpeedMultiplier(float m) { this.captureSpeedMultiplier = Math.max(0.1f, m); }

    /** Instantly capture this point for the given team */
    public void forceCapture(Team team) {
        this.owner    = team;
        this.capturer = null;
        this.progress = 0f;
        this.state    = State.CAPTURED;
    }
}

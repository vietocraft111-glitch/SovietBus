package ru.sovietbus.animation;

import ru.sovietbus.SovietBusPlugin;

public class DoorController {
    private final SovietBusPlugin plugin;
    private boolean frontTargetOpen = false;
    private boolean rearTargetOpen = false;
    private float frontProgress = 0f;
    private float rearProgress = 0f;

    public DoorController(SovietBusPlugin plugin) {
        this.plugin = plugin;
    }

    public void tick() {
        int ticks = Math.max(1, plugin.getConfig().getInt("doors.animation-ticks", 10));
        float step = 1.0f / ticks;

        frontProgress = moveToward(frontProgress, frontTargetOpen ? 1f : 0f, step);
        rearProgress = moveToward(rearProgress, rearTargetOpen ? 1f : 0f, step);
    }

    private float moveToward(float current, float target, float step) {
        if (current < target) return Math.min(target, current + step);
        if (current > target) return Math.max(target, current - step);
        return current;
    }

    public void setFrontOpen(boolean open) { this.frontTargetOpen = open; }
    public void setRearOpen(boolean open) { this.rearTargetOpen = open; }
    public boolean isFrontOpen() { return frontTargetOpen; }
    public boolean isRearOpen() { return rearTargetOpen; }
    public float getFrontProgress() { return frontProgress; }
    public float getRearProgress() { return rearProgress; }
    public boolean isAnyDoorOpenOrMoving() { return frontProgress > 0.01f || rearProgress > 0.01f; }
    public void closeAll() { frontTargetOpen = false; rearTargetOpen = false; }
}

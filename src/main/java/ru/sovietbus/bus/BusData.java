package ru.sovietbus.bus;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class BusData {
    private final UUID id;
    private final UUID owner;
    private final Set<UUID> trusted = new HashSet<>();
    private String plateNumber;
    private String customName;
    private String worldName;
    private double x, y, z;
    private float yaw;
    private String colorId;

    public BusData(UUID id, UUID owner, String plateNumber, String customName,
                   String worldName, double x, double y, double z, float yaw, String colorId) {
        this.id = id;
        this.owner = owner;
        this.plateNumber = plateNumber;
        this.customName = customName;
        this.worldName = worldName;
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.colorId = colorId;
    }

    public UUID getId() { return id; }
    public UUID getOwner() { return owner; }
    public Set<UUID> getTrusted() { return trusted; }
    public String getPlateNumber() { return plateNumber; }
    public void setPlateNumber(String plateNumber) { this.plateNumber = plateNumber; }
    public String getCustomName() { return customName; }
    public void setCustomName(String customName) { this.customName = customName; }
    public String getWorldName() { return worldName; }
    public void setWorldName(String worldName) { this.worldName = worldName; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getZ() { return z; }
    public float getYaw() { return yaw; }
    public void updatePosition(String worldName, double x, double y, double z, float yaw) {
        this.worldName = worldName;
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
    }
    public String getColorId() { return colorId; }
    public void setColorId(String colorId) { this.colorId = colorId; }
}

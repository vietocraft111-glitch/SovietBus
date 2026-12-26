package ru.sovietbus.bus;

import org.bukkit.Bukkit;
import org.bukkit.Input;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import ru.sovietbus.SovietBusPlugin;
import ru.sovietbus.animation.DoorController;
import ru.sovietbus.model.BusModel;
import ru.sovietbus.passengers.SeatManager;
import ru.sovietbus.physics.BusPhysics;
import ru.sovietbus.sounds.BusSoundEngine;

public class SovietBus {

    private final SovietBusPlugin plugin;
    private final BusData data;
    private final BusModel model;
    private final BusPhysics physics;
    private final DoorController doors;
    private final SeatManager seats;
    private final BusSoundEngine sounds;

    private Location location;
    private boolean engineOn = false;
    private boolean headlightsOn = false;
    private boolean turnLeftOn = false;
    private boolean turnRightOn = false;
    private boolean hazardOn = false;
    private long tickCounter = 0;

    public SovietBus(SovietBusPlugin plugin, BusData data, BusSoundEngine sounds) {
        this.plugin = plugin;
        this.data = data;
        this.sounds = sounds;
        this.model = new BusModel(plugin, data.getId());
        this.physics = new BusPhysics(plugin);
        this.doors = new DoorController(plugin);
        this.seats = new SeatManager();
    }

    public boolean spawn() {
        World world = Bukkit.getWorld(data.getWorldName());
        if (world == null) return false;
        this.location = new Location(world, data.getX(), data.getY(), data.getZ(), data.getYaw(), 0f);
        if (!location.getChunk().isLoaded()) return false;

        model.spawn(location, BusColor.getOrDefault(data.getColorId()));
        seats.spawnSeats(location);
        return true;
    }

    public void tick() {
        if (!model.isSpawned() || location == null || location.getWorld() == null) return;
        if (!location.getChunk().isLoaded()) {
            despawnVisuals();
            return;
        }
        tickCounter++;

        Player driver = seats.getDriver();
        boolean fwd = false, bwd = false, left = false, right = false;

        if (driver != null && driver.isOnline()) {
            Input input = driver.getCurrentInput();
            fwd = input.isForward();
            bwd = input.isBackward();
            left = input.isLeft();
            right = input.isRight();

            if (input.isSneak()) {
                seats.removePlayer(driver.getUniqueId(), location);
                driver = null;
            }
        }

        if (engineOn && (fwd || bwd) && doors.isAnyDoorOpenOrMoving()) {
            if (plugin.getConfig().getBoolean("doors.auto-close-on-drive", true)) {
                doors.closeAll();
                sounds.playDoorClose(location);
            }
        }

        boolean canMove = !doors.isAnyDoorOpenOrMoving()
                || !plugin.getConfig().getBoolean("doors.block-drive-when-open", true);

        doors.tick();
        Location nextLoc = physics.step(location, engineOn, canMove, fwd, bwd, left, right);
        this.location = nextLoc;
        data.updatePosition(nextLoc.getWorld().getName(), nextLoc.getX(), nextLoc.getY(), nextLoc.getZ(), nextLoc.getYaw());

        model.updateTransforms(location, physics.getWheelSpin(), physics.getSteeringAngle(),
                doors.getFrontProgress(), doors.getRearProgress());
        seats.updateSeatPositions(location);

        int engInterval = Math.max(2, plugin.getConfig().getInt("sounds.engine-tick-interval", 6));
        if (engineOn && tickCounter % engInterval == 0) {
            double maxSpeed = plugin.getConfig().getDouble("physics.max-speed", 0.45);
            sounds.playEngineIdleOrRev(location, Math.abs(physics.getSpeed()) / maxSpeed);
        }

        if ((turnLeftOn || turnRightOn || hazardOn) && tickCounter % 10 == 0) {
            boolean blink = (tickCounter / 10) % 2 == 0;
            boolean showL = blink && (turnLeftOn || hazardOn);
            boolean showR = blink && (turnRightOn || hazardOn);
            model.applyColorAndLights(BusColor.getOrDefault(data.getColorId()), headlightsOn, showL, showR);
            if (blink) sounds.playTurnSignal(location);
        }
    }

    public void toggleEngine() {
        engineOn = !engineOn;
        if (engineOn) sounds.playEngineStart(location);
        else {
            sounds.playEngineStop(location);
            physics.stopImmediately();
        }
    }

    public void toggleFrontDoor() {
        boolean next = !doors.isFrontOpen();
        doors.setFrontOpen(next);
        if (next) sounds.playDoorOpen(location); else sounds.playDoorClose(location);
    }

    public void toggleRearDoor() {
        boolean next = !doors.isRearOpen();
        doors.setRearOpen(next);
        if (next) sounds.playDoorOpen(location); else sounds.playDoorClose(location);
    }

    public void toggleHeadlights() {
        headlightsOn = !headlightsOn;
        refreshAppearance();
    }

    public void toggleTurnLeft() {
        turnLeftOn = !turnLeftOn;
        if (turnLeftOn) { turnRightOn = false; hazardOn = false; }
        refreshAppearance();
    }

    public void toggleTurnRight() {
        turnRightOn = !turnRightOn;
        if (turnRightOn) { turnLeftOn = false; hazardOn = false; }
        refreshAppearance();
    }

    public void toggleHazard() {
        hazardOn = !hazardOn;
        if (hazardOn) { turnLeftOn = false; turnRightOn = false; }
        refreshAppearance();
    }

    public void setColor(String colorId) {
        data.setColorId(colorId);
        refreshAppearance();
    }

    public void refreshAppearance() {
        model.applyColorAndLights(BusColor.getOrDefault(data.getColorId()), headlightsOn, false, false);
    }

    public void honk() {
        if (location != null) sounds.playHorn(location);
    }

    public void despawnVisuals() {
        seats.ejectAll(location);
        seats.despawnSeats();
        model.despawn();
    }

    public BusData getData() { return data; }
    public Location getLocation() { return location; }
    public BusPhysics getPhysics() { return physics; }
    public DoorController getDoors() { return doors; }
    public SeatManager getSeats() { return seats; }
    public BusModel getModel() { return model; }
    public boolean isEngineOn() { return engineOn; }
    public boolean isHeadlightsOn() { return headlightsOn; }
    public boolean isTurnLeftOn() { return turnLeftOn; }
    public boolean isTurnRightOn() { return turnRightOn; }
    public boolean isHazardOn() { return hazardOn; }
}

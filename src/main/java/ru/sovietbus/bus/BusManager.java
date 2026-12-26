package ru.sovietbus.bus;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import ru.sovietbus.SovietBusPlugin;
import ru.sovietbus.sounds.BusSoundEngine;
import ru.sovietbus.storage.BusStorage;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class BusManager {

    private final SovietBusPlugin plugin;
    private final BusStorage storage;
    private final BusSoundEngine soundEngine;
    private final Map<UUID, SovietBus> buses = new ConcurrentHashMap<>();
    private BukkitTask tickTask;

    public BusManager(SovietBusPlugin plugin, BusStorage storage, BusSoundEngine soundEngine) {
        this.plugin = plugin;
        this.storage = storage;
        this.soundEngine = soundEngine;
    }

    public void loadAllBuses() {
        for (BusData data : storage.loadAll()) {
            SovietBus bus = new SovietBus(plugin, data, soundEngine);
            buses.put(data.getId(), bus);
            bus.spawn();
        }
    }

    public void startTickLoop() {
        int interval = Math.max(1, plugin.getConfig().getInt("physics.tick-interval", 1));
        this.tickTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (SovietBus bus : buses.values()) {
                bus.tick();
            }
        }, 1L, interval);
    }

    public void restartTickLoop() {
        if (tickTask != null) tickTask.cancel();
        startTickLoop();
    }

    public SovietBus createBus(Player owner, Location loc, String colorId) {
        UUID id = UUID.randomUUID();
        String plate = generatePlate();
        BusData data = new BusData(
                id, owner.getUniqueId(), plate, "ЛиАЗ-" + plate,
                loc.getWorld().getName(), loc.getX(), loc.getY(), loc.getZ(),
                loc.getYaw(), colorId
        );
        SovietBus bus = new SovietBus(plugin, data, soundEngine);
        buses.put(id, bus);
        bus.spawn();
        storage.saveAsync(buses.values());
        return bus;
    }

    public boolean removeBus(UUID busId) {
        SovietBus bus = buses.remove(busId);
        if (bus == null) return false;
        bus.despawnVisuals();
        storage.saveAsync(buses.values());
        return true;
    }

    public SovietBus getBus(UUID id) { return buses.get(id); }

    public SovietBus getBusByPlayer(Player player) {
        for (SovietBus bus : buses.values()) {
            if (bus.getSeats().isSeated(player.getUniqueId())) return bus;
        }
        return null;
    }

    public SovietBus getNearestBus(Location loc, double maxDist) {
        SovietBus best = null;
        double bestDistSq = maxDist * maxDist;
        for (SovietBus bus : buses.values()) {
            Location bl = bus.getLocation();
            if (bl == null || !bl.getWorld().equals(loc.getWorld())) continue;
            double dSq = bl.distanceSquared(loc);
            if (dSq < bestDistSq) {
                bestDistSq = dSq;
                best = bus;
            }
        }
        return best;
    }

    public long countByOwner(UUID owner) {
        return buses.values().stream().filter(b -> b.getData().getOwner().equals(owner)).count();
    }

    public Collection<SovietBus> getAllBuses() { return buses.values(); }
    public void saveAsync() { storage.saveAsync(buses.values()); }

    public void shutdownAll() {
        if (tickTask != null) tickTask.cancel();
        for (SovietBus bus : buses.values()) {
            bus.despawnVisuals();
        }
    }

    private String generatePlate() {
        Random r = new Random();
        String letters = "АВЕКМНОРСТУХ";
        return String.format("%c%03d%c%c",
                letters.charAt(r.nextInt(letters.length())),
                100 + r.nextInt(900),
                letters.charAt(r.nextInt(letters.length())),
                letters.charAt(r.nextInt(letters.length())));
    }
}

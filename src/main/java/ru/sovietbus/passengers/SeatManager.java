package ru.sovietbus.passengers;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.*;

public class SeatManager {

    public static final int TOTAL_SEATS = 10;
    public static final int DRIVER_SEAT = 0;

    private static final float[][] SEAT_POSITIONS = {
            {  0.85f, 0.72f,  3.65f },
            { -0.65f, 0.72f,  2.35f },
            {  0.92f, 0.72f,  1.40f },
            { -0.92f, 0.72f,  1.40f },
            {  0.92f, 0.72f,  0.10f },
            { -0.92f, 0.72f,  0.10f },
            {  0.92f, 0.72f, -1.10f },
            { -0.92f, 0.72f, -3.20f },
            {  0.92f, 0.72f, -3.20f },
            {  0.00f, 0.72f, -4.15f }
    };

    private final ArmorStand[] seatEntities = new ArmorStand[TOTAL_SEATS];
    private final UUID[] occupants = new UUID[TOTAL_SEATS];

    public void spawnSeats(Location origin) {
        despawnSeats();
        World world = origin.getWorld();
        if (world == null) return;

        for (int i = 0; i < TOTAL_SEATS; i++) {
            Location seatLoc = computeSeatLocation(origin, i);
            seatEntities[i] = world.spawn(seatLoc, ArmorStand.class, as -> {
                as.setVisible(false);
                as.setGravity(false);
                as.setInvulnerable(true);
                as.setMarker(true);
                as.setPersistent(false);
            });
        }
    }

    public boolean seatPlayer(Player player, int seatIndex) {
        if (seatIndex < 0 || seatIndex >= TOTAL_SEATS) return false;
        if (occupants[seatIndex] != null) return false;
        if (isSeated(player.getUniqueId())) return false;

        ArmorStand seat = seatEntities[seatIndex];
        if (seat == null || !seat.isValid()) return false;

        occupants[seatIndex] = player.getUniqueId();
        seat.addPassenger(player);
        return true;
    }

    public int seatNextPassenger(Player player) {
        for (int i = 1; i < TOTAL_SEATS; i++) {
            if (occupants[i] == null) {
                if (seatPlayer(player, i)) return i;
            }
        }
        return -1;
    }

    public void removePlayer(UUID playerId, Location busOrigin) {
        for (int i = 0; i < TOTAL_SEATS; i++) {
            if (playerId.equals(occupants[i])) {
                occupants[i] = null;
                ArmorStand seat = seatEntities[i];
                Player p = Bukkit.getPlayer(playerId);
                if (seat != null && p != null) {
                    seat.removePassenger(p);
                    if (busOrigin != null && busOrigin.getWorld() != null) {
                        float yawRad = (float) Math.toRadians(-busOrigin.getYaw());
                        Vector3f dismount = new Vector3f(i == DRIVER_SEAT ? 2.2f : -2.2f, 0.2f, i <= 4 ? 3.5f : -1.8f)
                                .rotate(new Quaternionf().rotateY(yawRad));
                        p.teleport(busOrigin.clone().add(dismount.x, dismount.y, dismount.z));
                    }
                }
                return;
            }
        }
    }

    public void updateSeatPositions(Location origin) {
        for (int i = 0; i < TOTAL_SEATS; i++) {
            ArmorStand seat = seatEntities[i];
            if (seat == null || !seat.isValid()) continue;

            if (occupants[i] != null && seat.getPassengers().isEmpty()) {
                occupants[i] = null;
            }

            Location target = computeSeatLocation(origin, i);
            seat.teleport(target);
        }
    }

    private Location computeSeatLocation(Location origin, int index) {
        float yawRad = (float) Math.toRadians(-origin.getYaw());
        Vector3f pos = new Vector3f(SEAT_POSITIONS[index][0], SEAT_POSITIONS[index][1], SEAT_POSITIONS[index][2])
                .rotate(new Quaternionf().rotateY(yawRad));
        Location loc = origin.clone().add(pos.x, pos.y, pos.z);
        loc.setYaw(origin.getYaw());
        return loc;
    }

    public Player getDriver() {
        UUID id = occupants[DRIVER_SEAT];
        return id != null ? Bukkit.getPlayer(id) : null;
    }

    public boolean isSeated(UUID playerId) {
        for (UUID id : occupants) {
            if (playerId.equals(id)) return true;
        }
        return false;
    }

    public int getOccupiedCount() {
        int count = 0;
        for (UUID id : occupants) if (id != null) count++;
        return count;
    }

    public void ejectAll(Location busOrigin) {
        for (int i = 0; i < TOTAL_SEATS; i++) {
            if (occupants[i] != null) removePlayer(occupants[i], busOrigin);
        }
    }

    public void despawnSeats() {
        for (int i = 0; i < TOTAL_SEATS; i++) {
            if (seatEntities[i] != null && seatEntities[i].isValid()) {
                seatEntities[i].eject();
                seatEntities[i].remove();
            }
            seatEntities[i] = null;
            occupants[i] = null;
        }
    }
}

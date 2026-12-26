package ru.sovietbus.permissions;

import org.bukkit.entity.Player;
import ru.sovietbus.bus.SovietBus;

public class AccessManager {

    public boolean isOwnerOrAdmin(Player player, SovietBus bus) {
        return player.hasPermission("sovietbus.admin")
                || bus.getData().getOwner().equals(player.getUniqueId());
    }

    public boolean canDrive(Player player, SovietBus bus, boolean requirePerm) {
        if (requirePerm && !player.hasPermission("sovietbus.drive")) return false;
        return isOwnerOrAdmin(player, bus)
                || bus.getData().getTrusted().contains(player.getUniqueId());
    }
}

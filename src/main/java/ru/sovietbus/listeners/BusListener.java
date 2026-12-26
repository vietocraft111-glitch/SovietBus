package ru.sovietbus.listeners;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.persistence.PersistentDataType;
import ru.sovietbus.SovietBusPlugin;
import ru.sovietbus.bus.BusManager;
import ru.sovietbus.bus.SovietBus;
import ru.sovietbus.gui.DashboardGUI;
import ru.sovietbus.model.BusModel;
import ru.sovietbus.passengers.SeatManager;
import ru.sovietbus.permissions.AccessManager;

import java.util.UUID;

public class BusListener implements Listener {

    private final SovietBusPlugin plugin;
    private final BusManager busManager;
    private final AccessManager accessManager;
    private final DashboardGUI dashboardGUI;

    public BusListener(SovietBusPlugin plugin, BusManager busManager,
                       AccessManager accessManager, DashboardGUI dashboardGUI) {
        this.plugin = plugin;
        this.busManager = busManager;
        this.accessManager = accessManager;
        this.dashboardGUI = dashboardGUI;
    }

    @EventHandler
    public void onInteract(PlayerInteractEntityEvent event) {
        Entity clicked = event.getRightClicked();
        if (!(clicked instanceof Interaction)) return;

        NamespacedKey idKey = new NamespacedKey(plugin, BusModel.PDC_BUS_ID);
        String idStr = clicked.getPersistentDataContainer().get(idKey, PersistentDataType.STRING);
        if (idStr == null) return;

        event.setCancelled(true);
        Player player = event.getPlayer();
        SovietBus bus = busManager.getBus(UUID.fromString(idStr));
        if (bus == null) return;

        if (player.equals(bus.getSeats().getDriver())) {
            dashboardGUI.open(player, bus);
            return;
        }

        if (!bus.getSeats().isSeated(player.getUniqueId())) {
            boolean reqPerm = plugin.getConfig().getBoolean("limits.require-drive-permission", true);
            if (bus.getSeats().getDriver() == null && accessManager.canDrive(player, bus, reqPerm)) {
                bus.getSeats().seatPlayer(player, SeatManager.DRIVER_SEAT);
                player.sendMessage("§aВы сели за руль автобуса §e" + bus.getData().getPlateNumber()
                        + "§a. Используйте §f/bus menu §aдля приборной панели.");
            } else {
                int seat = bus.getSeats().seatNextPassenger(player);
                if (seat != -1) {
                    player.sendMessage("§aВы заняли пассажирское место №" + seat + ".");
                } else {
                    player.sendMessage("§cВ автобусе нет свободных мест (10/10).");
                }
            }
        }
    }

    @EventHandler
    public void onGuiClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof DashboardGUI.DashboardHolder holder)) return;
        event.setCancelled(true);
        if (event.getWhoClicked() instanceof Player player && event.getClickedInventory() == event.getInventory()) {
            dashboardGUI.handleClick(player, holder.getBusId(), event.getSlot());
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        ejectIfSeated(event.getPlayer());
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        ejectIfSeated(event.getEntity());
    }

    private void ejectIfSeated(Player player) {
        SovietBus bus = busManager.getBusByPlayer(player);
        if (bus != null) {
            bus.getSeats().removePlayer(player.getUniqueId(), bus.getLocation());
        }
    }

    @EventHandler
    public void onChunkLoad(ChunkLoadEvent event) {
        for (SovietBus bus : busManager.getAllBuses()) {
            if (!bus.getModel().isSpawned()
                    && bus.getData().getWorldName().equals(event.getWorld().getName())
                    && ((int) Math.floor(bus.getData().getX()) >> 4) == event.getChunk().getX()
                    && ((int) Math.floor(bus.getData().getZ()) >> 4) == event.getChunk().getZ()) {
                bus.spawn();
            }
        }
    }
}

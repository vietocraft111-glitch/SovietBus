package ru.sovietbus.gui;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import ru.sovietbus.SovietBusPlugin;
import ru.sovietbus.bus.BusColor;
import ru.sovietbus.bus.BusManager;
import ru.sovietbus.bus.SovietBus;

import java.util.List;
import java.util.UUID;

public class DashboardGUI {

    private final SovietBusPlugin plugin;
    private final BusManager busManager;

    public DashboardGUI(SovietBusPlugin plugin, BusManager busManager) {
        this.plugin = plugin;
        this.busManager = busManager;
    }

    public void open(Player player, SovietBus bus) {
        DashboardHolder holder = new DashboardHolder(bus.getData().getId());
        Inventory inv = Bukkit.createInventory(holder, 27,
                Component.text("Приборная панель • " + bus.getData().getPlateNumber(), NamedTextColor.GOLD));

        ItemStack bg = makeItem(Material.GRAY_STAINED_GLASS_PANE, " ", List.of());
        for (int i = 0; i < 27; i++) inv.setItem(i, bg);

        inv.setItem(10, makeItem(
                bus.isEngineOn() ? Material.LIME_CONCRETE : Material.RED_CONCRETE,
                bus.isEngineOn() ? "§aДвигатель: ЗАПУЩЕН" : "§cДвигатель: ЗАГЛУШЕН",
                List.of("§7Нажмите, чтобы переключить")
        ));

        inv.setItem(11, makeItem(
                bus.getDoors().isFrontOpen() ? Material.OAK_DOOR : Material.IRON_DOOR,
                "§eПередняя дверь: " + (bus.getDoors().isFrontOpen() ? "§aОТКРЫТА" : "§cЗАКРЫТА"),
                List.of("§7Нажмите для открытия/закрытия")
        ));
        inv.setItem(12, makeItem(
                bus.getDoors().isRearOpen() ? Material.OAK_DOOR : Material.IRON_DOOR,
                "§eЗадняя дверь: " + (bus.getDoors().isRearOpen() ? "§aОТКРЫТА" : "§cЗАКРЫТА"),
                List.of("§7Нажмите для открытия/закрытия")
        ));

        inv.setItem(13, makeItem(
                bus.isHeadlightsOn() ? Material.SEA_LANTERN : Material.COAL_BLOCK,
                "§fФары: " + (bus.isHeadlightsOn() ? "§aВКЛ" : "§7ВЫКЛ"),
                List.of("§7Ближний свет и габариты")
        ));
        inv.setItem(14, makeItem(
                bus.isTurnLeftOn() ? Material.GLOWSTONE : Material.ORANGE_TERRACOTTA,
                "§6Левый поворотник", List.of(bus.isTurnLeftOn() ? "§aМигает" : "§7Выкл")
        ));
        inv.setItem(15, makeItem(
                bus.isTurnRightOn() ? Material.GLOWSTONE : Material.ORANGE_TERRACOTTA,
                "§6Правый поворотник", List.of(bus.isTurnRightOn() ? "§aМигает" : "§7Выкл")
        ));
        inv.setItem(16, makeItem(
                bus.isHazardOn() ? Material.REDSTONE_BLOCK : Material.RED_TERRACOTTA,
                "§cАварийная сигнализация", List.of(bus.isHazardOn() ? "§cВКЛЮЧЕНА" : "§7Выкл")
        ));

        inv.setItem(19, makeItem(Material.GOAT_HORN, "§eЗвуковой сигнал (Гудок)", List.of("§7Нажмите для сигнала")));
        inv.setItem(20, makeItem(Material.PAINTING, "§bСменить окраску",
                List.of("§7Текущая: §f" + BusColor.getOrDefault(bus.getData().getColorId()).displayName())));
        inv.setItem(22, makeItem(Material.CLOCK,
                String.format("§fСпидометр: §e%.1f км/ч", bus.getPhysics().getSpeedKmh()),
                List.of("§7Пассажиров: §a" + bus.getSeats().getOccupiedCount() + "/10")));
        inv.setItem(25, makeItem(Material.BARRIER, "§cВыйти из автобуса", List.of("§7Безопасная высадка")));

        player.openInventory(inv);
    }

    public void handleClick(Player player, UUID busId, int slot) {
        SovietBus bus = busManager.getBus(busId);
        if (bus == null) { player.closeInventory(); return; }

        switch (slot) {
            case 10 -> bus.toggleEngine();
            case 11 -> bus.toggleFrontDoor();
            case 12 -> bus.toggleRearDoor();
            case 13 -> bus.toggleHeadlights();
            case 14 -> bus.toggleTurnLeft();
            case 15 -> bus.toggleTurnRight();
            case 16 -> bus.toggleHazard();
            case 19 -> bus.honk();
            case 20 -> {
                if (player.hasPermission("sovietbus.color")) {
                    List<BusColor> all = List.copyOf(BusColor.getAll());
                    int idx = 0;
                    for (int i = 0; i < all.size(); i++) {
                        if (all.get(i).id().equals(bus.getData().getColorId())) { idx = i; break; }
                    }
                    BusColor next = all.get((idx + 1) % all.size());
                    bus.setColor(next.id());
                    busManager.saveAsync();
                }
            }
            case 25 -> {
                bus.getSeats().removePlayer(player.getUniqueId(), bus.getLocation());
                player.closeInventory();
                return;
            }
            default -> { return; }
        }
        open(player, bus);
    }

    private ItemStack makeItem(Material mat, String name, List<String> lore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text(name));
            meta.lore(lore.stream().map(Component::text).toList());
            item.setItemMeta(meta);
        }
        return item;
    }

    public static class DashboardHolder implements InventoryHolder {
        private final UUID busId;
        public DashboardHolder(UUID busId) { this.busId = busId; }
        public UUID getBusId() { return busId; }
        @Override public Inventory getInventory() { return null; }
    }
}

package ru.sovietbus.commands;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import ru.sovietbus.SovietBusPlugin;
import ru.sovietbus.bus.BusColor;
import ru.sovietbus.bus.BusManager;
import ru.sovietbus.bus.SovietBus;
import ru.sovietbus.gui.DashboardGUI;
import ru.sovietbus.permissions.AccessManager;

import java.util.*;

public class BusCommand implements CommandExecutor, TabCompleter {

    private final SovietBusPlugin plugin;
    private final BusManager busManager;
    private final AccessManager accessManager;
    private final DashboardGUI dashboardGUI;

    public BusCommand(SovietBusPlugin plugin, BusManager busManager,
                      AccessManager accessManager, DashboardGUI dashboardGUI) {
        this.plugin = plugin;
        this.busManager = busManager;
        this.accessManager = accessManager;
        this.dashboardGUI = dashboardGUI;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage("§eИспользование: §f/bus <create|remove|menu|color|list|info|reload|trust|untrust|access>");
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        if (sub.equals("reload")) {
            if (!sender.hasPermission("sovietbus.admin")) {
                sender.sendMessage("§cНет прав.");
                return true;
            }
            plugin.reloadPluginConfig();
            sender.sendMessage("§aКонфигурация SovietBus перезагружена.");
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cКоманда доступна только игрокам.");
            return true;
        }

        switch (sub) {
            case "create" -> {
                if (!player.hasPermission("sovietbus.create")) { player.sendMessage("§cНет прав."); return true; }
                int maxPer = plugin.getConfig().getInt("limits.max-buses-per-player", 3);
                if (maxPer >= 0 && !player.hasPermission("sovietbus.admin")
                        && busManager.countByOwner(player.getUniqueId()) >= maxPer) {
                    player.sendMessage("§cДостигнут лимит автобусов (" + maxPer + ").");
                    return true;
                }
                String colorId = args.length > 1 && BusColor.exists(args[1]) ? args[1] : "cream_red";
                SovietBus bus = busManager.createBus(player, player.getLocation(), colorId);
                player.sendMessage("§aАвтобус §e" + bus.getData().getPlateNumber() + " §aсоздан!");
            }
            case "remove" -> {
                SovietBus bus = findTargetBus(player);
                if (bus == null) { player.sendMessage("§cРядом нет автобуса."); return true; }
                if (!accessManager.isOwnerOrAdmin(player, bus)) { player.sendMessage("§cВы не владелец."); return true; }
                busManager.removeBus(bus.getData().getId());
                player.sendMessage("§aАвтобус удалён.");
            }
            case "menu" -> {
                SovietBus bus = busManager.getBusByPlayer(player);
                if (bus == null) bus = busManager.getNearestBus(player.getLocation(), 8.0);
                if (bus == null) { player.sendMessage("§cСядьте в автобус или подойдите ближе."); return true; }
                if (!accessManager.canDrive(player, bus, false)) { player.sendMessage("§cНет доступа к панели."); return true; }
                dashboardGUI.open(player, bus);
            }
            case "color" -> {
                if (!player.hasPermission("sovietbus.color")) { player.sendMessage("§cНет прав."); return true; }
                if (args.length < 2 || !BusColor.exists(args[1])) {
                    player.sendMessage("§cУкажите цвет: " + String.join(", ", BusColor.getAll().stream().map(BusColor::id).toList()));
                    return true;
                }
                SovietBus bus = findTargetBus(player);
                if (bus == null) { player.sendMessage("§cАвтобус не найден."); return true; }
                if (!accessManager.isOwnerOrAdmin(player, bus)) { player.sendMessage("§cВы не владелец."); return true; }
                bus.setColor(args[1]);
                busManager.saveAsync();
                player.sendMessage("§aОкраска изменена на §e" + BusColor.getOrDefault(args[1]).displayName());
            }
            case "list" -> {
                player.sendMessage("§6=== Список автобусов (" + busManager.getAllBuses().size() + ") ===");
                for (SovietBus b : busManager.getAllBuses()) {
                    player.sendMessage("§e• " + b.getData().getPlateNumber() + " §7(" + b.getData().getColorId()
                            + ") — мир: " + b.getData().getWorldName());
                }
            }
            case "info" -> {
                SovietBus bus = findTargetBus(player);
                if (bus == null) { player.sendMessage("§cАвтобус не найден."); return true; }
                OfflinePlayer owner = Bukkit.getOfflinePlayer(bus.getData().getOwner());
                player.sendMessage("§6=== Автобус " + bus.getData().getPlateNumber() + " ===");
                player.sendMessage("§7Владелец: §f" + (owner.getName() != null ? owner.getName() : bus.getData().getOwner()));
                player.sendMessage("§7Окраска: §f" + BusColor.getOrDefault(bus.getData().getColorId()).displayName());
                player.sendMessage("§7Места: §a" + bus.getSeats().getOccupiedCount() + "/10");
                player.sendMessage("§7Доверенных водителей: §e" + bus.getData().getTrusted().size());
            }
            case "trust" -> {
                if (args.length < 2) { player.sendMessage("§cИспользование: /bus trust <ник>"); return true; }
                SovietBus bus = findTargetBus(player);
                if (bus == null || !accessManager.isOwnerOrAdmin(player, bus)) {
                    player.sendMessage("§cАвтобус не найден или вы не владелец."); return true;
                }
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) { player.sendMessage("§cИгрок не в сети."); return true; }
                bus.getData().getTrusted().add(target.getUniqueId());
                busManager.saveAsync();
                player.sendMessage("§aИгрок §e" + target.getName() + " §aполучил доступ к вождению.");
            }
            case "untrust" -> {
                if (args.length < 2) { player.sendMessage("§cИспользование: /bus untrust <ник>"); return true; }
                SovietBus bus = findTargetBus(player);
                if (bus == null || !accessManager.isOwnerOrAdmin(player, bus)) {
                    player.sendMessage("§cАвтобус не найден или вы не владелец."); return true;
                }
                OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
                bus.getData().getTrusted().remove(target.getUniqueId());
                busManager.saveAsync();
                player.sendMessage("§aДоступ для §e" + args[1] + " §aотозван.");
            }
            case "access" -> {
                SovietBus bus = findTargetBus(player);
                if (bus == null) { player.sendMessage("§cАвтобус не найден."); return true; }
                player.sendMessage("§6Доверенные водители автобуса " + bus.getData().getPlateNumber() + ":");
                if (bus.getData().getTrusted().isEmpty()) {
                    player.sendMessage("§7(список пуст)");
                } else {
                    for (UUID u : bus.getData().getTrusted()) {
                        OfflinePlayer op = Bukkit.getOfflinePlayer(u);
                        player.sendMessage("§e- " + (op.getName() != null ? op.getName() : u));
                    }
                }
            }
            default -> player.sendMessage("§cНеизвестная подкоманда.");
        }
        return true;
    }

    private SovietBus findTargetBus(Player player) {
        SovietBus b = busManager.getBusByPlayer(player);
        return b != null ? b : busManager.getNearestBus(player.getLocation(), 8.0);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return List.of("create", "remove", "menu", "color", "list", "info", "reload", "trust", "untrust", "access")
                    .stream().filter(s -> s.startsWith(args[0].toLowerCase(Locale.ROOT))).toList();
        }
        if (args.length == 2 && (args[0].equalsIgnoreCase("color") || args[0].equalsIgnoreCase("create"))) {
            return BusColor.getAll().stream().map(BusColor::id)
                    .filter(s -> s.startsWith(args[1].toLowerCase(Locale.ROOT))).toList();
        }
        if (args.length == 2 && (args[0].equalsIgnoreCase("trust") || args[0].equalsIgnoreCase("untrust"))) {
            return Bukkit.getOnlinePlayers().stream().map(Player::getName)
                    .filter(s -> s.toLowerCase(Locale.ROOT).startsWith(args[1].toLowerCase(Locale.ROOT))).toList();
        }
        return List.of();
    }
}

package ru.sovietbus.storage;

import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import ru.sovietbus.SovietBusPlugin;
import ru.sovietbus.bus.BusData;
import ru.sovietbus.bus.SovietBus;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class BusStorage {

    private final SovietBusPlugin plugin;
    private final File file;

    public BusStorage(SovietBusPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "buses.yml");
    }

    public List<BusData> loadAll() {
        List<BusData> result = new ArrayList<>();
        if (!file.exists()) return result;

        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection root = cfg.getConfigurationSection("buses");
        if (root == null) return result;

        for (String key : root.getKeys(false)) {
            ConfigurationSection s = root.getConfigurationSection(key);
            if (s == null) continue;
            try {
                UUID id = UUID.fromString(key);
                UUID owner = UUID.fromString(s.getString("owner", ""));
                BusData data = new BusData(
                        id, owner,
                        s.getString("plate", "А001АА"),
                        s.getString("name", "Советский автобус"),
                        s.getString("world", "world"),
                        s.getDouble("x"), s.getDouble("y"), s.getDouble("z"),
                        (float) s.getDouble("yaw"),
                        s.getString("color", "cream_red")
                );
                for (String t : s.getStringList("trusted")) {
                    data.getTrusted().add(UUID.fromString(t));
                }
                result.add(data);
            } catch (IllegalArgumentException ex) {
                plugin.getLogger().warning("Пропущена повреждённая запись автобуса: " + key);
            }
        }
        return result;
    }

    public void saveAsync(Collection<SovietBus> buses) {
        YamlConfiguration snapshot = buildSnapshot(buses);
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> writeFile(snapshot));
    }

    public void saveSync(Collection<SovietBus> buses) {
        writeFile(buildSnapshot(buses));
    }

    private YamlConfiguration buildSnapshot(Collection<SovietBus> buses) {
        YamlConfiguration cfg = new YamlConfiguration();
        for (SovietBus bus : buses) {
            BusData d = bus.getData();
            String path = "buses." + d.getId();
            cfg.set(path + ".owner", d.getOwner().toString());
            cfg.set(path + ".plate", d.getPlateNumber());
            cfg.set(path + ".name", d.getCustomName());
            cfg.set(path + ".world", d.getWorldName());
            cfg.set(path + ".x", d.getX());
            cfg.set(path + ".y", d.getY());
            cfg.set(path + ".z", d.getZ());
            cfg.set(path + ".yaw", d.getYaw());
            cfg.set(path + ".color", d.getColorId());
            cfg.set(path + ".trusted", d.getTrusted().stream().map(UUID::toString).toList());
        }
        return cfg;
    }

    private synchronized void writeFile(YamlConfiguration cfg) {
        try {
            if (!plugin.getDataFolder().exists()) plugin.getDataFolder().mkdirs();
            cfg.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Ошибка сохранения buses.yml: " + e.getMessage());
        }
    }
}

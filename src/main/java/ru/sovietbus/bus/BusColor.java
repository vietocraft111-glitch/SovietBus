package ru.sovietbus.bus;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.*;

public record BusColor(
        String id,
        String displayName,
        Material primary,
        Material secondary,
        Material roof,
        Material stripe,
        Material interior
) {
    private static final Map<String, BusColor> REGISTRY = new LinkedHashMap<>();

    public static void loadFromConfig(FileConfiguration config) {
        REGISTRY.clear();
        ConfigurationSection section = config.getConfigurationSection("colors");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                ConfigurationSection c = section.getConfigurationSection(key);
                if (c == null) continue;
                REGISTRY.put(key.toLowerCase(Locale.ROOT), new BusColor(
                        key.toLowerCase(Locale.ROOT),
                        c.getString("display-name", key),
                        parseMat(c.getString("primary"), Material.RED_CONCRETE),
                        parseMat(c.getString("secondary"), Material.SMOOTH_SANDSTONE),
                        parseMat(c.getString("roof"), Material.WHITE_CONCRETE),
                        parseMat(c.getString("stripe"), Material.RED_TERRACOTTA),
                        parseMat(c.getString("interior"), Material.OAK_PLANKS)
                ));
            }
        }
        if (REGISTRY.isEmpty()) {
            REGISTRY.put("cream_red", new BusColor(
                    "cream_red", "Кремово-красный",
                    Material.RED_CONCRETE, Material.SMOOTH_SANDSTONE,
                    Material.WHITE_CONCRETE, Material.RED_TERRACOTTA, Material.OAK_PLANKS
            ));
        }
    }

    private static Material parseMat(String name, Material fallback) {
        if (name == null) return fallback;
        Material mat = Material.matchMaterial(name);
        return (mat != null && mat.isBlock()) ? mat : fallback;
    }

    public static BusColor getOrDefault(String id) {
        if (id == null) return REGISTRY.values().iterator().next();
        return REGISTRY.getOrDefault(id.toLowerCase(Locale.ROOT), REGISTRY.values().iterator().next());
    }

    public static Collection<BusColor> getAll() {
        return Collections.unmodifiableCollection(REGISTRY.values());
    }

    public static boolean exists(String id) {
        return id != null && REGISTRY.containsKey(id.toLowerCase(Locale.ROOT));
    }
}

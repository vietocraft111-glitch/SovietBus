package ru.sovietbus;

import org.bukkit.plugin.java.JavaPlugin;
import ru.sovietbus.bus.BusColor;
import ru.sovietbus.bus.BusManager;
import ru.sovietbus.commands.BusCommand;
import ru.sovietbus.gui.DashboardGUI;
import ru.sovietbus.listeners.BusListener;
import ru.sovietbus.permissions.AccessManager;
import ru.sovietbus.sounds.BusSoundEngine;
import ru.sovietbus.storage.BusStorage;

public final class SovietBusPlugin extends JavaPlugin {

    private BusManager busManager;
    private BusStorage busStorage;
    private AccessManager accessManager;
    private BusSoundEngine soundEngine;
    private DashboardGUI dashboardGUI;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        BusColor.loadFromConfig(getConfig());

        this.accessManager = new AccessManager();
        this.soundEngine = new BusSoundEngine(this);
        this.busStorage = new BusStorage(this);
        this.busManager = new BusManager(this, busStorage, soundEngine);
        this.dashboardGUI = new DashboardGUI(this, busManager);

        busManager.loadAllBuses();
        busManager.startTickLoop();

        BusCommand busCommand = new BusCommand(this, busManager, accessManager, dashboardGUI);
        var cmd = getCommand("bus");
        if (cmd != null) {
            cmd.setExecutor(busCommand);
            cmd.setTabCompleter(busCommand);
        }

        getServer().getPluginManager().registerEvents(
                new BusListener(this, busManager, accessManager, dashboardGUI), this
        );

        getLogger().info("SovietBus успешно запущен. Загружено автобусов: " + busManager.getAllBuses().size());
    }

    @Override
    public void onDisable() {
        if (busManager != null) {
            busManager.shutdownAll();
        }
        if (busStorage != null) {
            busStorage.saveSync(busManager.getAllBuses());
        }
        getLogger().info("SovietBus корректно выключен, все сущности очищены.");
    }

    public void reloadPluginConfig() {
        reloadConfig();
        BusColor.loadFromConfig(getConfig());
        busManager.restartTickLoop();
    }

    public BusManager getBusManager() { return busManager; }
    public AccessManager getAccessManager() { return accessManager; }
    public BusSoundEngine getSoundEngine() { return soundEngine; }
    public DashboardGUI getDashboardGUI() { return dashboardGUI; }
}

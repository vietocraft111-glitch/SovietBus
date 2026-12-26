package ru.sovietbus.sounds;

import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.World;
import ru.sovietbus.SovietBusPlugin;

public class BusSoundEngine {

    private final SovietBusPlugin plugin;

    public BusSoundEngine(SovietBusPlugin plugin) {
        this.plugin = plugin;
    }

    private void play(Location loc, Sound sound, float volMult, float pitch) {
        if (!plugin.getConfig().getBoolean("sounds.enabled", true)) return;
        World w = loc.getWorld();
        if (w == null) return;
        float baseVol = (float) plugin.getConfig().getDouble("sounds.volume", 0.85);
        w.playSound(loc, sound, baseVol * volMult, pitch);
    }

    public void playEngineStart(Location loc) {
        play(loc, Sound.ENTITY_MINECART_RIDING, 0.9f, 0.55f);
        play(loc, Sound.BLOCK_PISTON_EXTEND, 0.7f, 0.6f);
    }

    public void playEngineStop(Location loc) {
        play(loc, Sound.BLOCK_PISTON_CONTRACT, 0.7f, 0.5f);
        play(loc, Sound.BLOCK_FIRE_EXTINGUISH, 0.4f, 0.7f);
    }

    public void playEngineIdleOrRev(Location loc, double speedRatio) {
        float pitch = (float) (0.55 + speedRatio * 0.65);
        play(loc, Sound.ENTITY_MINECART_INSIDE, 0.35f, pitch);
    }

    public void playBrake(Location loc) {
        play(loc, Sound.BLOCK_IRON_DOOR_CLOSE, 0.3f, 0.5f);
    }

    public void playDoorOpen(Location loc) {
        play(loc, Sound.BLOCK_PISTON_EXTEND, 0.8f, 0.75f);
        play(loc, Sound.BLOCK_FIRE_EXTINGUISH, 0.35f, 1.4f);
    }

    public void playDoorClose(Location loc) {
        play(loc, Sound.BLOCK_PISTON_CONTRACT, 0.8f, 0.7f);
        play(loc, Sound.BLOCK_FIRE_EXTINGUISH, 0.35f, 1.1f);
    }

    public void playHorn(Location loc) {
        play(loc, Sound.ITEM_GOAT_HORN_SOUND_0, 1.4f, 0.65f);
    }

    public void playTurnSignal(Location loc) {
        play(loc, Sound.BLOCK_LEVER_CLICK, 0.35f, 1.5f);
    }
}

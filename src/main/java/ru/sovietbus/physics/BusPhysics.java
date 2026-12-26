package ru.sovietbus.physics;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.FileConfiguration;
import ru.sovietbus.SovietBusPlugin;

public class BusPhysics {

    private final SovietBusPlugin plugin;
    private double speed = 0.0;
    private float steeringAngle = 0.0f;
    private float wheelSpin = 0.0f;

    public BusPhysics(SovietBusPlugin plugin) {
        this.plugin = plugin;
    }

    public Location step(Location current, boolean engineOn, boolean canMove,
                         boolean forward, boolean backward, boolean left, boolean right) {
        FileConfiguration cfg = plugin.getConfig();
        double maxSpeed = cfg.getDouble("physics.max-speed", 0.45);
        double maxReverse = cfg.getDouble("physics.max-reverse-speed", 0.16);
        double accel = cfg.getDouble("physics.acceleration", 0.018);
        double brake = cfg.getDouble("physics.braking", 0.035);
        double friction = cfg.getDouble("physics.friction", 0.008);
        float turnSpeed = (float) cfg.getDouble("physics.turn-speed", 2.8);
        double uphillFactor = cfg.getDouble("physics.uphill-factor", 0.65);

        float targetSteer = 0f;
        if (left) targetSteer = 0.45f;
        else if (right) targetSteer = -0.45f;
        steeringAngle += (targetSteer - steeringAngle) * 0.25f;

        if (engineOn && canMove) {
            if (forward) {
                speed = Math.min(maxSpeed, speed + accel);
            } else if (backward) {
                if (speed > 0.02) {
                    speed = Math.max(0.0, speed - brake);
                } else {
                    speed = Math.max(-maxReverse, speed - accel * 0.65);
                }
            } else {
                applyFriction(friction);
            }
        } else {
            applyFriction(brake);
        }

        if (Math.abs(speed) < 0.002) {
            speed = 0.0;
            return current;
        }

        float speedRatio = (float) Math.min(1.0, Math.abs(speed) / (maxSpeed * 0.6));
        float dirSign = speed >= 0 ? 1f : -1f;
        float newYaw = current.getYaw();
        if (left) newYaw -= turnSpeed * speedRatio * dirSign;
        if (right) newYaw += turnSpeed * speedRatio * dirSign;

        double rad = Math.toRadians(newYaw);
        double dx = -Math.sin(rad) * speed;
        double dz = Math.cos(rad) * speed;

        Location next = current.clone().add(dx, 0, dz);
        next.setYaw(newYaw);

        if (cfg.getBoolean("collisions.enabled", true)) {
            double stepHeight = cfg.getDouble("collisions.step-height", 1.05);
            double groundY = findSafeGroundY(next, current.getY(), stepHeight);
            if (Double.isNaN(groundY) || hasWallCollision(next, groundY)) {
                speed *= cfg.getDouble("collisions.impact-damping", 0.0);
                return current;
            }
            if (groundY > current.getY() + 0.05) {
                speed *= uphillFactor;
            }
            next.setY(groundY);
        }

        wheelSpin += (float) (speed / 0.50);
        return next;
    }

    private void applyFriction(double amount) {
        if (speed > 0) speed = Math.max(0.0, speed - amount);
        else if (speed < 0) speed = Math.min(0.0, speed + amount);
    }

    private double findSafeGroundY(Location loc, double currentY, double maxStep) {
        World world = loc.getWorld();
        if (world == null) return Double.NaN;

        int bx = loc.getBlockX();
        int bz = loc.getBlockZ();
        int topY = (int) Math.floor(currentY + maxStep);
        int bottomY = (int) Math.floor(currentY - 1.5);

        for (int y = topY; y >= bottomY; y--) {
            Block b = world.getBlockAt(bx, y, bz);
            if (b.getType().isSolid()) {
                double surfaceY = y + 1.0;
                if (surfaceY - currentY <= maxStep) {
                    return surfaceY;
                }
                return Double.NaN;
            }
        }
        return Math.max(world.getMinHeight(), currentY - 0.35);
    }

    private boolean hasWallCollision(Location loc, double groundY) {
        World world = loc.getWorld();
        if (world == null) return true;

        double rad = Math.toRadians(loc.getYaw());
        double fwdX = -Math.sin(rad);
        double fwdZ = Math.cos(rad);
        double rightX = Math.cos(rad);
        double rightZ = Math.sin(rad);

        double[] zOffsets = { 4.8, -4.8, 0.0 };
        double[] xOffsets = { -1.35, 0.0, 1.35 };
        double[] yOffsets = { 0.8, 2.0, 3.1 };

        for (double zo : zOffsets) {
            for (double xo : xOffsets) {
                double px = loc.getX() + fwdX * zo + rightX * xo;
                double pz = loc.getZ() + fwdZ * zo + rightZ * xo;
                for (double yo : yOffsets) {
                    Block block = world.getBlockAt((int) Math.floor(px), (int) Math.floor(groundY + yo), (int) Math.floor(pz));
                    if (block.getType().isSolid()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public double getSpeed() { return speed; }
    public double getSpeedKmh() { return Math.abs(speed) * 20.0 * 3.6; }
    public float getSteeringAngle() { return steeringAngle; }
    public float getWheelSpin() { return wheelSpin; }
    public void stopImmediately() { this.speed = 0.0; }
}

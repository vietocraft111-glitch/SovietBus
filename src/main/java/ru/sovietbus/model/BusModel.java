package ru.sovietbus.model;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import ru.sovietbus.SovietBusPlugin;
import ru.sovietbus.bus.BusColor;
import ru.sovietbus.model.ModelPartSpec.PartRole;

import java.util.*;

public class BusModel {

    public static final String PDC_BUS_ID = "sovietbus_id";
    public static final String PDC_PART_TYPE = "sovietbus_part";

    private final SovietBusPlugin plugin;
    private final UUID busId;
    private final List<ModelPartSpec> specs = new ArrayList<>();
    private final Map<String, BlockDisplay> blockParts = new LinkedHashMap<>();
    private final List<Entity> extraEntities = new ArrayList<>();
    private ItemDisplay steeringWheel;
    private Interaction frontDoorHitbox;
    private Interaction rearDoorHitbox;
    private Interaction bodyHitbox;
    private boolean spawned = false;

    public BusModel(SovietBusPlugin plugin, UUID busId) {
        this.plugin = plugin;
        this.busId = busId;
        buildGeometry();
    }

    private void buildGeometry() {
        add("chassis_base", PartRole.FIXED, Material.GRAY_CONCRETE, 0, 0.55f, 0, 2.75f, 0.25f, 9.5f);
        add("floor_cabin", PartRole.INTERIOR, null, 0, 0.72f, 0, 2.72f, 0.12f, 9.2f);

        add("skirt_left", PartRole.PRIMARY_BODY, null, 1.43f, 1.15f, 0, 0.14f, 0.95f, 9.6f);
        add("skirt_right_mid", PartRole.PRIMARY_BODY, null, -1.43f, 1.15f, 0.9f, 0.14f, 0.95f, 4.1f);
        add("skirt_right_rear", PartRole.PRIMARY_BODY, null, -1.43f, 1.15f, -3.65f, 0.14f, 0.95f, 2.5f);
        add("skirt_front", PartRole.PRIMARY_BODY, null, 0, 1.15f, 4.92f, 2.94f, 0.95f, 0.16f);
        add("skirt_rear", PartRole.PRIMARY_BODY, null, 0, 1.15f, -4.92f, 2.94f, 0.95f, 0.16f);

        add("stripe_left", PartRole.STRIPE, null, 1.45f, 1.65f, 0, 0.12f, 0.16f, 9.65f);
        add("stripe_front", PartRole.STRIPE, null, 0, 1.65f, 4.94f, 2.98f, 0.16f, 0.14f);
        add("stripe_rear", PartRole.STRIPE, null, 0, 1.65f, -4.94f, 2.98f, 0.16f, 0.14f);

        add("top_rail_left", PartRole.SECONDARY_BODY, null, 1.43f, 2.95f, 0, 0.14f, 0.35f, 9.6f);
        add("top_rail_right", PartRole.SECONDARY_BODY, null, -1.43f, 2.95f, 0, 0.14f, 0.35f, 9.6f);
        add("top_rail_front", PartRole.SECONDARY_BODY, null, 0, 2.95f, 4.92f, 2.94f, 0.35f, 0.16f);
        add("top_rail_rear", PartRole.SECONDARY_BODY, null, 0, 2.95f, -4.92f, 2.94f, 0.35f, 0.16f);

        float[] pillarZ = { 4.85f, 2.8f, 1.2f, -0.4f, -2.0f, -3.6f, -4.85f };
        for (int i = 0; i < pillarZ.length; i++) {
            add("pillar_l_" + i, PartRole.SECONDARY_BODY, null, 1.43f, 2.25f, pillarZ[i], 0.14f, 1.15f, 0.18f);
        }
        float[] rightPillarZ = { 4.85f, 2.95f, 1.2f, -0.4f, -1.15f, -2.45f, -4.85f };
        for (int i = 0; i < rightPillarZ.length; i++) {
            add("pillar_r_" + i, PartRole.SECONDARY_BODY, null, -1.43f, 2.25f, rightPillarZ[i], 0.14f, 1.15f, 0.18f);
        }

        add("windshield", PartRole.FIXED, Material.LIGHT_BLUE_STAINED_GLASS_PANE, 0, 2.28f, 4.90f, 2.75f, 1.12f, 0.08f);
        add("rear_window", PartRole.FIXED, Material.LIGHT_BLUE_STAINED_GLASS_PANE, 0, 2.28f, -4.90f, 2.65f, 1.05f, 0.08f);
        add("window_left", PartRole.FIXED, Material.LIGHT_BLUE_STAINED_GLASS_PANE, 1.42f, 2.28f, 0, 0.06f, 1.05f, 9.3f);
        add("window_right_mid", PartRole.FIXED, Material.LIGHT_BLUE_STAINED_GLASS_PANE, -1.42f, 2.28f, 0.9f, 0.06f, 1.05f, 3.9f);
        add("window_right_rear", PartRole.FIXED, Material.LIGHT_BLUE_STAINED_GLASS_PANE, -1.42f, 2.28f, -3.65f, 0.06f, 1.05f, 2.2f);

        add("bumper_front", PartRole.FIXED, Material.DEEPSLATE_TILES, 0, 0.65f, 5.02f, 3.04f, 0.24f, 0.22f);
        add("grille", PartRole.FIXED, Material.IRON_BARS, 0, 1.12f, 5.01f, 1.45f, 0.42f, 0.08f);
        add("plate_front", PartRole.FIXED, Material.QUARTZ_SLAB, 0, 0.68f, 5.14f, 0.65f, 0.16f, 0.05f);
        add("wiper_l", PartRole.FIXED, Material.BLACK_CONCRETE, 0.55f, 1.85f, 4.98f, 0.06f, 0.55f, 0.05f);
        add("wiper_r", PartRole.FIXED, Material.BLACK_CONCRETE, -0.55f, 1.85f, 4.98f, 0.06f, 0.55f, 0.05f);
        add("mirror_l", PartRole.FIXED, Material.BLACK_CONCRETE, 1.62f, 2.35f, 4.85f, 0.18f, 0.38f, 0.10f);
        add("mirror_r", PartRole.FIXED, Material.BLACK_CONCRETE, -1.62f, 2.35f, 4.85f, 0.18f, 0.38f, 0.10f);

        add("headlight_l", PartRole.HEADLIGHT, Material.SEA_LANTERN, 1.08f, 1.12f, 5.00f, 0.32f, 0.24f, 0.08f);
        add("headlight_r", PartRole.HEADLIGHT, Material.SEA_LANTERN, -1.08f, 1.12f, 5.00f, 0.32f, 0.24f, 0.08f);
        add("turn_fl", PartRole.TURN_LEFT, Material.ORANGE_CONCRETE, 1.32f, 1.38f, 5.00f, 0.18f, 0.14f, 0.08f);
        add("turn_fr", PartRole.TURN_RIGHT, Material.ORANGE_CONCRETE, -1.32f, 1.38f, 5.00f, 0.18f, 0.14f, 0.08f);

        add("bumper_rear", PartRole.FIXED, Material.DEEPSLATE_TILES, 0, 0.65f, -5.02f, 3.04f, 0.24f, 0.22f);
        add("plate_rear", PartRole.FIXED, Material.QUARTZ_SLAB, 0, 0.95f, -5.02f, 0.65f, 0.18f, 0.05f);
        add("exhaust", PartRole.FIXED, Material.GRAY_TERRACOTTA, 0.95f, 0.48f, -5.08f, 0.16f, 0.16f, 0.45f);
        add("taillight_l", PartRole.TAILLIGHT, Material.REDSTONE_LAMP, 1.15f, 1.15f, -5.00f, 0.24f, 0.36f, 0.08f);
        add("taillight_r", PartRole.TAILLIGHT, Material.REDSTONE_LAMP, -1.15f, 1.15f, -5.00f, 0.24f, 0.36f, 0.08f);
        add("turn_rl", PartRole.TURN_LEFT, Material.ORANGE_CONCRETE, 1.32f, 1.38f, -5.00f, 0.16f, 0.16f, 0.08f);
        add("turn_rr", PartRole.TURN_RIGHT, Material.ORANGE_CONCRETE, -1.32f, 1.38f, -5.00f, 0.16f, 0.16f, 0.08f);

        add("roof_main", PartRole.ROOF, null, 0, 3.25f, 0, 2.86f, 0.22f, 9.7f);
        add("roof_crown", PartRole.ROOF, null, 0, 3.42f, 0, 2.40f, 0.14f, 9.1f);
        add("roof_vent_1", PartRole.FIXED, Material.LIGHT_GRAY_CONCRETE, 0, 3.60f, 2.2f, 1.10f, 0.18f, 1.10f);
        add("roof_vent_2", PartRole.FIXED, Material.LIGHT_GRAY_CONCRETE, 0, 3.60f, -1.8f, 1.10f, 0.18f, 1.10f);
        add("route_box", PartRole.FIXED, Material.BLACK_CONCRETE, 0, 3.08f, 4.96f, 1.35f, 0.28f, 0.10f);

        add("wheel_fl", PartRole.WHEEL_FL, Material.BLACK_CONCRETE, 1.28f, 0.50f, 3.20f, 0.38f, 0.96f, 0.96f);
        add("wheel_fr", PartRole.WHEEL_FR, Material.BLACK_CONCRETE, -1.28f, 0.50f, 3.20f, 0.38f, 0.96f, 0.96f);
        add("wheel_rl", PartRole.WHEEL_RL, Material.BLACK_CONCRETE, 1.28f, 0.50f, -2.90f, 0.38f, 0.96f, 0.96f);
        add("wheel_rr", PartRole.WHEEL_RR, Material.BLACK_CONCRETE, -1.28f, 0.50f, -2.90f, 0.38f, 0.96f, 0.96f);

        add("door_front_l", PartRole.DOOR_FRONT_L, Material.IRON_BLOCK, -1.42f, 1.80f, 3.88f, 0.12f, 2.02f, 0.54f);
        add("door_front_r", PartRole.DOOR_FRONT_R, Material.IRON_BLOCK, -1.42f, 1.80f, 3.32f, 0.12f, 2.02f, 0.54f);
        add("door_rear_l", PartRole.DOOR_REAR_L, Material.IRON_BLOCK, -1.42f, 1.80f, -1.52f, 0.12f, 2.02f, 0.54f);
        add("door_rear_r", PartRole.DOOR_REAR_R, Material.IRON_BLOCK, -1.42f, 1.80f, -2.08f, 0.12f, 2.02f, 0.54f);

        add("dashboard", PartRole.FIXED, Material.DARK_OAK_PLANKS, 0.75f, 1.38f, 4.45f, 1.20f, 0.42f, 0.55f);
        add("speedometer", PartRole.FIXED, Material.BLACK_CONCRETE, 0.85f, 1.62f, 4.50f, 0.45f, 0.18f, 0.25f);
        add("cabin_divider", PartRole.FIXED, Material.IRON_BARS, 0.75f, 1.85f, 2.95f, 1.20f, 1.75f, 0.08f);
        add("handrail_top_l", PartRole.FIXED, Material.LIGHT_GRAY_CONCRETE, 0.62f, 2.85f, -0.3f, 0.07f, 0.07f, 7.6f);
        add("handrail_top_r", PartRole.FIXED, Material.LIGHT_GRAY_CONCRETE, -0.62f, 2.85f, -0.3f, 0.07f, 0.07f, 7.6f);
        add("cabin_lamp_1", PartRole.FIXED, Material.OCHRE_FROGLIGHT, 0, 3.08f, 2.0f, 0.45f, 0.08f, 0.45f);
        add("cabin_lamp_2", PartRole.FIXED, Material.OCHRE_FROGLIGHT, 0, 3.08f, -0.5f, 0.45f, 0.08f, 0.45f);
        add("cabin_lamp_3", PartRole.FIXED, Material.OCHRE_FROGLIGHT, 0, 3.08f, -3.0f, 0.45f, 0.08f, 0.45f);

        float[][] seatCoords = {
                {  0.85f, 3.65f },
                { -0.65f, 2.35f },
                {  0.92f, 1.40f }, { -0.92f, 1.40f },
                {  0.92f, 0.10f }, { -0.92f, 0.10f },
                {  0.92f, -1.10f }, { -0.92f, -3.20f },
                {  0.92f, -3.20f }, {  0.00f, -4.15f }
        };
        for (int i = 0; i < seatCoords.length; i++) {
            float sx = seatCoords[i][0];
            float sz = seatCoords[i][1];
            add("seat_base_" + i, PartRole.FIXED, Material.BROWN_WOOL, sx, 0.98f, sz, 0.72f, 0.28f, 0.62f);
            add("seat_back_" + i, PartRole.FIXED, Material.BROWN_WOOL, sx, 1.38f, sz - 0.26f, 0.72f, 0.68f, 0.14f);
        }
    }

    private void add(String key, PartRole role, Material mat, float x, float y, float z, float sx, float sy, float sz) {
        specs.add(new ModelPartSpec(key, role, mat, new Vector3f(x, y, z), new Vector3f(sx, sy, sz), 0, 0, 0));
    }

    public void spawn(Location origin, BusColor color) {
        if (spawned) despawn();
        World world = origin.getWorld();
        if (world == null) return;

        NamespacedKey idKey = new NamespacedKey(plugin, PDC_BUS_ID);
        NamespacedKey partKey = new NamespacedKey(plugin, PDC_PART_TYPE);

        for (ModelPartSpec spec : specs) {
            BlockDisplay bd = world.spawn(origin, BlockDisplay.class, e -> {
                e.setBlock(Bukkit.createBlockData(resolveMaterial(spec, color, false, false, false)));
                e.setPersistent(false);
                e.setViewRange(2.5f);
                e.setInterpolationDuration(2);
                e.setInterpolationDelay(0);
                e.getPersistentDataContainer().set(idKey, PersistentDataType.STRING, busId.toString());
            });
            blockParts.put(spec.key(), bd);
        }

        this.steeringWheel = world.spawn(origin, ItemDisplay.class, e -> {
            e.setItemStack(new ItemStack(Material.MUSIC_DISC_13));
            e.setPersistent(false);
            e.setInterpolationDuration(2);
            e.getPersistentDataContainer().set(idKey, PersistentDataType.STRING, busId.toString());
        });
        extraEntities.add(steeringWheel);

        this.frontDoorHitbox = spawnInteraction(world, origin, 1.3f, 2.2f, idKey, partKey, "front_door");
        this.rearDoorHitbox = spawnInteraction(world, origin, 1.3f, 2.2f, idKey, partKey, "rear_door");
        this.bodyHitbox = spawnInteraction(world, origin, 3.0f, 3.5f, idKey, partKey, "body");

        this.spawned = true;
        updateTransforms(origin, 0f, 0f, 0f, 0f);
    }

    private Interaction spawnInteraction(World world, Location origin, float w, float h,
                                         NamespacedKey idKey, NamespacedKey partKey, String type) {
        Interaction in = world.spawn(origin, Interaction.class, e -> {
            e.setInteractionWidth(w);
            e.setInteractionHeight(h);
            e.setResponsive(true);
            e.setPersistent(false);
            e.getPersistentDataContainer().set(idKey, PersistentDataType.STRING, busId.toString());
            e.getPersistentDataContainer().set(partKey, PersistentDataType.STRING, type);
        });
        extraEntities.add(in);
        return in;
    }

    public void updateTransforms(Location origin, float wheelSpinRad, float steerRad,
                                 float frontDoorOpen, float rearDoorOpen) {
        if (!spawned) return;
        float yawRad = (float) Math.toRadians(-origin.getYaw());
        Quaternionf busRot = new Quaternionf().rotateY(yawRad);

        for (ModelPartSpec spec : specs) {
            BlockDisplay bd = blockParts.get(spec.key());
            if (bd == null || !bd.isValid()) continue;

            Vector3f pos = new Vector3f(spec.localPos());
            Quaternionf localRot = new Quaternionf();

            if (spec.role() == PartRole.DOOR_FRONT_L) pos.z += frontDoorOpen * 0.48f;
            else if (spec.role() == PartRole.DOOR_FRONT_R) pos.z -= frontDoorOpen * 0.48f;
            else if (spec.role() == PartRole.DOOR_REAR_L) pos.z += rearDoorOpen * 0.48f;
            else if (spec.role() == PartRole.DOOR_REAR_R) pos.z -= rearDoorOpen * 0.48f;

            if (spec.role() == PartRole.WHEEL_FL || spec.role() == PartRole.WHEEL_FR) {
                localRot.rotateY(steerRad).rotateX(wheelSpinRad);
            } else if (spec.role() == PartRole.WHEEL_RL || spec.role() == PartRole.WHEEL_RR) {
                localRot.rotateX(wheelSpinRad);
            }

            Vector3f worldOffset = new Vector3f(pos).rotate(busRot);
            Vector3f halfScale = new Vector3f(spec.scale()).mul(-0.5f);
            Quaternionf finalRot = new Quaternionf(busRot).mul(localRot);
            Vector3f centeredTranslation = worldOffset.add(new Vector3f(halfScale).rotate(finalRot));

            bd.teleport(origin);
            bd.setInterpolationDelay(0);
            bd.setTransformation(new Transformation(
                    centeredTranslation, finalRot, spec.scale(), new Quaternionf()
            ));
        }

        if (steeringWheel != null && steeringWheel.isValid()) {
            Vector3f wheelPos = new Vector3f(0.85f, 1.55f, 4.18f).rotate(busRot);
            Quaternionf wheelRot = new Quaternionf(busRot)
                    .rotateX((float) Math.toRadians(55))
                    .rotateZ(-steerRad * 2.5f);
            steeringWheel.teleport(origin);
            steeringWheel.setTransformation(new Transformation(
                    wheelPos, wheelRot, new Vector3f(0.55f, 0.55f, 0.55f), new Quaternionf()
            ));
        }

        teleportOffset(frontDoorHitbox, origin, busRot, -1.45f, 0.7f, 3.60f);
        teleportOffset(rearDoorHitbox, origin, busRot, -1.45f, 0.7f, -1.80f);
        teleportOffset(bodyHitbox, origin, busRot, 0f, 0.5f, 0f);
    }

    private void teleportOffset(Entity e, Location origin, Quaternionf rot, float lx, float ly, float lz) {
        if (e == null || !e.isValid()) return;
        Vector3f off = new Vector3f(lx, ly, lz).rotate(rot);
        e.teleport(origin.clone().add(off.x, off.y, off.z));
    }

    public void applyColorAndLights(BusColor color, boolean headlights, boolean turnLeft, boolean turnRight) {
        if (!spawned) return;
        for (ModelPartSpec spec : specs) {
            BlockDisplay bd = blockParts.get(spec.key());
            if (bd != null && bd.isValid()) {
                Material mat = resolveMaterial(spec, color, headlights, turnLeft, turnRight);
                bd.setBlock(Bukkit.createBlockData(mat));
                if (spec.role() == PartRole.HEADLIGHT && headlights) {
                    bd.setBrightness(new Display.Brightness(15, 15));
                } else {
                    bd.setBrightness(null);
                }
            }
        }
    }

    private Material resolveMaterial(ModelPartSpec spec, BusColor color,
                                     boolean headlights, boolean turnLeft, boolean turnRight) {
        return switch (spec.role()) {
            case PRIMARY_BODY -> color.primary();
            case SECONDARY_BODY -> color.secondary();
            case ROOF -> color.roof();
            case STRIPE -> color.stripe();
            case INTERIOR -> color.interior();
            case HEADLIGHT -> headlights ? Material.SEA_LANTERN : Material.LIGHT_GRAY_STAINED_GLASS;
            case TAILLIGHT -> headlights ? Material.REDSTONE_BLOCK : Material.RED_CONCRETE;
            case TURN_LEFT -> turnLeft ? Material.GLOWSTONE : Material.ORANGE_TERRACOTTA;
            case TURN_RIGHT -> turnRight ? Material.GLOWSTONE : Material.ORANGE_TERRACOTTA;
            default -> spec.fixedMaterial() != null ? spec.fixedMaterial() : Material.STONE;
        };
    }

    public void despawn() {
        blockParts.values().forEach(e -> { if (e != null && e.isValid()) e.remove(); });
        blockParts.clear();
        extraEntities.forEach(e -> { if (e != null && e.isValid()) e.remove(); });
        extraEntities.clear();
        spawned = false;
    }

    public boolean isSpawned() { return spawned; }
}

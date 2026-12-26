package ru.sovietbus.model;

import org.bukkit.Material;
import org.joml.Vector3f;

public record ModelPartSpec(
        String key,
        PartRole role,
        Material fixedMaterial,
        Vector3f localPos,
        Vector3f scale,
        float pitchDeg,
        float yawDeg,
        float rollDeg
) {
    public enum PartRole {
        PRIMARY_BODY, SECONDARY_BODY, ROOF, STRIPE, INTERIOR,
        FIXED, HEADLIGHT, TAILLIGHT, TURN_LEFT, TURN_RIGHT,
        WHEEL_FL, WHEEL_FR, WHEEL_RL, WHEEL_RR,
        DOOR_FRONT_L, DOOR_FRONT_R, DOOR_REAR_L, DOOR_REAR_R
    }
}

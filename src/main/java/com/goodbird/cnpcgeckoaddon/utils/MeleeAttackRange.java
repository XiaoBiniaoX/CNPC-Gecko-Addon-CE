package com.goodbird.cnpcgeckoaddon.utils;

import net.minecraft.world.phys.AABB;

public final class MeleeAttackRange {
    private MeleeAttackRange() {}

    public static boolean isWithinRange(AABB attacker, AABB target, double range) {
        // Measure the gap between the actual hitboxes; width must not become vertical reach.
        double dx = Math.max(0.0, Math.max(attacker.minX - target.maxX, target.minX - attacker.maxX));
        double dy = Math.max(0.0, Math.max(attacker.minY - target.maxY, target.minY - attacker.maxY));
        double dz = Math.max(0.0, Math.max(attacker.minZ - target.maxZ, target.minZ - attacker.maxZ));
        double reach = Math.max(0.0, range);
        return dx * dx + dy * dy + dz * dz <= reach * reach;
    }
}

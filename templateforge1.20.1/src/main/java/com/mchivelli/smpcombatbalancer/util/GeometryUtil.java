package com.mchivelli.smpcombatbalancer.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Utility for geometric calculations (backstab detection)
 */
public class GeometryUtil {
    
    /**
     * Check if attacker is behind target
     * @param attacker The attacking entity
     * @param target The target being attacked
     * @param angleThreshold Angle in degrees (default 120)
     * @return true if attacker is behind target
     */
    public static boolean isAttackingFromBehind(Entity attacker, LivingEntity target, double angleThreshold) {
        // Get target's look direction (where they're facing)
        Vec3 targetLookVec = target.getLookAngle();
        
        // Get vector from target to attacker
        Vec3 toAttacker = attacker.position()
            .subtract(target.position())
            .normalize();
        
        // Calculate dot product
        // Dot product = 1 when same direction, -1 when opposite, 0 when perpendicular
        double dotProduct = targetLookVec.dot(toAttacker);
        
        // Clamp to avoid NaN from Math.acos
        dotProduct = Math.max(-1.0, Math.min(1.0, dotProduct));
        
        // Convert to angle in degrees
        double angleRadians = Math.acos(dotProduct);
        double angleDegrees = Math.toDegrees(angleRadians);
        
        // If angle > threshold, attacker is behind target
        return angleDegrees > angleThreshold;
    }
    
    /**
     * Get angle between target's facing and attacker position
     * Used for debugging
     */
    public static double getAttackAngle(Entity attacker, LivingEntity target) {
        Vec3 targetLookVec = target.getLookAngle();
        Vec3 toAttacker = attacker.position()
            .subtract(target.position())
            .normalize();
        
        double dotProduct = targetLookVec.dot(toAttacker);
        dotProduct = Math.max(-1.0, Math.min(1.0, dotProduct));
        double angleRadians = Math.acos(dotProduct);
        return Math.toDegrees(angleRadians);
    }
}

package com.mchivelli.smpcombatbalancer.data;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tracks backstab cooldowns between player pairs
 * Prevents backstab spam
 */
public class BackstabCooldown {
    private static final Map<String, Long> cooldowns = new ConcurrentHashMap<>();
    
    /**
     * Check if attacker can backstab this target
     */
    public static boolean canBackstab(UUID attacker, UUID target) {
        String key = makeKey(attacker, target);
        Long cooldownEnd = cooldowns.get(key);
        
        if (cooldownEnd == null) return true;
        
        long currentTime = System.currentTimeMillis();
        return currentTime >= cooldownEnd;
    }
    
    /**
     * Set backstab cooldown for attacker-target pair
     */
    public static void setBackstabCooldown(UUID attacker, UUID target, int cooldownSeconds) {
        String key = makeKey(attacker, target);
        long cooldownEnd = System.currentTimeMillis() + (cooldownSeconds * 1000L);
        cooldowns.put(key, cooldownEnd);
    }
    
    /**
     * Clean up expired cooldowns
     */
    public static void cleanup() {
        long currentTime = System.currentTimeMillis();
        cooldowns.entrySet().removeIf(entry -> currentTime >= entry.getValue());
    }
    
    private static String makeKey(UUID attacker, UUID target) {
        return attacker.toString() + "-" + target.toString();
    }
}

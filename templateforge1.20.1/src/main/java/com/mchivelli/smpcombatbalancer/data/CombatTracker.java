package com.mchivelli.smpcombatbalancer.data;

import net.minecraft.world.entity.player.Player;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tracks combat state for each player
 * Used for TTK system regeneration
 */
public class CombatTracker {
    private static final Map<UUID, CombatState> states = new ConcurrentHashMap<>();
    
    public static class CombatState {
        public boolean inCombat;
        public long lastDamageTime;
        public float regenAccumulator;
        
        public CombatState() {
            this.inCombat = false;
            this.lastDamageTime = 0;
            this.regenAccumulator = 0;
        }
    }
    
    /**
     * Mark player as in combat
     */
    public static void markInCombat(Player player) {
        UUID id = player.getUUID();
        CombatState state = states.computeIfAbsent(id, k -> new CombatState());
        state.inCombat = true;
        state.lastDamageTime = System.currentTimeMillis();
    }
    
    /**
     * Check if player is in combat
     */
    public static boolean isInCombat(Player player) {
        CombatState state = states.get(player.getUUID());
        return state != null && state.inCombat;
    }
    
    /**
     * Get combat state for player (creates if not exists)
     */
    public static CombatState getState(Player player) {
        return states.computeIfAbsent(player.getUUID(), k -> new CombatState());
    }
    
    /**
     * Update combat states (called from tick handler)
     */
    public static void tick(int timeoutSeconds) {
        long currentTime = System.currentTimeMillis();
        long timeout = timeoutSeconds * 1000L;
        
        states.values().forEach(state -> {
            if (state.inCombat && (currentTime - state.lastDamageTime) > timeout) {
                state.inCombat = false;
            }
        });
    }
    
    /**
     * Cleanup old entries
     */
    public static void cleanup() {
        long currentTime = System.currentTimeMillis();
        states.entrySet().removeIf(entry -> 
            (currentTime - entry.getValue().lastDamageTime) > 300000 // 5 minutes
        );
    }
}

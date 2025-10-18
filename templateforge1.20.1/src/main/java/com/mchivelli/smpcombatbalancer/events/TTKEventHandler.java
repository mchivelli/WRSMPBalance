package com.mchivelli.smpcombatbalancer.events;

import com.mchivelli.smpcombatbalancer.SMPCombatBalancerMod;
import com.mchivelli.smpcombatbalancer.config.SMPConfig;
import com.mchivelli.smpcombatbalancer.data.CombatTracker;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Module 1: TTK System
 * Handles damage reduction and regeneration
 */
public class TTKEventHandler {
    
    private int tickCounter = 0;
    
    /**
     * Reduce PvP damage by configured amount
     */
    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        // Check if damage reduction enabled
        if (!SMPConfig.DAMAGE_REDUCTION_ENABLED.get()) return;
        
        // Check if both entities are players (PvP)
        if (!(event.getEntity() instanceof Player target)) return;
        if (!(event.getSource().getEntity() instanceof Player attacker)) return;
        
        // Apply damage reduction
        float originalDamage = event.getAmount();
        float multiplier = SMPConfig.PVP_DAMAGE_MULT.get().floatValue();
        float newDamage = originalDamage * multiplier;
        
        event.setAmount(newDamage);
        
        // Mark both players as in combat
        CombatTracker.markInCombat(attacker);
        CombatTracker.markInCombat(target);
        
        // Debug log
        if (SMPConfig.DEBUG_LOGGING.get()) {
            SMPCombatBalancerMod.LOGGER.debug("PvP damage reduced: {} -> {}", originalDamage, newDamage);
        }
    }
    
    /**
     * Handle regeneration based on combat state
     */
    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (event.player.level().isClientSide) return;
        
        // Only process every 10 ticks (0.5 seconds)
        if (++tickCounter % 10 != 0) return;
        
        // Check if regen enabled
        if (!SMPConfig.COMBAT_REGEN_ENABLED.get()) {
            // Still need to update combat state timeout
            if (tickCounter % 20 == 0) { // Every second
                CombatTracker.tick(SMPConfig.COMBAT_TIMEOUT.get());
            }
            return;
        }
        
        ServerPlayer player = (ServerPlayer) event.player;
        CombatTracker.CombatState state = CombatTracker.getState(player);
        
        // Update combat timeout
        CombatTracker.tick(SMPConfig.COMBAT_TIMEOUT.get());
        
        // Determine regen rate
        float regenPerSecond = state.inCombat ? 
            SMPConfig.COMBAT_REGEN.get().floatValue() : 
            SMPConfig.OUT_OF_COMBAT_REGEN.get().floatValue();
        
        // Accumulate regen (0.5 seconds worth)
        state.regenAccumulator += (regenPerSecond * 0.5f);
        
        // Apply whole HP amounts
        if (state.regenAccumulator >= 1.0f) {
            int wholeHP = (int) state.regenAccumulator;
            state.regenAccumulator -= wholeHP;
            
            float currentHealth = player.getHealth();
            float maxHealth = player.getMaxHealth();
            if (currentHealth < maxHealth) {
                player.setHealth(Math.min(currentHealth + wholeHP, maxHealth));
            }
        }
        
        // Cleanup every 60 seconds
        if (tickCounter % 1200 == 0) {
            CombatTracker.cleanup();
        }
    }
}

package com.mchivelli.smpcombatbalancer.events;

import com.mchivelli.smpcombatbalancer.SMPCombatBalancerMod;
import com.mchivelli.smpcombatbalancer.config.SMPConfig;
import com.mchivelli.smpcombatbalancer.data.BackstabCooldown;
import com.mchivelli.smpcombatbalancer.util.ArmorClassifier;
import com.mchivelli.smpcombatbalancer.util.GeometryUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Module 3: Rogue System
 * Handles backstab and stealth mechanics
 */
public class RogueSystemHandler {
    
    private int tickCounter = 0;
    
    /**
     * Detect and apply backstab damage
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onLivingDamage(LivingDamageEvent event) {
        // Check if rogue system enabled
        if (!SMPConfig.ROGUE_SYSTEM_ENABLED.get()) return;
        
        // Check if attacker and target are players
        if (!(event.getEntity() instanceof ServerPlayer target)) return;
        if (!(event.getSource().getEntity() instanceof ServerPlayer attacker)) return;
        
        // Check if attacker is wearing warrior armor (BLOCKS backstab)
        if (ArmorClassifier.isWearingWarriorArmor(attacker)) {
            return; // Dragonsteel or warrior set blocks backstab
        }
        
        // Check if using light weapon (NOT heavy weapon)
        if (!isLightWeapon(attacker.getMainHandItem())) {
            return; // Heavy weapons can't backstab
        }
        
        // Check if physical attack (not spell)
        if (!isPhysicalAttack(event.getSource())) return;
        
        // Check backstab cooldown
        if (!BackstabCooldown.canBackstab(attacker.getUUID(), target.getUUID())) {
            return; // Still on cooldown
        }
        
        // Check if attacking from behind
        double angleThreshold = SMPConfig.BACKSTAB_ANGLE.get();
        if (!GeometryUtil.isAttackingFromBehind(attacker, target, angleThreshold)) {
            return; // Not from behind
        }
        
        // Apply backstab multiplier
        float originalDamage = event.getAmount();
        float multiplier = SMPConfig.BACKSTAB_MULTIPLIER.get().floatValue();
        float newDamage = originalDamage * multiplier;
        event.setAmount(newDamage);
        
        // Set cooldown
        int cooldownSeconds = SMPConfig.BACKSTAB_COOLDOWN.get();
        BackstabCooldown.setBackstabCooldown(attacker.getUUID(), target.getUUID(), cooldownSeconds);
        
        // Visual and audio feedback
        sendBackstabFeedback(attacker, target);
        
        // Debug log
        if (SMPConfig.DEBUG_LOGGING.get()) {
            SMPCombatBalancerMod.LOGGER.debug("BACKSTAB: {} attacked {} from behind. Damage: {} -> {}",
                attacker.getName().getString(), target.getName().getString(),
                originalDamage, newDamage);
        }
    }
    
    /**
     * Periodic cleanup of cooldowns
     */
    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        
        // Cleanup every 60 seconds
        if (++tickCounter % 1200 == 0) {
            BackstabCooldown.cleanup();
        }
    }
    
    /**
     * Check if weapon is light (can backstab)
     */
    private boolean isLightWeapon(ItemStack weapon) {
        if (weapon.isEmpty()) return false;
        
        // Swords and daggers are light weapons
        if (weapon.getItem() instanceof SwordItem) {
            // Check if it's NOT a heavy sword variant
            String itemName = weapon.getDescriptionId().toLowerCase();
            if (itemName.contains("heavy") || itemName.contains("greatsword")) {
                return false; // Heavy sword
            }
            return true; // Normal sword
        }
        
        // Daggers (if mod adds them)
        if (weapon.getDescriptionId().toLowerCase().contains("dagger")) {
            return true;
        }
        
        // Bows for ranged backstab
        if (weapon.getItem() instanceof BowItem) {
            return true;
        }
        
        return false;
    }
    
    /**
     * Check if damage is physical (not spell)
     */
    private boolean isPhysicalAttack(DamageSource source) {
        // Melee attacks
        if (source.is(DamageTypes.PLAYER_ATTACK)) return true;
        
        // Arrow/projectile attacks
        if (source.getDirectEntity() instanceof AbstractArrow) return true;
        
        // Epic Fight attacks (would need Epic Fight API)
        String msgId = source.getMsgId();
        if (msgId.contains("epicfight")) return true;
        
        // NOT spell damage
        return !msgId.contains("magic") && !msgId.contains("spell");
    }
    
    /**
     * Send backstab feedback to players
     */
    private void sendBackstabFeedback(ServerPlayer attacker, ServerPlayer target) {
        // Send to attacker
        attacker.displayClientMessage(
            Component.literal("BACKSTAB!")
                .withStyle(ChatFormatting.RED, ChatFormatting.BOLD),
            true // actionbar
        );
        
        // Play sound for attacker
        attacker.level().playSound(null, attacker.blockPosition(),
            SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS,
            1.0f, 1.5f);
        
        // Spawn critical hit particles
        ((ServerLevel) attacker.level()).sendParticles(
            ParticleTypes.CRIT,
            target.getX(), target.getY() + 1.0, target.getZ(),
            20, // count
            0.5, 0.5, 0.5, // spread
            0.1 // speed
        );
    }
}

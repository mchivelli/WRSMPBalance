package com.mchivelli.smpcombatbalancer.events;

import com.mchivelli.smpcombatbalancer.SMPCombatBalancerMod;
import com.mchivelli.smpcombatbalancer.config.SMPConfig;
import com.mchivelli.smpcombatbalancer.util.ArmorClassifier;
import com.mchivelli.smpcombatbalancer.util.ArmorClassifier.ArmorTier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Module 2: Armor System
 * Handles armor-based spell tier restrictions
 * 
 * NOTE: This is a basic implementation. Full Iron's Spells integration
 * requires SpellPreCastEvent which needs the Iron's Spells API properly loaded.
 * 
 * The spell restriction logic would be:
 * 1. Listen to SpellPreCastEvent from Iron's Spells
 * 2. Get player's armor tier
 * 3. Get spell tier (would need spell classification system)
 * 4. Block if spell tier > max allowed tier
 * 5. Apply cast speed and power penalties
 */
public class ArmorSystemHandler {
    
    /**
     * Detect armor changes and notify player of tier
     */
    @SubscribeEvent
    public void onArmorChange(LivingEquipmentChangeEvent event) {
        // Check if armor system enabled
        if (!SMPConfig.ARMOR_SYSTEM_ENABLED.get()) return;
        
        // Check if entity is player
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        
        // Check if armor slot changed
        EquipmentSlot slot = event.getSlot();
        if (!slot.getType().equals(EquipmentSlot.Type.ARMOR)) return;
        
        // Get new tier
        ArmorTier newTier = ArmorClassifier.classifyPlayer(player);
        
        // Show feedback message
        showTierChangeMessage(player, newTier);
        
        // Debug log
        if (SMPConfig.DEBUG_LOGGING.get()) {
            SMPCombatBalancerMod.LOGGER.debug("Player {} changed to tier: {}", 
                player.getName().getString(), newTier.name());
        }
    }
    
    /**
     * Show tier change message to player
     */
    private void showTierChangeMessage(ServerPlayer player, ArmorTier tier) {
        String message = switch (tier) {
            case MAGE -> "§bMage Mode: §fAll spells available, full power";
            case ROGUE -> "§aRogue Mode: §fTier 1-3 spells, 85% power, backstab enabled";
            case WARRIOR -> "§cWarrior Mode: §fTier 1-2 spells only, 75% power, no backstab";
        };
        
        player.displayClientMessage(
            Component.literal(message),
            true // actionbar
        );
    }
    
    /* 
     * TODO: Implement spell restriction when Iron's Spells API is available
     * 
     * @SubscribeEvent(priority = EventPriority.HIGHEST)
     * public void onSpellPreCast(SpellPreCastEvent event) {
     *     if (!SMPConfig.ARMOR_SYSTEM_ENABLED.get()) return;
     *     if (!(event.getEntity() instanceof ServerPlayer player)) return;
     *     
     *     ArmorTier armorTier = ArmorClassifier.classifyPlayer(player);
     *     AbstractSpell spell = event.getSpell();
     *     int spellTier = getSpellTier(spell); // Would need spell classifier
     *     
     *     if (spellTier > armorTier.maxSpellTier) {
     *         event.setCanceled(true);
     *         player.displayClientMessage(
     *             Component.literal("Your armor is too heavy for this spell!")
     *                 .withStyle(ChatFormatting.RED),
     *             true
     *         );
     *         return;
     *     }
     *     
     *     // Apply penalties
     *     int baseCastTime = event.getCastTime();
     *     double castSpeedMult = armorTier.getCastSpeed();
     *     int newCastTime = (int) (baseCastTime / castSpeedMult);
     *     event.setCastTime(newCastTime);
     *     
     *     double currentPower = event.getSpellPower();
     *     double newPower = currentPower * armorTier.getSpellPower();
     *     event.setSpellPower(newPower);
     * }
     */
}

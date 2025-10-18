package com.mchivelli.smpcombatbalancer.util;

import com.mchivelli.smpcombatbalancer.config.SMPConfig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Classifies players into armor tiers based on equipment
 */
public class ArmorClassifier {
    
    public enum ArmorTier {
        MAGE(5, SMPConfig.MAGE_SPELL_POWER, SMPConfig.MAGE_CAST_SPEED),
        ROGUE(3, SMPConfig.ROGUE_SPELL_POWER, SMPConfig.ROGUE_CAST_SPEED),
        WARRIOR(2, SMPConfig.WARRIOR_SPELL_POWER, SMPConfig.WARRIOR_CAST_SPEED);
        
        public final int maxSpellTier;
        public final ForgeConfigSpec.DoubleValue spellPower;
        public final ForgeConfigSpec.DoubleValue castSpeed;
        
        ArmorTier(int maxTier, ForgeConfigSpec.DoubleValue power, ForgeConfigSpec.DoubleValue speed) {
            this.maxSpellTier = maxTier;
            this.spellPower = power;
            this.castSpeed = speed;
        }
        
        public double getSpellPower() {
            return spellPower.get();
        }
        
        public double getCastSpeed() {
            return castSpeed.get();
        }
    }
    
    /**
     * Classify player based on armor worn
     */
    public static ArmorTier classifyPlayer(Player player) {
        int heavyCount = 0;
        int mediumCount = 0;
        
        for (ItemStack armorPiece : player.getArmorSlots()) {
            if (armorPiece.isEmpty()) continue;
            
            if (isHeavyArmor(armorPiece)) {
                heavyCount++;
            } else if (isMediumArmor(armorPiece)) {
                mediumCount++;
            }
        }
        
        // Classification logic
        if (heavyCount >= 3) return ArmorTier.WARRIOR;
        if (mediumCount >= 2) return ArmorTier.ROGUE;
        return ArmorTier.MAGE;
    }
    
    /**
     * Check if armor is heavy (Warrior tier)
     */
    private static boolean isHeavyArmor(ItemStack armor) {
        if (!(armor.getItem() instanceof ArmorItem armorItem)) return false;
        
        String matName = armorItem.getMaterial().toString().toLowerCase();
        
        // Exclude battlemage gear (mage-specific armor)
        if (matName.contains("battlemage") || matName.contains("mage_")) {
            return false;
        }
        
        // Check for heavy armor types
        return matName.contains("diamond") ||
               matName.contains("netherite") ||
               matName.contains("dragonsteel") ||
               matName.contains("heavy_") ||
               matName.contains("warrior_");
    }
    
    /**
     * Check if armor is medium (Rogue tier)
     */
    private static boolean isMediumArmor(ItemStack armor) {
        if (!(armor.getItem() instanceof ArmorItem armorItem)) return false;
        
        String matName = armorItem.getMaterial().toString().toLowerCase();
        
        // Check for medium armor types
        return matName.contains("iron") ||
               matName.contains("chainmail") ||
               matName.contains("chain");
    }
    
    /**
     * Check if player is wearing warrior-exclusive armor (blocks rogue mechanics)
     */
    public static boolean isWearingWarriorArmor(Player player) {
        for (ItemStack armor : player.getArmorSlots()) {
            if (armor.isEmpty()) continue;
            if (!(armor.getItem() instanceof ArmorItem armorItem)) continue;
            
            String matName = armorItem.getMaterial().toString().toLowerCase();
            
            // Check for warrior-exclusive armor
            if (matName.contains("dragonsteel") || 
                matName.contains("warrior_") ||
                matName.contains("heavy_")) {
                return true;
            }
        }
        return false;
    }
}

package com.mchivelli.smpcombatbalancer.config;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Configuration for SMP Combat Balancer
 * All balance values can be adjusted here
 */
public class SMPConfig {
    public static final ForgeConfigSpec SPEC;
    
    // TTK System
    public static final ForgeConfigSpec.BooleanValue DAMAGE_REDUCTION_ENABLED;
    public static final ForgeConfigSpec.DoubleValue PVP_DAMAGE_MULT;
    public static final ForgeConfigSpec.BooleanValue COMBAT_REGEN_ENABLED;
    public static final ForgeConfigSpec.DoubleValue COMBAT_REGEN;
    public static final ForgeConfigSpec.DoubleValue OUT_OF_COMBAT_REGEN;
    public static final ForgeConfigSpec.IntValue COMBAT_TIMEOUT;
    
    // Armor System
    public static final ForgeConfigSpec.BooleanValue ARMOR_SYSTEM_ENABLED;
    public static final ForgeConfigSpec.DoubleValue MAGE_SPELL_POWER;
    public static final ForgeConfigSpec.DoubleValue MAGE_CAST_SPEED;
    public static final ForgeConfigSpec.DoubleValue ROGUE_SPELL_POWER;
    public static final ForgeConfigSpec.DoubleValue ROGUE_CAST_SPEED;
    public static final ForgeConfigSpec.DoubleValue WARRIOR_SPELL_POWER;
    public static final ForgeConfigSpec.DoubleValue WARRIOR_CAST_SPEED;
    
    // Rogue System
    public static final ForgeConfigSpec.BooleanValue ROGUE_SYSTEM_ENABLED;
    public static final ForgeConfigSpec.DoubleValue BACKSTAB_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue BACKSTAB_ANGLE;
    public static final ForgeConfigSpec.IntValue BACKSTAB_COOLDOWN;
    public static final ForgeConfigSpec.DoubleValue STEALTH_SPEED_BONUS;
    public static final ForgeConfigSpec.DoubleValue STEALTH_DAMAGE_BONUS;
    public static final ForgeConfigSpec.IntValue STEALTH_BONUS_DURATION;
    
    // Debug
    public static final ForgeConfigSpec.BooleanValue DEBUG_LOGGING;
    
    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        
        // TTK System Configuration
        builder.comment("TTK System - Increases fight duration by reducing damage")
            .push("ttk_system");
        
        DAMAGE_REDUCTION_ENABLED = builder
            .comment("Enable PvP damage reduction (CORE FEATURE)")
            .define("damage_reduction_enabled", true);
        
        PVP_DAMAGE_MULT = builder
            .comment("PvP damage multiplier (0.7 = 30% reduction, increases TTK)")
            .defineInRange("pvp_damage_multiplier", 0.7, 0.1, 1.0);
        
        COMBAT_REGEN_ENABLED = builder
            .comment("Enable combat regeneration (OPTIONAL - disabled by default)")
            .define("combat_regen_enabled", false);
        
        COMBAT_REGEN = builder
            .comment("HP regen per second while in combat")
            .defineInRange("combat_regen_per_second", 0.5, 0.0, 5.0);
        
        OUT_OF_COMBAT_REGEN = builder
            .comment("HP regen per second when out of combat")
            .defineInRange("out_of_combat_regen_per_second", 2.0, 0.0, 10.0);
        
        COMBAT_TIMEOUT = builder
            .comment("Seconds after last damage to be out of combat")
            .defineInRange("combat_timeout_seconds", 10, 1, 60);
        
        builder.pop();
        
        // Armor System Configuration
        builder.comment("Armor System - Spell tier restrictions based on armor type")
            .push("armor_system");
        
        ARMOR_SYSTEM_ENABLED = builder
            .comment("Enable armor-based spell restrictions")
            .define("enabled", true);
        
        MAGE_SPELL_POWER = builder
            .comment("Mage spell power multiplier (light armor)")
            .defineInRange("mage_spell_power", 1.0, 0.1, 2.0);
        
        MAGE_CAST_SPEED = builder
            .comment("Mage cast speed multiplier (light armor)")
            .defineInRange("mage_cast_speed", 1.0, 0.1, 2.0);
        
        ROGUE_SPELL_POWER = builder
            .comment("Rogue spell power multiplier (medium armor)")
            .defineInRange("rogue_spell_power", 0.85, 0.1, 2.0);
        
        ROGUE_CAST_SPEED = builder
            .comment("Rogue cast speed multiplier (medium armor)")
            .defineInRange("rogue_cast_speed", 0.9, 0.1, 2.0);
        
        WARRIOR_SPELL_POWER = builder
            .comment("Warrior spell power multiplier (heavy armor)")
            .defineInRange("warrior_spell_power", 0.75, 0.1, 2.0);
        
        WARRIOR_CAST_SPEED = builder
            .comment("Warrior cast speed multiplier (heavy armor)")
            .defineInRange("warrior_cast_speed", 0.7, 0.1, 2.0);
        
        builder.pop();
        
        // Rogue System Configuration
        builder.comment("Rogue System - Backstab and stealth mechanics")
            .push("rogue_system");
        
        ROGUE_SYSTEM_ENABLED = builder
            .comment("Enable rogue backstab and stealth mechanics")
            .define("enabled", true);
        
        BACKSTAB_MULTIPLIER = builder
            .comment("Backstab damage multiplier (2.0 = 2x damage)")
            .defineInRange("backstab_multiplier", 2.0, 1.0, 5.0);
        
        BACKSTAB_ANGLE = builder
            .comment("Angle threshold for backstab (120 = behind target)")
            .defineInRange("backstab_angle_threshold", 120.0, 60.0, 180.0);
        
        BACKSTAB_COOLDOWN = builder
            .comment("Cooldown between backstabs on same target (seconds)")
            .defineInRange("backstab_cooldown_seconds", 3, 0, 30);
        
        STEALTH_SPEED_BONUS = builder
            .comment("Speed bonus while stealthed (0.5 = 50% faster)")
            .defineInRange("stealth_speed_bonus", 0.5, 0.0, 2.0);
        
        STEALTH_DAMAGE_BONUS = builder
            .comment("Damage bonus after exiting stealth (0.5 = 50% more)")
            .defineInRange("stealth_damage_bonus", 0.5, 0.0, 2.0);
        
        STEALTH_BONUS_DURATION = builder
            .comment("Duration of damage bonus after stealth (seconds)")
            .defineInRange("stealth_bonus_duration_seconds", 5, 1, 30);
        
        builder.pop();
        
        // Debug Configuration
        builder.comment("Debug Options")
            .push("debug");
        
        DEBUG_LOGGING = builder
            .comment("Enable debug logging to console")
            .define("debug_logging", false);
        
        builder.pop();
        
        SPEC = builder.build();
    }
}

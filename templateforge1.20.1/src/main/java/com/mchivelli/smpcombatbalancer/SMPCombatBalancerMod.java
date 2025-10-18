package com.mchivelli.smpcombatbalancer;

import com.mchivelli.smpcombatbalancer.config.SMPConfig;
import com.mchivelli.smpcombatbalancer.events.TTKEventHandler;
import com.mchivelli.smpcombatbalancer.events.ArmorSystemHandler;
import com.mchivelli.smpcombatbalancer.events.RogueSystemHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * SMP Combat Balancer Mod
 * Balances PvP combat by:
 * 1. Increasing Time-To-Kill (TTK) via damage reduction
 * 2. Implementing armor-based spell tier restrictions  
 * 3. Adding rogue mechanics (backstab, stealth bonuses)
 * 
 * @author mchivelli
 */
@Mod("smpcombatbalancer")
public class SMPCombatBalancerMod {
    public static final String MOD_ID = "smpcombatbalancer";
    public static final Logger LOGGER = LogManager.getLogger();

    public SMPCombatBalancerMod() {
        LOGGER.info("Initializing SMP Combat Balancer");
        
        // Register configuration
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, SMPConfig.SPEC);
        
        // Register event handlers
        MinecraftForge.EVENT_BUS.register(new TTKEventHandler());
        MinecraftForge.EVENT_BUS.register(new ArmorSystemHandler());
        MinecraftForge.EVENT_BUS.register(new RogueSystemHandler());
        
        LOGGER.info("SMP Combat Balancer initialized successfully");
    }
}

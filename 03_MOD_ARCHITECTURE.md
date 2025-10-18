# Mod Architecture

## Project Structure

```
src/main/java/com/yourname/smpcombatbalancer/
├── SMPCombatBalancerMod.java           # Main mod class
├── config/
│   ├── SMPConfig.java                  # Config handler
│   └── ConfigValues.java               # Config value storage
├── events/
│   ├── TTKEventHandler.java            # Module 1: Damage reduction + regen
│   ├── ArmorSystemHandler.java         # Module 2: Armor restrictions
│   └── RogueSystemHandler.java         # Module 3: Backstab + stealth
├── data/
│   ├── CombatTracker.java              # Track combat state per player
│   ├── BackstabCooldown.java           # Track backstab cooldowns
│   └── PlayerArmorCache.java           # Cache armor classifications
├── util/
│   ├── ArmorClassifier.java            # Determine armor tier
│   ├── SpellTierClassifier.java        # Determine spell tiers
│   ├── GeometryUtil.java               # Angle calculations
│   └── MessageUtil.java                # Player feedback messages
└── network/
    ├── PacketHandler.java              # Network packet registration
    ├── SyncCombatStatePacket.java      # Sync combat flag to client
    └── BackstabFeedbackPacket.java     # Backstab visual feedback

src/main/resources/
├── META-INF/
│   └── mods.toml                       # Mod metadata
└── smpcombatbalancer.toml              # Default config file

build.gradle                             # Build configuration
```

---

## Core Classes

### 1. SMPCombatBalancerMod.java
**Purpose:** Main mod entry point

**Responsibilities:**
- Register event handlers
- Initialize config system
- Set up network packets
- Register capabilities (if needed)

**Key Code:**
```java
@Mod("smpcombatbalancer")
public class SMPCombatBalancerMod {
    public static final String MOD_ID = "smpcombatbalancer";
    public static final Logger LOGGER = LogManager.getLogger();

    public SMPCombatBalancerMod() {
        // Load config
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, SMPConfig.SPEC);
        
        // Register event handlers
        MinecraftForge.EVENT_BUS.register(new TTKEventHandler());
        MinecraftForge.EVENT_BUS.register(new ArmorSystemHandler());
        MinecraftForge.EVENT_BUS.register(new RogueSystemHandler());
        
        // Register packets
        PacketHandler.register();
        
        LOGGER.info("SMP Combat Balancer initialized");
    }
}
```

---

### 2. SMPConfig.java
**Purpose:** Configuration management

**Responsibilities:**
- Define all config options
- Provide getters for config values
- Validate config values
- Support hot-reload (where possible)

**Key Sections:**
```java
public class SMPConfig {
    public static final ForgeConfigSpec SPEC;
    
    // TTK System
    public static final ForgeConfigSpec.BooleanValue TTK_ENABLED;
    public static final ForgeConfigSpec.DoubleValue PVP_DAMAGE_MULT;
    public static final ForgeConfigSpec.DoubleValue COMBAT_REGEN;
    public static final ForgeConfigSpec.DoubleValue OUT_OF_COMBAT_REGEN;
    public static final ForgeConfigSpec.IntValue COMBAT_TIMEOUT;
    
    // Armor System
    public static final ForgeConfigSpec.BooleanValue ARMOR_SYSTEM_ENABLED;
    public static final ForgeConfigSpec.DoubleValue MAGE_SPELL_POWER;
    public static final ForgeConfigSpec.DoubleValue ROGUE_SPELL_POWER;
    public static final ForgeConfigSpec.DoubleValue WARRIOR_SPELL_POWER;
    // ... etc
    
    // Rogue System
    public static final ForgeConfigSpec.BooleanValue ROGUE_SYSTEM_ENABLED;
    public static final ForgeConfigSpec.DoubleValue BACKSTAB_MULTIPLIER;
    public static final ForgeConfigSpec.IntValue BACKSTAB_ANGLE;
    // ... etc
    
    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        
        builder.comment("TTK System Configuration");
        builder.push("ttk_system");
        TTK_ENABLED = builder.define("enabled", true);
        PVP_DAMAGE_MULT = builder.defineInRange("pvp_damage_multiplier", 0.7, 0.1, 1.0);
        // ... build all config options
        
        SPEC = builder.build();
    }
}
```

---

### 3. TTKEventHandler.java (Module 1)
**Purpose:** Damage reduction and regeneration

**Events:**
- `LivingHurtEvent` - Apply damage reduction
- `TickEvent.PlayerTickEvent` - Handle regeneration
- `LivingDamageEvent` - Track combat state

**Key Methods:**
```java
@SubscribeEvent
public void onPlayerHurt(LivingHurtEvent event) {
    // Check if PvP
    // Apply 30% damage reduction
    // Mark both players as in combat
}

@SubscribeEvent
public void onPlayerTick(TickEvent.PlayerTickEvent event) {
    // Check combat state
    // Apply appropriate regen rate
    // Update combat timeout
}
```

**Data Dependencies:**
- `CombatTracker` - Track who's in combat

---

### 4. ArmorSystemHandler.java (Module 2)
**Purpose:** Armor-based spell restrictions and penalties

**Events:**
- `SpellPreCastEvent` (Iron's Spells) - Check spell tier
- `LivingEquipmentChangeEvent` - Update armor cache

**Key Methods:**
```java
@SubscribeEvent
public void onSpellPreCast(SpellPreCastEvent event) {
    // Get player armor tier
    // Get spell tier
    // Check if allowed
    // Apply penalties
}

@SubscribeEvent
public void onArmorChange(LivingEquipmentChangeEvent event) {
    // Clear armor cache for player
    // Recalculate on next spell cast
}
```

**Data Dependencies:**
- `PlayerArmorCache` - Cache armor classifications
- `SpellTierClassifier` - Determine spell tiers
- `ArmorClassifier` - Determine armor tiers

---

### 5. RogueSystemHandler.java (Module 3)
**Purpose:** Backstab, stealth bonuses, fast attacks

**Events:**
- `LivingDamageEvent` - Detect and apply backstab
- `TickEvent.PlayerTickEvent` - Handle stealth bonuses
- `LivingEquipmentChangeEvent` - Apply attack speed modifiers

**Key Methods:**
```java
@SubscribeEvent
public void onPlayerDamage(LivingDamageEvent event) {
    // Check if attacking from behind
    // Check if rogue armor
    // Check backstab cooldown
    // Apply 2x multiplier
    // Send feedback packets
}

@SubscribeEvent
public void onPlayerTick(TickEvent.PlayerTickEvent event) {
    // Check if invisible or sneaking
    // Apply stealth bonuses
    // Track bonus duration
}
```

**Data Dependencies:**
- `BackstabCooldown` - Track cooldowns per pair
- `GeometryUtil` - Calculate angles

---

## Data Classes

### CombatTracker
**Purpose:** Track combat state for each player

**Data:**
```java
public class CombatTracker {
    private static final Map<UUID, CombatState> combatStates = new HashMap<>();
    
    public static class CombatState {
        public boolean inCombat;
        public long lastDamageTime;
        public float regenAmount;
    }
    
    public static void markInCombat(Player player) { }
    public static boolean isInCombat(Player player) { }
    public static void tick() { }
}
```

### BackstabCooldown
**Purpose:** Prevent backstab spam

**Data:**
```java
public class BackstabCooldown {
    // Key: Attacker UUID + Target UUID
    private static final Map<String, Long> cooldowns = new HashMap<>();
    
    public static boolean canBackstab(UUID attacker, UUID target) { }
    public static void setBackstabCooldown(UUID attacker, UUID target) { }
    public static void cleanup() { }
}
```

### PlayerArmorCache
**Purpose:** Cache armor tier calculations

**Data:**
```java
public class PlayerArmorCache {
    private static final Map<UUID, ArmorTier> cache = new HashMap<>();
    
    public enum ArmorTier {
        MAGE(5, 1.0, 1.0),
        ROGUE(3, 0.85, 0.9),
        WARRIOR(2, 0.75, 0.7);
        
        public final int maxSpellTier;
        public final double spellPower;
        public final double castSpeed;
    }
    
    public static ArmorTier get(Player player) { }
    public static void invalidate(UUID player) { }
}
```

---

## Utility Classes

### ArmorClassifier
**Purpose:** Determine player's armor tier

**Logic:**
```java
public static ArmorTier classifyArmor(Player player) {
    int heavyCount = 0;
    int mediumCount = 0;
    
    for (ItemStack armor : player.getArmorSlots()) {
        if (isHeavyArmor(armor)) heavyCount++;
        else if (isMediumArmor(armor)) mediumCount++;
    }
    
    if (heavyCount >= 3) return ArmorTier.WARRIOR;
    if (mediumCount >= 2) return ArmorTier.ROGUE;
    return ArmorTier.MAGE;
}

private static boolean isHeavyArmor(ItemStack armor) {
    // Check for diamond, netherite, dragonsteel
    ArmorMaterial mat = ((ArmorItem)armor.getItem()).getMaterial();
    String matName = mat.getName().toLowerCase();
    return matName.contains("diamond") || 
           matName.contains("netherite") ||
           matName.contains("dragonsteel");
}
```

### SpellTierClassifier
**Purpose:** Determine spell's tier

**Logic:**
```java
public static int getSpellTier(AbstractSpell spell) {
    String spellId = spell.getSpellId();
    int level = spell.getLevel();
    
    // Check config first (custom overrides)
    if (SMPConfig.SPELL_TIERS.containsKey(spellId)) {
        return SMPConfig.SPELL_TIERS.get(spellId);
    }
    
    // Default classification logic
    if (isTier1Spell(spellId, level)) return 1;
    if (isTier2Spell(spellId, level)) return 2;
    if (isTier3Spell(spellId, level)) return 3;
    if (isTier4Spell(spellId, level)) return 4;
    return 5; // Default to full mage
}
```

### GeometryUtil
**Purpose:** Calculate attack angles

**Logic:**
```java
public static boolean isAttackingFromBehind(Entity attacker, LivingEntity target) {
    Vec3 targetLook = target.getLookAngle();
    Vec3 toAttacker = attacker.position()
        .subtract(target.position())
        .normalize();
    
    double dotProduct = targetLook.dot(toAttacker);
    double angle = Math.toDegrees(Math.acos(dotProduct));
    
    // Angle > threshold means behind
    return angle > SMPConfig.BACKSTAB_ANGLE.get();
}
```

---

## Network Packets

### SyncCombatStatePacket
**Purpose:** Sync combat flag to client for HUD

**Data:**
- boolean inCombat
- UUID playerId

**Usage:** Sent when player enters or leaves combat

### BackstabFeedbackPacket
**Purpose:** Show backstab particles and sound

**Data:**
- Vec3 targetPosition
- boolean isAttacker (different effects for attacker vs target)

**Usage:** Sent on successful backstab

---

## Dependencies

### Required Mods (Runtime):
- Minecraft Forge (1.20.1)
- Iron's Spells 'n Spellbooks (1.20.1)
- Epic Fight (1.20.1)

### Build Dependencies:
```gradle
dependencies {
    minecraft 'net.minecraftforge:forge:1.20.1-47.x.x'
    
    // Compile against Iron's Spells
    implementation fg.deobf("curse.maven:irons-spells-n-spellbooks-855414:XXXXX")
    
    // Compile against Epic Fight
    implementation fg.deobf("curse.maven:epic-fight-405076:XXXXX")
}
```

---

## Build Configuration

### build.gradle Key Sections:
```gradle
version = '1.0.0'
group = 'com.yourname.smpcombatbalancer'
archivesBaseName = 'smpcombatbalancer'

minecraft {
    mappings channel: 'official', version: '1.20.1'
    
    runs {
        client {
            workingDirectory project.file('run')
            property 'forge.logging.console.level', 'debug'
            mods {
                smpcombatbalancer {
                    source sourceSets.main
                }
            }
        }
        server {
            workingDirectory project.file('run')
            property 'forge.logging.console.level', 'debug'
            mods {
                smpcombatbalancer {
                    source sourceSets.main
                }
            }
        }
    }
}
```

---

## Initialization Flow

1. **Mod Constructor:**
   - Load config
   - Register event handlers
   - Register network packets

2. **Server Starting:**
   - Initialize data trackers
   - Load any saved data
   - Validate config

3. **Player Join:**
   - Sync config to client (if needed)
   - Initialize player-specific data

4. **Runtime:**
   - Event handlers process game events
   - Data trackers maintain state
   - Packets sync client/server

5. **Server Stopping:**
   - Clean up data structures
   - Save any persistent data

---

**Status:** Architecture Defined
**Next Step:** Review Module 1 implementation (04_MODULE_1_TTK_SYSTEM.md)

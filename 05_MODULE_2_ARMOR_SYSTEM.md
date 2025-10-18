# Module 2: Armor-Based Spell Restriction System

## Purpose
Implement class differentiation through armor-based spell tier restrictions:
- **Mages** (Leather/None/Battlemage Gear): All spells, 100% power/speed
- **Rogues** (Chain/Iron): Tier 1-3 spells, 85% power, 90% speed
- **Warriors** (Diamond/Netherite/Dragonsteel/Heavy Sets): Tier 1-2 spells, 75% power, 70% speed

**Note:** Battlemage-specific armor from mods should be treated as light armor to allow full mage functionality.

---

## Implementation Details

### Class: ArmorSystemHandler.java

**Package:** `com.yourname.smpcombatbalancer.events`

---

### Part 1: Spell Tier Classification

#### Class: SpellTierClassifier.java

**Package:** `com.yourname.smpcombatbalancer.util`

**Logic:**
```java
public class SpellTierClassifier {
    // Cache spell tiers to avoid repeated lookups
    private static final Map<String, Integer> TIER_CACHE = new HashMap<>();
    
    public static int getSpellTier(AbstractSpell spell) {
        String spellId = spell.getSpellId();
        
        // Check cache first
        if (TIER_CACHE.containsKey(spellId)) {
            return TIER_CACHE.get(spellId);
        }
        
        // Check config for custom tier assignments
        if (SMPConfig.CUSTOM_SPELL_TIERS.containsKey(spellId)) {
            int tier = SMPConfig.CUSTOM_SPELL_TIERS.get(spellId);
            TIER_CACHE.put(spellId, tier);
            return tier;
        }
        
        // Default classification
        int tier = classifySpellByDefault(spell);
        TIER_CACHE.put(spellId, tier);
        return tier;
    }
    
    private static int classifySpellByDefault(AbstractSpell spell) {
        String id = spell.getSpellId().toLowerCase();
        int maxLevel = spell.getMaxLevel();
        
        // Tier 1: Basic Utility
        if (id.contains("heal") && maxLevel <= 3) return 1;
        if (id.contains("shield") && maxLevel <= 2) return 1;
        if (id.contains("fortify") && maxLevel <= 2) return 1;
        if (id.contains("light")) return 1;
        
        // Tier 2: Advanced Utility
        if (id.contains("teleport") && maxLevel <= 3) return 2;
        if (id.contains("invisibility") && maxLevel <= 2) return 2;
        if (id.contains("evasion") && maxLevel <= 1) return 2;
        if (id.contains("speed")) return 2;
        
        // Tier 3: Mobility + Light Offense
        if (id.contains("teleport") && maxLevel <= 5) return 3;
        if (id.contains("blood_step") && maxLevel <= 2) return 3;
        if (id.contains("frost_step") && maxLevel <= 2) return 3;
        if (id.contains("thunder_step") && maxLevel <= 2) return 3;
        if (id.contains("magic_missile") && maxLevel <= 3) return 3;
        if (id.contains("firebolt") && maxLevel <= 3) return 3;
        
        // Tier 4: Moderate Offense
        if (id.contains("lightning_lance")) return 4;
        if (id.contains("fireball")) return 4;
        if (id.contains("cone_of_cold")) return 4;
        if (id.contains("ray_of")) return 4;
        
        // Tier 5: Full Mage (default)
        return 5;
    }
    
    public static void clearCache() {
        TIER_CACHE.clear();
    }
}
```

---

### Part 2: Armor Classification

#### Class: ArmorClassifier.java

**Package:** `com.yourname.smpcombatbalancer.util`

**Logic:**
```java
public class ArmorClassifier {
    public enum ArmorTier {
        MAGE(5, 1.0, 1.0),
        ROGUE(3, 0.85, 0.9),
        WARRIOR(2, 0.75, 0.7);
        
        public final int maxSpellTier;
        public final double spellPower;
        public final double castSpeed;
        
        ArmorTier(int maxTier, double power, double speed) {
            this.maxSpellTier = maxTier;
            this.spellPower = power;
            this.castSpeed = speed;
        }
    }
    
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
            // Light armor (leather) or no armor doesn't count
        }
        
        // Classification logic
        if (heavyCount >= 3) return ArmorTier.WARRIOR;
        if (mediumCount >= 2) return ArmorTier.ROGUE;
        return ArmorTier.MAGE;
    }
    
    private static boolean isHeavyArmor(ItemStack armor) {
        if (!(armor.getItem() instanceof ArmorItem armorItem)) return false;
        
        ArmorMaterial material = armorItem.getMaterial();
        String matName = material.getName().toLowerCase();
        
        // Check for heavy armor types
        // Exclude battlemage gear (mage-specific armor)
        if (matName.contains("battlemage") || matName.contains("mage_")) {
            return false; // Not heavy, allow mage casting
        }
        
        return matName.contains("diamond") ||
               matName.contains("netherite") ||
               matName.contains("dragonsteel") ||
               matName.contains("heavy_"); // Generic heavy armor prefix
    }
    
    private static boolean isMediumArmor(ItemStack armor) {
        if (!(armor.getItem() instanceof ArmorItem armorItem)) return false;
        
        ArmorMaterial material = armorItem.getMaterial();
        String matName = material.getName().toLowerCase();
        
        // Check for medium armor types
        return matName.contains("iron") ||
               matName.contains("chain");
    }
}
```

---

### Part 3: Armor Cache

#### Class: PlayerArmorCache.java

**Package:** `com.yourname.smpcombatbalancer.data`

**Logic:**
```java
public class PlayerArmorCache {
    private static final Map<UUID, CachedArmorData> cache = new HashMap<>();
    
    public static class CachedArmorData {
        public ArmorTier tier;
        public long timestamp;
        
        public CachedArmorData(ArmorTier tier) {
            this.tier = tier;
            this.timestamp = System.currentTimeMillis();
        }
        
        public boolean isValid() {
            // Cache valid for 5 seconds
            return (System.currentTimeMillis() - timestamp) < 5000;
        }
    }
    
    public static ArmorTier getTier(Player player) {
        UUID id = player.getUUID();
        CachedArmorData data = cache.get(id);
        
        // Check if cache valid
        if (data != null && data.isValid()) {
            return data.tier;
        }
        
        // Recalculate
        ArmorTier tier = ArmorClassifier.classifyPlayer(player);
        cache.put(id, new CachedArmorData(tier));
        return tier;
    }
    
    public static void invalidate(UUID playerId) {
        cache.remove(playerId);
    }
    
    public static void cleanup() {
        cache.entrySet().removeIf(entry -> !entry.getValue().isValid());
    }
}
```

---

### Part 4: Spell Cast Interception

#### Event: SpellPreCastEvent (Iron's Spells)

**Logic:**
```java
@SubscribeEvent
public void onSpellPreCast(SpellPreCastEvent event) {
    // Step 1: Check if armor system enabled
    if (!SMPConfig.ARMOR_SYSTEM_ENABLED.get()) return;
    
    // Step 2: Check if caster is player
    if (!(event.getEntity() instanceof ServerPlayer player)) return;
    
    // Step 3: Get player's armor tier
    ArmorTier armorTier = PlayerArmorCache.getTier(player);
    
    // Step 4: Get spell tier
    AbstractSpell spell = event.getSpell();
    int spellTier = SpellTierClassifier.getSpellTier(spell);
    
    // Step 5: Check if spell is allowed
    if (spellTier > armorTier.maxSpellTier) {
        // Block the spell
        event.setCanceled(true);
        
        // Send feedback to player
        player.displayClientMessage(
            Component.literal("Your armor is too heavy to cast this spell!")
                .withStyle(ChatFormatting.RED),
            true // actionbar
        );
        
        // Play error sound
        player.level().playSound(null, player.blockPosition(),
            SoundEvents.ANVIL_LAND, SoundSource.PLAYERS,
            0.5f, 2.0f);
        
        // Debug log
        if (SMPConfig.DEBUG_LOGGING.get()) {
            LOGGER.debug("Blocked spell {} for player {} (tier {} > max {})",
                spell.getSpellId(), player.getName().getString(),
                spellTier, armorTier.maxSpellTier);
        }
        
        return;
    }
    
    // Step 6: Apply armor penalties
    applyArmorPenalties(event, armorTier);
}

private void applyArmorPenalties(SpellPreCastEvent event, ArmorTier tier) {
    // Apply cast speed penalty
    int baseCastTime = event.getCastTime();
    double castSpeedMult = tier.castSpeed;
    int newCastTime = (int) (baseCastTime / castSpeedMult);
    event.setCastTime(newCastTime);
    
    // Apply spell power penalty
    double currentPower = event.getSpellPower();
    double newPower = currentPower * tier.spellPower;
    event.setSpellPower(newPower);
    
    // Debug feedback
    if (tier != ArmorTier.MAGE && SMPConfig.DEBUG_LOGGING.get()) {
        LOGGER.debug("Applied armor penalties: cast time {} -> {}, power {} -> {}",
            baseCastTime, newCastTime, currentPower, newPower);
    }
}
```

---

### Part 5: Armor Change Detection

#### Event: LivingEquipmentChangeEvent

**Logic:**
```java
@SubscribeEvent
public void onArmorChange(LivingEquipmentChangeEvent event) {
    // Step 1: Check if entity is player
    if (!(event.getEntity() instanceof ServerPlayer player)) return;
    
    // Step 2: Check if armor slot changed
    EquipmentSlot slot = event.getSlot();
    if (!slot.getType().equals(EquipmentSlot.Type.ARMOR)) return;
    
    // Step 3: Invalidate armor cache
    PlayerArmorCache.invalidate(player.getUUID());
    
    // Step 4: Show feedback if tier changed
    ArmorTier newTier = PlayerArmorCache.getTier(player);
    showTierChangeMessage(player, newTier);
}

private void showTierChangeMessage(ServerPlayer player, ArmorTier newTier) {
    String message = switch (newTier) {
        case MAGE -> "§bMage Mode: §fAll spells available, full power";
        case ROGUE -> "§aRogue Mode: §fTier 1-3 spells, 85% power";
        case WARRIOR -> "§cWarrior Mode: §fTier 1-2 spells only, 75% power";
    };
    
    player.displayClientMessage(
        Component.literal(message),
        true // actionbar
    );
}
```

---

## Configuration

### Config Section:
```toml
[armor_system]
    # Enable armor-based spell restrictions
    enabled = true
    
    # Mage tier (no armor or leather only)
    mage_max_spell_tier = 5
    mage_spell_power_multiplier = 1.0
    mage_cast_speed_multiplier = 1.0
    
    # Rogue tier (chain or iron armor)
    rogue_max_spell_tier = 3
    rogue_spell_power_multiplier = 0.85
    rogue_cast_speed_multiplier = 0.9
    rogue_heavy_armor_threshold = 2  # Pieces needed
    
    # Warrior tier (diamond, netherite, dragonsteel)
    warrior_max_spell_tier = 2
    warrior_spell_power_multiplier = 0.75
    warrior_cast_speed_multiplier = 0.7
    warrior_heavy_armor_threshold = 3  # Pieces needed
    
    # Dragonsteel counts as heavy armor
    dragonsteel_is_heavy = true
    
    # Debug logging
    debug_logging = false

# Custom spell tier assignments
[spell_tiers]
    "irons_spellbooks:heal" = 1
    "irons_spellbooks:shield" = 1
    "irons_spellbooks:fortify" = 1
    "irons_spellbooks:teleport" = 2
    "irons_spellbooks:blood_step" = 3
    "irons_spellbooks:magic_missile" = 3
    "irons_spellbooks:fireball" = 4
    # Add more as needed...
```

---

## Testing

### Test Case 1: Tier Calculation
**Setup:** Player with no armor
**Expected:** MAGE tier (max tier 5)
**Verify:** Cast high-tier spell, should succeed

### Test Case 2: Tier Restriction
**Setup:** Player with full diamond armor
**Expected:** WARRIOR tier (max tier 2)
**Action:** Try to cast Fireball (tier 4)
**Expected:** Blocked with error message

### Test Case 3: Armor Penalties
**Setup:** Player with 2 chain mail pieces
**Expected:** ROGUE tier (85% power, 90% speed)
**Action:** Cast Magic Missile
**Expected:** Reduced damage, slightly slower cast

### Test Case 4: Dragonsteel Detection
**Setup:** Player with dragonsteel armor
**Expected:** WARRIOR tier (counts as heavy)
**Verify:** Can only cast tier 1-2 spells

### Test Case 5: Armor Hot-Swap
**Setup:** Player starts casting spell, removes armor mid-cast
**Expected:** Spell uses armor state at cast START
**Verify:** Spell damage/speed matches starting armor

### Test Case 6: Cache Invalidation
**Setup:** Player changes armor
**Expected:** Cache cleared, new tier calculated
**Verify:** Different armor tier message shown

---

## Performance Considerations

### Optimization 1: Caching
- Cache armor tier for 5 seconds
- Only recalculate on armor change
- Clear cache on equipment change

### Optimization 2: Spell Tier Lookup
- Cache spell tier classifications
- Load from config on startup
- Don't recalculate every cast

### Optimization 3: Material Checking
- Use string contains instead of exact match
- Supports modded armor materials
- Fast comparison

---

## Integration Points

### With Iron's Spells:
- Hook SpellPreCastEvent for restrictions
- Modify spell power and cast time
- Check spell ID and level

### With Epic Fight:
- Armor changes during combat
- Cache invalidation on equipment change

### With Other Mods:
- Support modded armor materials
- Dragonsteel from Ice and Fire
- Any armor with "dragonsteel" in name

---

**Status:** Specification Complete
**Estimated Time:** 6-8 hours
**Next Step:** Review Module 3 (06_MODULE_3_ROGUE_SYSTEM.md)

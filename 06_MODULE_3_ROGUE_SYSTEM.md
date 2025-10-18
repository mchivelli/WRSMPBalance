# Module 3: Rogue Mechanics System

## Purpose
Implement rogue-style combat mechanics:
1. **Backstab:** 2x damage when attacking from behind with light weapons (physical only)
2. **Stealth Bonuses:** +50% speed from spell effects (Invisibility, Evasion, etc.)
3. **Fast Attacks:** +30% attack speed with swords/bows (armor-dependent)

**Key Changes:**
- Backstab is **weapon-based**, not armor-based (non-heavy weapons only)
- Backstab is **blocked** only by Dragonsteel and defined Warrior armor sets
- Stealth bonuses come from **spell effects**, not armor type
- These mechanics work with ANY armor except heavy warrior sets

---

## Implementation Details

### Class: RogueSystemHandler.java

**Package:** `com.yourname.smpcombatbalancer.events`

---

## Feature 1: Backstab System

### Part 1: Angle Detection

#### Class: GeometryUtil.java

**Package:** `com.yourname.smpcombatbalancer.util`

**Logic:**
```java
public class GeometryUtil {
    /**
     * Check if attacker is behind target
     * @param attacker The attacking entity
     * @param target The target being attacked
     * @param angleThreshold Angle in degrees (default 120)
     * @return true if attacker is behind target
     */
    public static boolean isAttackingFromBehind(Entity attacker, LivingEntity target, double angleThreshold) {
        // Get target's look direction (where they're facing)
        Vec3 targetLookVec = target.getLookAngle();
        
        // Get vector from target to attacker
        Vec3 toAttacker = attacker.position()
            .subtract(target.position())
            .normalize();
        
        // Calculate dot product
        // Dot product = 1 when same direction, -1 when opposite, 0 when perpendicular
        double dotProduct = targetLookVec.dot(toAttacker);
        
        // Convert to angle in degrees
        double angleRadians = Math.acos(dotProduct);
        double angleDegrees = Math.toDegrees(angleRadians);
        
        // If angle > threshold, attacker is behind target
        return angleDegrees > angleThreshold;
    }
    
    /**
     * Get angle between target's facing and attacker position
     * Used for debugging
     */
    public static double getAttackAngle(Entity attacker, LivingEntity target) {
        Vec3 targetLookVec = target.getLookAngle();
        Vec3 toAttacker = attacker.position()
            .subtract(target.position())
            .normalize();
        
        double dotProduct = targetLookVec.dot(toAttacker);
        double angleRadians = Math.acos(Math.max(-1.0, Math.min(1.0, dotProduct)));
        return Math.toDegrees(angleRadians);
    }
}
```

---

### Part 2: Backstab Cooldown Tracking

#### Class: BackstabCooldown.java

**Package:** `com.yourname.smpcombatbalancer.data`

**Logic:**
```java
public class BackstabCooldown {
    // Key format: "attackerUUID-targetUUID"
    private static final Map<String, Long> cooldowns = new HashMap<>();
    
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
```

---

### Part 3: Backstab Damage Application

#### Event: LivingDamageEvent

**Logic:**
```java
@SubscribeEvent
public void onLivingDamage(LivingDamageEvent event) {
    // Step 1: Check if rogue system enabled
    if (!SMPConfig.ROGUE_SYSTEM_ENABLED.get()) return;
    
    // Step 2: Check if attacker and target are players
    if (!(event.getEntity() instanceof ServerPlayer target)) return;
    if (!(event.getSource().getEntity() instanceof ServerPlayer attacker)) return;
    
    // Step 3: Check if attacker is wearing heavy warrior armor (BLOCKS backstab)
    if (isWearingWarriorArmor(attacker)) {
        return; // Dragonsteel or warrior set blocks backstab
    }
    
    // Step 4: Check if using light weapon (NOT heavy weapon)
    if (!isLightWeapon(attacker.getMainHandItem())) {
        return; // Heavy weapons can't backstab
    }
    
    // Step 5: Check if physical attack (not spell)
    if (!isPhysicalAttack(event.getSource())) return;
    
    // Step 6: Check backstab cooldown
    if (!BackstabCooldown.canBackstab(attacker.getUUID(), target.getUUID())) {
        return; // Still on cooldown
    }
    
    // Step 7: Check if attacking from behind
    double angleThreshold = SMPConfig.BACKSTAB_ANGLE.get();
    if (!GeometryUtil.isAttackingFromBehind(attacker, target, angleThreshold)) {
        return; // Not from behind
    }
    
    // Step 8: Apply backstab multiplier
    float originalDamage = event.getAmount();
    float multiplier = SMPConfig.BACKSTAB_MULTIPLIER.get().floatValue();
    float newDamage = originalDamage * multiplier;
    event.setAmount(newDamage);
    
    // Step 9: Set cooldown
    int cooldownSeconds = SMPConfig.BACKSTAB_COOLDOWN.get();
    BackstabCooldown.setBackstabCooldown(attacker.getUUID(), target.getUUID(), cooldownSeconds);
    
    // Step 10: Visual and audio feedback
    sendBackstabFeedback(attacker, target);
    
    // Step 11: Debug log
    if (SMPConfig.DEBUG_LOGGING.get()) {
        LOGGER.debug("BACKSTAB: {} attacked {} from behind. Damage: {} -> {}",
            attacker.getName().getString(), target.getName().getString(),
            originalDamage, newDamage);
    }
}

private boolean isWearingWarriorArmor(ServerPlayer player) {
    // Check if wearing Dragonsteel or defined warrior armor sets
    for (ItemStack armor : player.getArmorSlots()) {
        if (armor.isEmpty()) continue;
        if (!(armor.getItem() instanceof ArmorItem armorItem)) continue;
        
        String matName = armorItem.getMaterial().getName().toLowerCase();
        
        // Check for warrior-exclusive armor
        if (matName.contains("dragonsteel") || 
            matName.contains("warrior_") ||
            matName.contains("heavy_")) {
            return true; // Wearing warrior armor, blocks backstab
        }
    }
    return false;
}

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

private boolean isPhysicalAttack(DamageSource source) {
    // Melee attacks
    if (source.is(DamageTypes.PLAYER_ATTACK)) return true;
    
    // Arrow/projectile attacks
    if (source.getDirectEntity() instanceof AbstractArrow) return true;
    
    // Epic Fight attacks
    if (source.getMsgId().contains("epicfight")) return true;
    
    // NOT spell damage
    return !source.getMsgId().contains("magic") && 
           !source.getMsgId().contains("spell");
}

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
    
    // Send packet for additional effects (optional)
    PacketHandler.sendToPlayer(
        new BackstabFeedbackPacket(target.position(), true),
        attacker
    );
}
```

---

## Feature 2: Stealth Bonus System

### Part 1: Stealth State Tracking

#### Class: StealthBonusTracker.java

**Package:** `com.yourname.smpcombatbalancer.data`

**Logic:**
```java
public class StealthBonusTracker {
    private static final Map<UUID, StealthState> states = new HashMap<>();
    
    public static class StealthState {
        public boolean isStealthed;
        public boolean hasDamageBonus;
        public long bonusExpireTime;
        
        public StealthState() {
            this.isStealthed = false;
            this.hasDamageBonus = false;
            this.bonusExpireTime = 0;
        }
    }
    
    public static void enterStealth(UUID playerId) {
        StealthState state = states.computeIfAbsent(playerId, k -> new StealthState());
        state.isStealthed = true;
    }
    
    public static void exitStealth(UUID playerId) {
        StealthState state = states.get(playerId);
        if (state != null && state.isStealthed) {
            state.isStealthed = false;
            
            // Grant damage bonus for next attack
            state.hasDamageBonus = true;
            int bonusDuration = SMPConfig.STEALTH_BONUS_DURATION.get();
            state.bonusExpireTime = System.currentTimeMillis() + (bonusDuration * 1000L);
        }
    }
    
    public static boolean hasDamageBonus(UUID playerId) {
        StealthState state = states.get(playerId);
        if (state == null || !state.hasDamageBonus) return false;
        
        // Check if expired
        if (System.currentTimeMillis() > state.bonusExpireTime) {
            state.hasDamageBonus = false;
            return false;
        }
        
        return true;
    }
    
    public static void consumeDamageBonus(UUID playerId) {
        StealthState state = states.get(playerId);
        if (state != null) {
            state.hasDamageBonus = false;
        }
    }
    
    public static boolean isStealthed(UUID playerId) {
        StealthState state = states.get(playerId);
        return state != null && state.isStealthed;
    }
}
```

---

### Part 2: Stealth Detection and Speed Bonus

#### Event: TickEvent.PlayerTickEvent

**Logic:**
```java
@SubscribeEvent
public void onPlayerTickForStealth(TickEvent.PlayerTickEvent event) {
    if (event.phase != TickEvent.Phase.END) return;
    if (event.player.level().isClientSide) return;
    if (!SMPConfig.ROGUE_SYSTEM_ENABLED.get()) return;
    
    // Only process every 10 ticks (0.5 seconds)
    if (event.player.tickCount % 10 != 0) return;
    
    ServerPlayer player = (ServerPlayer) event.player;
    
    // Check if player is wearing warrior armor (BLOCKS stealth bonuses)
    if (isWearingWarriorArmor(player)) {
        // Remove any existing stealth bonuses
        player.getAttributes()
            .getInstance(Attributes.MOVEMENT_SPEED)
            .removeModifier(STEALTH_SPEED_MODIFIER_UUID);
        return;
    }
    
    // Check if player has stealth spell effects (Invisibility, Evasion, etc.)
    boolean hasStealthEffect = player.hasEffect(MobEffects.INVISIBILITY) ||
                               hasIronsSpellsStealthEffect(player);
    boolean wasStealthed = StealthBonusTracker.isStealthed(player.getUUID());
    
    if (hasStealthEffect && !wasStealthed) {
        // Entering stealth (via spell effect)
        StealthBonusTracker.enterStealth(player.getUUID());
        applyStealthSpeedBonus(player);
        
        player.displayClientMessage(
            Component.literal("Stealth Bonus Active")
                .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC),
            true
        );
        
    } else if (!hasStealthEffect && wasStealthed) {
        // Exiting stealth (spell effect ended)
        StealthBonusTracker.exitStealth(player.getUUID());
        removeStealthSpeedBonus(player);
        
        player.displayClientMessage(
            Component.literal("Next attack deals bonus damage!")
                .withStyle(ChatFormatting.YELLOW),
            true
        );
    }
}

private boolean hasIronsSpellsStealthEffect(ServerPlayer player) {
    // Check for Iron's Spells stealth-related effects
    // Evasion, Invisibility spell, etc.
    MagicData magicData = MagicData.getPlayerMagicData(player);
    if (magicData == null) return false;
    
    // Check if player has active evasion or stealth spell
    // This would need to check Iron's Spells API for active effects
    return false; // Implement based on Iron's Spells API
}

private static final UUID STEALTH_SPEED_MODIFIER_UUID = 
    UUID.fromString("12345678-1234-5678-1234-567812345678");

private void applyStealthSpeedBonus(ServerPlayer player) {
    AttributeInstance speed = player.getAttributes()
        .getInstance(Attributes.MOVEMENT_SPEED);
    
    if (speed != null) {
        // Remove old modifier if exists
        speed.removeModifier(STEALTH_SPEED_MODIFIER_UUID);
        
        // Add new modifier
        double bonus = SMPConfig.STEALTH_SPEED_BONUS.get();
        speed.addTransientModifier(new AttributeModifier(
            STEALTH_SPEED_MODIFIER_UUID,
            "Rogue Stealth Speed",
            bonus,
            AttributeModifier.Operation.MULTIPLY_BASE
        ));
    }
}

private void removeStealthSpeedBonus(ServerPlayer player) {
    AttributeInstance speed = player.getAttributes()
        .getInstance(Attributes.MOVEMENT_SPEED);
    
    if (speed != null) {
        speed.removeModifier(STEALTH_SPEED_MODIFIER_UUID);
    }
}
```

---

### Part 3: Stealth Damage Bonus

#### Event: LivingDamageEvent (additional handler)

**Logic:**
```java
@SubscribeEvent(priority = EventPriority.HIGH)
public void onAttackWithStealthBonus(LivingDamageEvent event) {
    if (!SMPConfig.ROGUE_SYSTEM_ENABLED.get()) return;
    
    // Check if attacker is player with damage bonus
    if (!(event.getSource().getEntity() instanceof ServerPlayer attacker)) return;
    
    // Check if has stealth damage bonus
    if (!StealthBonusTracker.hasDamageBonus(attacker.getUUID())) return;
    
    // Check if rogue
    if (PlayerArmorCache.getTier(attacker) != ArmorTier.ROGUE) return;
    
    // Apply damage bonus
    float originalDamage = event.getAmount();
    float bonus = SMPConfig.STEALTH_DAMAGE_BONUS.get().floatValue();
    float newDamage = originalDamage * (1.0f + bonus);
    event.setAmount(newDamage);
    
    // Consume the bonus
    StealthBonusTracker.consumeDamageBonus(attacker.getUUID());
    
    // Feedback
    attacker.displayClientMessage(
        Component.literal("Stealth Attack! +" + (int)(bonus * 100) + "% damage")
            .withStyle(ChatFormatting.YELLOW),
        true
    );
}
```

---

## Feature 3: Fast Attack Speed

### Event: LivingEquipmentChangeEvent

**Logic:**
```java
private static final UUID ROGUE_ATTACK_SPEED_UUID = 
    UUID.fromString("87654321-4321-8765-4321-876543218765");

@SubscribeEvent
public void onEquipmentChange(LivingEquipmentChangeEvent event) {
    if (!(event.getEntity() instanceof ServerPlayer player)) return;
    if (!SMPConfig.ROGUE_SYSTEM_ENABLED.get()) return;
    
    // Check if main hand weapon changed
    if (event.getSlot() != EquipmentSlot.MAINHAND) {
        // Check if armor changed (affects rogue status)
        if (event.getSlot().getType() == EquipmentSlot.Type.ARMOR) {
            // Reapply attack speed to current weapon
            updateAttackSpeed(player);
        }
        return;
    }
    
    // Main hand weapon changed
    ItemStack oldWeapon = event.getFrom();
    ItemStack newWeapon = event.getTo();
    
    // Remove modifier from old weapon
    removeAttackSpeedModifier(oldWeapon);
    
    // Add modifier to new weapon if rogue
    updateAttackSpeed(player);
}

private void updateAttackSpeed(ServerPlayer player) {
    ArmorTier tier = PlayerArmorCache.getTier(player);
    ItemStack weapon = player.getMainHandItem();
    
    // Remove existing modifier
    removeAttackSpeedModifier(weapon);
    
    // Add if rogue and valid weapon
    if (tier == ArmorTier.ROGUE && isValidWeapon(weapon)) {
        addAttackSpeedModifier(weapon);
    }
}

private boolean isValidWeapon(ItemStack weapon) {
    return weapon.getItem() instanceof SwordItem ||
           weapon.getItem() instanceof BowItem;
}

private void addAttackSpeedModifier(ItemStack weapon) {
    double bonus = SMPConfig.FAST_ATTACK_SPEED_BONUS.get();
    
    AttributeModifier modifier = new AttributeModifier(
        ROGUE_ATTACK_SPEED_UUID,
        "Rogue Fast Attacks",
        bonus,
        AttributeModifier.Operation.MULTIPLY_BASE
    );
    
    weapon.addAttributeModifier(
        Attributes.ATTACK_SPEED,
        modifier,
        EquipmentSlot.MAINHAND
    );
}

private void removeAttackSpeedModifier(ItemStack weapon) {
    if (weapon.isEmpty()) return;
    
    Multimap<Attribute, AttributeModifier> modifiers = 
        weapon.getAttributeModifiers(EquipmentSlot.MAINHAND);
    
    modifiers.removeAll(Attributes.ATTACK_SPEED)
        .removeIf(mod -> mod.getId().equals(ROGUE_ATTACK_SPEED_UUID));
}
```

---

## Configuration

```toml
[rogue_system]
    # Enable rogue mechanics
    enabled = true
    
    # Backstab settings
    backstab_multiplier = 2.0
    backstab_angle_threshold = 120.0  # degrees
    backstab_cooldown_seconds = 3
    
    # Stealth bonus settings
    stealth_speed_bonus = 0.5  # 50% speed increase
    stealth_damage_bonus = 0.5  # 50% damage increase on next attack
    stealth_bonus_duration_seconds = 5
    
    # Fast attack speed
    fast_attack_speed_bonus = 0.3  # 30% attack speed increase
    
    # Debug logging
    debug_logging = false
```

---

## Testing

### Test Case 1: Backstab Detection
**Setup:** Two rogues in arena
**Action:** Rogue A attacks Rogue B from behind
**Expected:** 2x damage + "BACKSTAB!" message + particles

### Test Case 2: Backstab Cooldown
**Setup:** Rogue backstabs target
**Action:** Try to backstab again within 3 seconds
**Expected:** Normal damage (no backstab)

### Test Case 3: Stealth Speed
**Setup:** Rogue goes invisible
**Expected:** +50% movement speed
**Verify:** Character moves noticeably faster

### Test Case 4: Stealth Damage Bonus
**Setup:** Rogue exits stealth
**Action:** Attack within 5 seconds
**Expected:** +50% damage on first attack, then normal

### Test Case 5: Fast Attack Speed
**Setup:** Rogue equips sword
**Expected:** Faster attack animation
**Verify:** Can attack more frequently

---

**Status:** Specification Complete
**Estimated Time:** 4-6 hours
**Next Step:** Review testing plan (07_TESTING_PLAN.md)

# Module 1: TTK (Time-To-Kill) System

## Purpose
Increase fight duration from 5-10 seconds to 30-60 seconds by:
1. Reducing PvP damage by 30% (PRIMARY FEATURE)
2. **OPTIONAL:** Adding combat regeneration (0.5 HP/sec) - May be disabled by default
3. **OPTIONAL:** Adding out-of-combat regeneration (2.0 HP/sec) - May be disabled by default

**Note:** Combat regeneration is LOW PRIORITY and may be removed or disabled. The core TTK increase comes from damage reduction.

---

## Implementation Details

### Class: TTKEventHandler.java

**Package:** `com.yourname.smpcombatbalancer.events`

**Implements:** Event handler for damage and regeneration

---

### Part 1: Damage Reduction

#### Event: LivingHurtEvent
**Priority:** NORMAL
**Cancellable:** No (modify amount)

**Logic:**
```java
@SubscribeEvent
public void onLivingHurt(LivingHurtEvent event) {
    // Step 1: Check if TTK system enabled
    if (!SMPConfig.TTK_ENABLED.get()) return;
    
    // Step 2: Check if both entities are players (PvP)
    if (!(event.getEntity() instanceof Player target)) return;
    if (!(event.getSource().getEntity() instanceof Player attacker)) return;
    
    // Step 3: Apply damage reduction
    float originalDamage = event.getAmount();
    float multiplier = SMPConfig.PVP_DAMAGE_MULT.get().floatValue();
    float newDamage = originalDamage * multiplier;
    
    event.setAmount(newDamage);
    
    // Step 4: Mark both players as in combat
    CombatTracker.markInCombat(attacker);
    CombatTracker.markInCombat(target);
    
    // Step 5: Debug log (optional)
    if (SMPConfig.DEBUG_LOGGING.get()) {
        LOGGER.debug("PvP damage reduced: {} -> {}", originalDamage, newDamage);
    }
}
```

**Edge Cases:**
- Indirect damage (fire, poison): Still counts as PvP if source is player
- Fall damage after knockback: Not PvP, don't reduce
- Environmental damage: Not PvP, don't reduce

**Solution:**
```java
// Check if damage source is player-caused
private boolean isPvPDamage(DamageSource source) {
    // Direct player attack
    if (source.getEntity() instanceof Player) return true;
    
    // Projectile from player
    if (source.getDirectEntity() instanceof AbstractArrow arrow &&
        arrow.getOwner() instanceof Player) return true;
    
    // Spell from player (check Iron's Spells API)
    if (source instanceof MagicDamageSource magicSource &&
        magicSource.getEntity() instanceof Player) return true;
    
    return false;
}
```

---

### Part 2: Combat Tracking

#### Class: CombatTracker.java

**Package:** `com.yourname.smpcombatbalancer.data`

**Data Structure:**
```java
public class CombatTracker {
    private static final Map<UUID, CombatState> states = new HashMap<>();
    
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
    
    // Mark player as in combat
    public static void markInCombat(Player player) {
        UUID id = player.getUUID();
        CombatState state = states.computeIfAbsent(id, k -> new CombatState());
        state.inCombat = true;
        state.lastDamageTime = System.currentTimeMillis();
        
        // Sync to client for HUD
        if (player instanceof ServerPlayer serverPlayer) {
            PacketHandler.sendToPlayer(
                new SyncCombatStatePacket(true),
                serverPlayer
            );
        }
    }
    
    // Check if player is in combat
    public static boolean isInCombat(Player player) {
        CombatState state = states.get(player.getUUID());
        return state != null && state.inCombat;
    }
    
    // Update combat states (called every tick)
    public static void tick() {
        long currentTime = System.currentTimeMillis();
        int timeout = SMPConfig.COMBAT_TIMEOUT.get() * 1000; // Convert to ms
        
        states.entrySet().removeIf(entry -> {
            CombatState state = entry.getValue();
            
            // Check if combat should end
            if (state.inCombat && 
                (currentTime - state.lastDamageTime) > timeout) {
                state.inCombat = false;
                
                // Sync to client
                // Note: Need to get player from UUID
                return false; // Keep entry for now
            }
            
            return false;
        });
    }
    
    // Cleanup old entries (called periodically)
    public static void cleanup() {
        long currentTime = System.currentTimeMillis();
        states.entrySet().removeIf(entry -> 
            (currentTime - entry.getValue().lastDamageTime) > 60000 // 1 min
        );
    }
}
```

---

### Part 3: Regeneration System

#### Event: TickEvent.PlayerTickEvent
**Phase:** END (process after vanilla tick)

**Logic:**
```java
@SubscribeEvent
public void onPlayerTick(TickEvent.PlayerTickEvent event) {
    // Step 1: Check phase and side
    if (event.phase != TickEvent.Phase.END) return;
    if (event.player.level().isClientSide) return;
    
    // Step 2: Check if TTK system enabled
    if (!SMPConfig.TTK_ENABLED.get()) return;
    
    ServerPlayer player = (ServerPlayer) event.player;
    
    // Step 3: Update combat state
    boolean inCombat = CombatTracker.isInCombat(player);
    
    // Step 4: Determine regen rate
    float regenPerSecond;
    if (inCombat) {
        regenPerSecond = SMPConfig.COMBAT_REGEN.get().floatValue();
    } else {
        regenPerSecond = SMPConfig.OUT_OF_COMBAT_REGEN.get().floatValue();
    }
    
    // Step 5: Apply regeneration
    // Convert per-second to per-tick (20 ticks = 1 second)
    float regenThisTick = regenPerSecond / 20.0f;
    
    float currentHealth = player.getHealth();
    float maxHealth = player.getMaxHealth();
    
    if (currentHealth < maxHealth) {
        float newHealth = Math.min(currentHealth + regenThisTick, maxHealth);
        player.setHealth(newHealth);
    }
    
    // Step 6: Visual feedback (every 20 ticks = 1 second)
    if (player.tickCount % 20 == 0 && inCombat) {
        // Spawn healing particles
        ((ServerLevel)player.level()).sendParticles(
            ParticleTypes.HEART,
            player.getX(), player.getY() + 1.0, player.getZ(),
            1, // count
            0.5, 0.5, 0.5, // spread
            0.0 // speed
        );
    }
}
```

**Optimization:**
- Only process every N ticks instead of every tick
- Use accumulator for fractional health

**Improved Version:**
```java
@SubscribeEvent
public void onPlayerTick(TickEvent.PlayerTickEvent event) {
    if (event.phase != TickEvent.Phase.END) return;
    if (event.player.level().isClientSide) return;
    if (!SMPConfig.TTK_ENABLED.get()) return;
    
    // Only process every 10 ticks (0.5 seconds)
    if (event.player.tickCount % 10 != 0) return;
    
    ServerPlayer player = (ServerPlayer) event.player;
    CombatState state = CombatTracker.getState(player);
    
    // Determine regen rate
    float regenPerSecond = state.inCombat ? 
        SMPConfig.COMBAT_REGEN.get().floatValue() : 
        SMPConfig.OUT_OF_COMBAT_REGEN.get().floatValue();
    
    // Accumulate regen (0.5 seconds worth)
    state.regenAccumulator += (regenPerSecond * 0.5f);
    
    // Apply whole HP amounts
    if (state.regenAccumulator >= 1.0f) {
        int wholHP = (int) state.regenAccumulator;
        state.regenAccumulator -= wholHP;
        
        float currentHealth = player.getHealth();
        float maxHealth = player.getMaxHealth();
        if (currentHealth < maxHealth) {
            player.setHealth(Math.min(currentHealth + wholHP, maxHealth));
        }
    }
}
```

---

### Part 4: Combat State Synchronization

#### Packet: SyncCombatStatePacket

**Purpose:** Tell client when player enters/leaves combat

**Data:**
```java
public class SyncCombatStatePacket {
    private final boolean inCombat;
    
    public SyncCombatStatePacket(boolean inCombat) {
        this.inCombat = inCombat;
    }
    
    public SyncCombatStatePacket(FriendlyByteBuf buf) {
        this.inCombat = buf.readBoolean();
    }
    
    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(this.inCombat);
    }
    
    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            // Client-side handler
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {
                // Update client-side combat state
                // Can be used for HUD overlay
                ClientCombatState.setInCombat(this.inCombat);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
```

**Registration:**
```java
public class PacketHandler {
    private static SimpleChannel INSTANCE;
    private static int ID = 0;
    
    public static void register() {
        INSTANCE = NetworkRegistry.newSimpleChannel(
            new ResourceLocation("smpcombatbalancer", "main"),
            () -> "1.0",
            s -> true,
            s -> true
        );
        
        INSTANCE.registerMessage(ID++, 
            SyncCombatStatePacket.class,
            SyncCombatStatePacket::encode,
            SyncCombatStatePacket::new,
            SyncCombatStatePacket::handle
        );
    }
    
    public static void sendToPlayer(Object packet, ServerPlayer player) {
        INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }
}
```

---

## Configuration

### Config Section:
```toml
[ttk_system]
    # Enable TTK damage reduction (CORE FEATURE)
    damage_reduction_enabled = true
    
    # Enable combat regeneration (OPTIONAL - may be disabled by default)
    combat_regen_enabled = false
    
    # PvP damage multiplier (0.7 = 30% reduction)
    pvp_damage_multiplier = 0.7
    
    # Regen rate while in combat (HP per second)
    combat_regen_per_second = 0.5
    
    # Regen rate while out of combat (HP per second)
    out_of_combat_regen_per_second = 2.0
    
    # Time until out of combat (seconds after last damage)
    combat_timeout_seconds = 10
    
    # Debug logging
    debug_logging = false
```

---

## Testing

### Test Case 1: Damage Reduction
**Setup:** Two players in arena
**Action:** Player A attacks Player B with sword (normally 7 damage)
**Expected:** Player B receives 4.9 damage (7 * 0.7)
**Verify:** Check combat log or health bar

### Test Case 2: Combat Flag
**Setup:** Two players in arena
**Action:** Player A attacks Player B
**Expected:** Both players marked "in combat"
**Verify:** Check debug log or HUD indicator

### Test Case 3: Combat Regeneration
**Setup:** Player damaged to 5 HP, in combat
**Action:** Wait 10 seconds without taking damage
**Expected:** Heal 5 HP (0.5 HP/sec * 10 sec)
**Verify:** Check health bar

### Test Case 4: Out of Combat Regen
**Setup:** Player damaged to 10 HP, no combat for 10+ seconds
**Action:** Wait 5 seconds
**Expected:** Heal 10 HP (2.0 HP/sec * 5 sec)
**Verify:** Check health bar

### Test Case 5: Combat Timeout
**Setup:** Player in combat
**Action:** Don't deal or receive damage for 10 seconds
**Expected:** Combat flag clears, regen rate increases
**Verify:** Check debug log

---

## Performance Considerations

### Optimization 1: Tick Rate
- Don't process every tick (20 per second)
- Process every 5-10 ticks (2-4 times per second)
- Use accumulator for fractional values

### Optimization 2: Map Cleanup
- Remove inactive players from CombatTracker
- Run cleanup every 60 seconds
- Clear entries older than 5 minutes

### Optimization 3: Packet Frequency
- Only send packet when combat state CHANGES
- Don't spam packets every tick
- Batch updates if possible

---

## Integration Points

### With Iron's Spells:
- Detect spell damage as PvP
- Mark caster as in combat
- Check if damage source is magical

### With Epic Fight:
- Detect melee damage from Epic Fight attacks
- Mark both players in combat
- Apply reduction to special moves

---

**Status:** Specification Complete
**Estimated Time:** 4-6 hours
**Next Step:** Review Module 2 (05_MODULE_2_ARMOR_SYSTEM.md)

# AI Agent Coding Instructions

## Context
You are implementing a Minecraft Forge mod for version 1.20.1 that balances PvP combat on an SMP server. The mod integrates with Epic Fight and Iron's Spells 'n Spellbooks.

---

## Your Task
Implement the SMP Combat Balancer mod following the specifications in files 00-08. Code all classes, handle all events, and create a working, tested mod.

---

## Critical Requirements

### 1. Code Quality Standards
- **Java 17+** compatible code
- **Forge 1.20.1** conventions
- Proper null checks
- Exception handling
- Clear variable names
- JavaDoc comments for public methods

### 2. Event Handler Priorities
Use these priorities:
- **HIGHEST:** For early interception (armor checks)
- **HIGH:** For stealth damage bonus (before other damage mods)
- **NORMAL:** For most handlers (TTK, combat tracking)
- **LOW:** For cleanup/feedback

### 3. Thread Safety
- All event handlers run on server thread
- Use `ServerPlayer` not `Player` where applicable
- Check `level().isClientSide` before server-only operations

### 4. Performance
- Cache expensive lookups (armor tier, spell tier)
- Process player ticks every 10-20 ticks, not every tick
- Clean up maps periodically
- Use efficient data structures

---

## Implementation Guide

### Module 1: TTK System

**File:** `events/TTKEventHandler.java`

**Key Points:**
1. In `onLivingHurt`:
   - Check both attacker and target are players
   - Detect spell damage using Iron's Spells API
   - Apply multiplier: `event.setAmount(amount * 0.7f)`
   - Call `CombatTracker.markInCombat()` for both

2. In `onPlayerTick`:
   - Only process every 10 ticks
   - Check combat state
   - Apply fractional regen with accumulator
   - Don't exceed max health

3. Iron's Spells Integration:
```java
// Check if damage is from spell
if (event.getSource() instanceof MagicDamageSource) {
    // Is spell damage
}
```

**Data Class:** `data/CombatTracker.java`
- Use `ConcurrentHashMap` for thread safety
- Cleanup old entries every 60 seconds
- Store last damage time as milliseconds

---

### Module 2: Armor System

**File:** `util/ArmorClassifier.java`

**Key Points:**
1. Armor Material Detection:
```java
if (armorItem.getMaterial() == ArmorMaterials.DIAMOND ||
    armorItem.getMaterial() == ArmorMaterials.NETHERITE) {
    // Heavy armor
}

// For dragonsteel (modded):
String matName = armorItem.getMaterial().getName().toLowerCase();
if (matName.contains("dragonsteel")) {
    // Treat as heavy
}
```

2. Armor Counting:
- 3+ heavy pieces = WARRIOR
- 2+ medium pieces = ROGUE
- Else = MAGE

**File:** `util/SpellTierClassifier.java`

**Key Points:**
1. Get spell ID from Iron's Spells:
```java
String spellId = spell.getSpellId(); // Returns ResourceLocation as string
```

2. Check spell level:
```java
int maxLevel = spell.getMaxLevel();
```

3. Classification Logic:
- Use string contains() for flexibility
- Cache results (spell tiers don't change)
- Check config first for custom overrides

**File:** `events/ArmorSystemHandler.java`

**Key Points:**
1. SpellPreCastEvent:
```java
@SubscribeEvent(priority = EventPriority.HIGHEST)
public void onSpellPreCast(SpellPreCastEvent event) {
    // Run early to block before other mods
}
```

2. Modify spell properties:
```java
event.setCastTime(newCastTime);
event.setSpellPower(newPower);
```

3. Cancel spell:
```java
event.setCanceled(true);
```

---

### Module 3: Rogue System

**File:** `util/GeometryUtil.java`

**Key Points:**
1. Angle Calculation:
```java
Vec3 targetLook = target.getLookAngle(); // Where target is facing
Vec3 toAttacker = attacker.position().subtract(target.position()).normalize();
double dot = targetLook.dot(toAttacker);
double angle = Math.toDegrees(Math.acos(dot));
return angle > 120.0; // Behind if > 120 degrees
```

2. Handle edge cases:
- Clamp dot product to [-1, 1] to avoid NaN
- Check distance (must be close enough)

**File:** `events/RogueSystemHandler.java`

**Key Points:**
1. Backstab Detection:
```java
@SubscribeEvent(priority = EventPriority.HIGH)
public void onLivingDamage(LivingDamageEvent event) {
    // High priority to apply before TTK reduction
}
```

2. Physical Damage Check:
```java
// Melee
if (source.is(DamageTypes.PLAYER_ATTACK)) return true;

// Arrow
if (source.getDirectEntity() instanceof AbstractArrow) return true;

// NOT spell
if (source instanceof MagicDamageSource) return false;
```

3. Stealth Speed Modifier:
```java
UUID modifierID = UUID.fromString("...");
AttributeModifier modifier = new AttributeModifier(
    modifierID,
    "Rogue Stealth Speed",
    0.5, // 50% increase
    AttributeModifier.Operation.MULTIPLY_BASE
);
player.getAttribute(Attributes.MOVEMENT_SPEED)
    .addTransientModifier(modifier);
```

---

## Network Packets

**Template:**
```java
public class MyPacket {
    private final boolean data;
    
    public MyPacket(boolean data) {
        this.data = data;
    }
    
    // Decode from buffer
    public MyPacket(FriendlyByteBuf buf) {
        this.data = buf.readBoolean();
    }
    
    // Encode to buffer
    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(this.data);
    }
    
    // Handle on receiving end
    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            // Client or server side logic
        });
        ctx.get().setPacketHandled(true);
    }
}
```

**Registration:**
```java
SimpleChannel channel = NetworkRegistry.newSimpleChannel(
    new ResourceLocation("smpcombatbalancer", "main"),
    () -> "1.0",
    s -> true,
    s -> true
);

int id = 0;
channel.registerMessage(id++, MyPacket.class,
    MyPacket::encode, MyPacket::new, MyPacket::handle);
```

---

## Config File Template

```java
public class SMPConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;
    
    public static final ForgeConfigSpec.BooleanValue TTK_ENABLED;
    public static final ForgeConfigSpec.DoubleValue PVP_DAMAGE_MULT;
    
    static {
        BUILDER.comment("TTK System Configuration");
        BUILDER.push("ttk_system");
        
        TTK_ENABLED = BUILDER
            .comment("Enable TTK system")
            .define("enabled", true);
        
        PVP_DAMAGE_MULT = BUILDER
            .comment("PvP damage multiplier (0.7 = 30% reduction)")
            .defineInRange("pvp_damage_multiplier", 0.7, 0.1, 1.0);
        
        BUILDER.pop();
        
        SPEC = BUILDER.build();
    }
}
```

---

## Common Pitfalls to Avoid

### 1. Client/Server Desync
**Problem:** Running client code on server
**Solution:**
```java
if (player.level().isClientSide) return; // Skip on client
```

### 2. Null Pointer Exceptions
**Problem:** Assuming objects exist
**Solution:**
```java
if (event.getSource().getEntity() instanceof Player player) {
    // Safe to use player
}
```

### 3. Infinite Loops
**Problem:** Event triggers itself
**Solution:**
```java
@SubscribeEvent
public void onDamage(LivingDamageEvent event) {
    // Don't call entity.hurt() here!
}
```

### 4. Memory Leaks
**Problem:** Never cleaning up maps
**Solution:**
```java
// Run cleanup every minute
if (tickCount % 1200 == 0) {
    BackstabCooldown.cleanup();
}
```

---

## Testing Instructions

After implementing each module:

1. **Compile:**
```bash
./gradlew build
```

2. **Run Test Client:**
```bash
./gradlew runClient
```

3. **Check Logs:**
Look for mod initialization and no errors

4. **Test in Creative:**
- Spawn test mobs
- Test each feature
- Verify config changes work

5. **Test in Multiplayer:**
- Run dedicated server
- Two players test PvP
- Measure fight duration
- Check TPS

---

## Debug Logging

Add debug logs:
```java
if (SMPConfig.DEBUG_LOGGING.get()) {
    LOGGER.debug("Feature X triggered: value = {}", value);
}
```

Enable in config:
```toml
[ttk_system]
    debug_logging = true
```

---

## Build & Deployment

### Build Command:
```bash
./gradlew build
```

### Output Location:
```
build/libs/smpcombatbalancer-1.0.0.jar
```

### Installation:
1. Copy JAR to server `mods/` folder
2. Copy config to `config/` folder
3. Restart server
4. Verify mod loaded in logs

---

## Required Imports

### Common Forge:
```java
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
```

### Minecraft:
```java
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.core.particles.ParticleTypes;
```

### Iron's Spells:
```java
import io.redspace.ironsspellbooks.api.events.SpellPreCastEvent;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.damage.MagicDamageSource;
```

---

## Success Criteria

Your implementation is complete when:

1. ✅ Mod compiles without errors
2. ✅ All three modules functional
3. ✅ Config file generates correctly
4. ✅ No console errors on startup
5. ✅ Unit tests pass (from 07_TESTING_PLAN.md)
6. ✅ Server TPS > 18 during combat
7. ✅ Fight duration 30-60 seconds
8. ✅ All classes have proper documentation

---

## File Checklist

Create these files in order:

### Core:
- [ ] SMPCombatBalancerMod.java
- [ ] config/SMPConfig.java

### Data:
- [ ] data/CombatTracker.java
- [ ] data/PlayerArmorCache.java
- [ ] data/BackstabCooldown.java
- [ ] data/StealthBonusTracker.java

### Util:
- [ ] util/ArmorClassifier.java
- [ ] util/SpellTierClassifier.java
- [ ] util/GeometryUtil.java
- [ ] util/MessageUtil.java

### Events:
- [ ] events/TTKEventHandler.java
- [ ] events/ArmorSystemHandler.java
- [ ] events/RogueSystemHandler.java

### Network:
- [ ] network/PacketHandler.java
- [ ] network/SyncCombatStatePacket.java
- [ ] network/BackstabFeedbackPacket.java

### Resources:
- [ ] META-INF/mods.toml
- [ ] smpcombatbalancer.toml (default config)

---

**Status:** AI Agent Instructions Complete
**Ready:** For AI agent to begin implementation

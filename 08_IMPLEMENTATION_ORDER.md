# Implementation Order

## Build Sequence

Follow this order to avoid dependency issues and enable incremental testing.

---

## Phase 1: Project Setup (1-2 hours)

### Step 1.1: Initialize Forge Project
- Download Forge MDK 1.20.1
- Extract to project folder
- Run `gradlew eclipse` or `gradlew genIntellijRuns`
- Verify vanilla mod compiles

### Step 1.2: Add Dependencies
Edit `build.gradle`:
```gradle
dependencies {
    minecraft 'net.minecraftforge:forge:1.20.1-47.2.0'
    
    // Iron's Spells n Spellbooks
    implementation fg.deobf("curse.maven:irons-spells-n-spellbooks-855414:FILEID")
    
    // Epic Fight
    implementation fg.deobf("curse.maven:epic-fight-405076:FILEID")
}
```

### Step 1.3: Create Package Structure
```
src/main/java/com/yourname/smpcombatbalancer/
├── SMPCombatBalancerMod.java
├── config/
├── events/
├── data/
├── util/
└── network/
```

### Step 1.4: Create Main Mod Class
- Basic `@Mod` annotation
- Config registration
- Event bus registration
- Test compilation

---

## Phase 2: Configuration System (2-3 hours)

### Step 2.1: Create Config File
File: `config/SMPConfig.java`
- Define all config options
- Set default values
- Add comments
- Build spec

### Step 2.2: Test Config
- Run mod
- Check config file generated
- Modify values
- Verify reload

---

## Phase 3: Module 1 - TTK System (4-6 hours)

### Step 3.1: Combat Tracker
File: `data/CombatTracker.java`
- Create CombatState class
- Implement tracking methods
- Add tick update
- Test state management

### Step 3.2: Damage Reduction
File: `events/TTKEventHandler.java`
- Subscribe to LivingHurtEvent
- Check if PvP
- Apply 30% reduction
- Mark players in combat
- Test damage values

### Step 3.3: Regeneration
Same file: `events/TTKEventHandler.java`
- Subscribe to PlayerTickEvent
- Check combat state
- Apply regen based on state
- Test regen rates

### Step 3.4: Network Sync
Files:
- `network/PacketHandler.java`
- `network/SyncCombatStatePacket.java`

- Register packet
- Send on combat state change
- Client handler
- Test sync

### Step 3.5: Test Module 1
- Run unit tests (TTK-1 through TTK-5)
- Verify fight duration increases
- Check regen works
- Fix bugs

---

## Phase 4: Module 2 - Armor System (6-8 hours)

### Step 4.1: Armor Classifier
File: `util/ArmorClassifier.java`
- Define ArmorTier enum
- Implement classifyPlayer
- Check heavy/medium/light armor
- Handle dragonsteel
- Test classification

### Step 4.2: Spell Tier Classifier
File: `util/SpellTierClassifier.java`
- Create tier cache
- Implement getSpellTier
- Default classification logic
- Config override support
- Test tier assignment

### Step 4.3: Armor Cache
File: `data/PlayerArmorCache.java`
- Cache structure
- Get/invalidate methods
- Timeout logic
- Test caching

### Step 4.4: Spell Interception
File: `events/ArmorSystemHandler.java`
- Subscribe to SpellPreCastEvent
- Get player armor tier
- Get spell tier
- Check if allowed
- Apply penalties
- Test restrictions

### Step 4.5: Armor Change Detection
Same file: `events/ArmorSystemHandler.java`
- Subscribe to LivingEquipmentChangeEvent
- Invalidate cache
- Show tier change message
- Test equipment changes

### Step 4.6: Test Module 2
- Run unit tests (ARM-1 through ARM-5)
- Test all three tiers
- Verify restrictions work
- Check penalties apply
- Fix bugs

---

## Phase 5: Module 3 - Rogue System (4-6 hours)

### Step 5.1: Geometry Util
File: `util/GeometryUtil.java`
- Implement isAttackingFromBehind
- Angle calculation
- Test with various positions

### Step 5.2: Backstab Cooldown Tracker
File: `data/BackstabCooldown.java`
- Cooldown map
- Can/set backstab methods
- Cleanup
- Test cooldown logic

### Step 5.3: Backstab Damage
File: `events/RogueSystemHandler.java`
- Subscribe to LivingDamageEvent
- Check conditions (rogue, physical, behind)
- Apply 2x multiplier
- Set cooldown
- Send feedback
- Test backstab

### Step 5.4: Stealth Tracker
File: `data/StealthBonusTracker.java`
- StealthState class
- Enter/exit stealth
- Damage bonus tracking
- Test state management

### Step 5.5: Stealth Speed Bonus
Same file: `events/RogueSystemHandler.java`
- Subscribe to PlayerTickEvent
- Detect stealth (invisible/sneak)
- Apply speed modifier
- Remove on exit
- Test speed change

### Step 5.6: Stealth Damage Bonus
Same file: `events/RogueSystemHandler.java`
- Check for damage bonus
- Apply on attack
- Consume bonus
- Test bonus application

### Step 5.7: Fast Attack Speed
Same file: `events/RogueSystemHandler.java`
- Subscribe to LivingEquipmentChangeEvent
- Check if rogue + valid weapon
- Add/remove attack speed modifier
- Test attack speed

### Step 5.8: Test Module 3
- Run unit tests (ROG-1 through ROG-6)
- Test backstab mechanics
- Verify stealth bonuses
- Check attack speed
- Fix bugs

---

## Phase 6: Integration (2-3 hours)

### Step 6.1: Cross-Module Testing
- Run integration tests (INT-1 through INT-3)
- Test TTK + Armor
- Test TTK + Rogue
- Test all systems together
- Fix conflicts

### Step 6.2: Config Integration
- Verify all configs work
- Test hot-reload
- Check default values
- Document all options

---

## Phase 7: Polish & Optimization (2-3 hours)

### Step 7.1: Performance Optimization
- Profile event handlers
- Optimize hot paths
- Add caching where needed
- Run performance tests

### Step 7.2: User Feedback
- Clear error messages
- Visual feedback polish
- Sound effects
- Particle effects

### Step 7.3: Documentation
- In-code comments
- Config file comments
- README for players
- Installation guide

---

## Phase 8: Final Testing (2-3 hours)

### Step 8.1: Full Test Suite
- Run all unit tests
- Run all integration tests
- Run performance tests
- Fix any remaining bugs

### Step 8.2: Player Alpha Test
- Deploy to test server
- 5 players test for 2 hours
- Collect feedback
- Make adjustments

---

## Development Timeline

**Estimated Total:** 22-31 hours (3-4 days full-time)

**Day 1:** (8 hours)
- Project setup
- Config system
- Start Module 1

**Day 2:** (8 hours)
- Finish Module 1
- Test Module 1
- Start Module 2

**Day 3:** (8 hours)
- Finish Module 2
- Test Module 2
- Start Module 3

**Day 4:** (6-7 hours)
- Finish Module 3
- Integration
- Polish
- Final testing

---

## Build Commands

### Compile & Run
```bash
# Build mod
./gradlew build

# Run client (for testing)
./gradlew runClient

# Run server (for dedicated testing)
./gradlew runServer

# Clean build
./gradlew clean build
```

### Output
Built JAR: `build/libs/smpcombatbalancer-1.0.0.jar`

---

## Deployment Checklist

- [ ] All tests passing
- [ ] Config file validated
- [ ] No console errors
- [ ] Performance acceptable (TPS > 18)
- [ ] Compatible with Epic Fight
- [ ] Compatible with Iron's Spells
- [ ] README written
- [ ] Installation guide ready
- [ ] Backup configs provided

---

**Status:** Implementation Order Complete
**Next Step:** AI Agent Instructions (09_AI_AGENT_INSTRUCTIONS.md)

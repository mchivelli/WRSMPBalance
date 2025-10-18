# Requirements Specification

## 1. Functional Requirements

### FR1: Global Damage Reduction System
**Priority:** CRITICAL
**User Story:** As a player, I want PvP fights to last longer so I have time to react and use skill.

**Requirements:**
- FR1.1: Reduce ALL player-vs-player damage by 30%
- FR1.2: Apply to melee, ranged, spell, and environmental damage
- FR1.3: Do NOT affect PvE damage (mobs vs players)
- FR1.4: Apply reduction AFTER all other damage calculations
- FR1.5: Should be configurable (allow server admin to adjust percentage)

**Acceptance Criteria:**
- Player deals 10 damage to player -> Target receives 7 damage (in PvP)
- Spell deals 15 damage to player -> Target receives 10.5 damage (in PvP)
- Mob deals 10 damage to player -> Player receives 10 damage (unchanged)

---

### FR2: Combat Regeneration System
**Priority:** LOW (OPTIONAL - May be disabled by default)
**User Story:** As a player, I want to regenerate health during extended fights so engagements feel dynamic.

**Requirements:**
- FR2.1: Players regenerate 0.5 HP per second while in combat
- FR2.2: Players regenerate 2.0 HP per second when out of combat (5s after last damage)
- FR2.3: In combat = dealt or received damage in last 10 seconds
- FR2.4: Visual indicator shows combat status (HUD or particles)
- FR2.5: Should be configurable (combat duration, regen rates)

**Acceptance Criteria:**
- Player gets hit -> Combat flag set for 10 seconds
- During combat -> 0.5 HP per second regen (10 HP over 20 seconds)
- After 10s no damage -> Out of combat -> 2.0 HP per second regen
- Visual feedback appears when entering or leaving combat

---

### FR3: Armor-Based Spell Tier Restrictions
**Priority:** CRITICAL
**User Story:** As a warrior or rogue, I want to use utility spells but not have full mage power.

**Spell Tier Classifications:**
- **Tier 1:** Heal 1-3, Shield 1-2, Fortify 1-2, Light
- **Tier 2:** Teleport 1-3, Invisibility 1-2, Evasion 1, Speed
- **Tier 3:** Teleport 4-5, Blood Step 1-2, Frost Step 1-2, Thunder Step 1-2, Magic Missile 1-3, Firebolt 1-3
- **Tier 4:** Lightning Lance, Fireball, Cone of Cold, most damage spells
- **Tier 5:** All spells at max level

**Armor Classifications:**
| Armor Type | Max Tier | Spell Power | Cast Speed | Category |
|------------|----------|-------------|------------|----------|
| None, Leather, or Battlemage Gear | 5 | 100% | 100% | Mage |
| Chain or Iron (Medium Armor) | 3 | 85% | 90% | Rogue |
| Dragonsteel or Defined Warrior Sets | 2 | 75% | 70% | Warrior |

**Note:** Battlemage-specific armor (modded sets designed for mages) should be treated as light armor to allow full mage functionality.

**Requirements:**
- FR3.1: Classify all spells into 5 tiers
- FR3.2: Calculate player's max allowed tier based on armor
- FR3.3: Block spell casting if spell tier exceeds max allowed tier
- FR3.4: Apply cast speed and damage penalties based on armor weight
- FR3.5: Dragonsteel armor counts as heavy (warrior tier)
- FR3.6: Check armor on spell cast attempt
- FR3.7: Count armor pieces: 3+ heavy = warrior, 2+ medium = rogue, else mage
- FR3.8: Display error message if spell tier too high
- FR3.9: Apply penalties in real-time
- FR3.10: Should be configurable

**Acceptance Criteria:**
- Player in full diamond casts Heal -> Success (Tier 1)
- Player in full diamond casts Teleport level 5 -> Blocked (Tier 3)
- Player in chain mail casts Magic Missile -> Success (Tier 3)
- Player in chain mail deals 85% spell damage
- Player in leather casts any spell -> Success (Tier 5)
- Error messages are clear and helpful

---

### FR4: Backstab System (Rogue)
**Priority:** HIGH
**User Story:** As a rogue, I want to deal bonus damage when attacking from behind.

**Requirements:**
- FR4.1: Detect when attacker is behind target (120 degrees or more behind facing)
- FR4.2: Apply 2x damage multiplier for backstab
- FR4.3: Only apply to physical attacks (melee, arrows), NOT spells
- FR4.4: Only apply when using non-heavy melee weapons (swords, daggers, NOT heavy weapons)
- FR4.5: Blocked when wearing Dragonsteel or defined Warrior armor sets
- FR4.6: Allowed with ANY other armor (leather, chain, iron, battlemage gear, etc.)
- FR4.7: Visual feedback for attacker (particles, sound, chat message)
- FR4.8: Visual feedback for target (different particles)
- FR4.9: Should be configurable (backstab multiplier, angle threshold, excluded armor sets)
- FR4.10: Cooldown: Can only backstab same target once per 3 seconds

**Acceptance Criteria:**
- Rogue attacks warrior from behind -> 2x damage + BACKSTAB message
- Rogue attacks warrior from front -> Normal damage
- Warrior attacks from behind -> Normal damage (not rogue armor)
- Spell attack from behind -> Normal damage (not physical)
- Critical hit particles appear on successful backstab
- 3 second cooldown prevents spam

---

### FR5: Stealth Bonus System (Rogue)
**Priority:** MEDIUM
**User Story:** As a rogue, I want bonuses while sneaking or invisible.

**Requirements:**
- FR5.1: Bonuses granted through allowed spell effects (Invisibility, Evasion, etc.)
- FR5.2: Speed Bonus: +50% movement speed (from spell effects)
- FR5.3: Next Attack Bonus: Next attack deals +50% damage (from spell effects)
- FR5.4: Duration: 5 seconds after spell effect ends
- FR5.5: Blocked when wearing Dragonsteel or defined Warrior armor sets
- FR5.6: Visual indicator (subtle particles)
- FR5.7: Should be configurable

**Note:** Stealth bonuses are tied to spell effects, not armor type. Players in any armor can get these bonuses IF they can cast the required spells AND are not wearing heavy warrior sets.

**Acceptance Criteria:**
- Rogue goes invisible -> Speed increases by 50%
- Rogue sneaks -> Speed increases by 50%
- Rogue leaves stealth -> 5 second damage bonus buff
- Next attack deals 1.5x damage
- Buff disappears after one attack or 5 seconds

---

### FR6: Fast Attack Speed (Rogue)
**Priority:** MEDIUM
**User Story:** As a rogue, I want to attack faster with swords and bows.

**Requirements:**
- FR6.1: Add 30% attack speed to swords and bows
- FR6.2: Only when wearing rogue armor
- FR6.3: Apply as attribute modifier
- FR6.4: Update when armor changes
- FR6.5: Should be configurable

**Acceptance Criteria:**
- Rogue equips sword -> Attack speed increases
- Rogue switches to heavy armor -> Attack speed bonus removed
- Works with all sword types and bow types
- No conflicts with Epic Fight

---

## 2. Non-Functional Requirements

### NFR1: Performance
- NFR1.1: No server TPS drop below 18 TPS
- NFR1.2: Event handlers must execute in under 1ms
- NFR1.3: No memory leaks from tracking data
- NFR1.4: Efficient armor checking (cache results)

### NFR2: Compatibility
- NFR2.1: Compatible with Epic Fight latest version
- NFR2.2: Compatible with Iron's Spells n Spellbooks latest
- NFR2.3: No conflicts with other combat mods
- NFR2.4: Works on dedicated servers

### NFR3: Configuration
- NFR3.1: All numerical values configurable via TOML
- NFR3.2: Server restart NOT required for most changes
- NFR3.3: Clear config comments explaining each option
- NFR3.4: Validation for config values

### NFR4: User Experience
- NFR4.1: Clear error messages (not technical jargon)
- NFR4.2: Visual feedback for all major features
- NFR4.3: No screen clutter
- NFR4.4: Feedback messages dismissible

---

## 3. Technical Requirements

### TR1: Events to Hook
- LivingHurtEvent (damage calculation)
- LivingDamageEvent (backstab detection)
- LivingAttackEvent (attack detection)
- SpellPreCastEvent (Iron's Spells - armor check)
- SpellOnCastEvent (Iron's Spells - tracking)
- TickEvent.PlayerTickEvent (regen, combat tracking)
- LivingEquipmentChangeEvent (armor updates)

### TR2: Data Persistence
- Combat state (in combat flag, last damage time)
- Backstab cooldowns (per player pair)
- Stealth bonus state (damage boost active)

### TR3: Network Synchronization
- Combat state -> Client (for HUD)
- Backstab feedback -> Client (particles, sound)
- Config values -> Client (optional display)

---

## 4. Config File Requirements

### Config Structure
```toml
[ttk_system]
    enabled = true
    pvp_damage_multiplier = 0.7  # 30% reduction
    combat_regen_per_second = 0.5
    out_of_combat_regen_per_second = 2.0
    combat_timeout_seconds = 10

[armor_system]
    enabled = true
    mage_spell_power = 1.0
    mage_cast_speed = 1.0
    rogue_spell_power = 0.85
    rogue_cast_speed = 0.9
    warrior_spell_power = 0.75
    warrior_cast_speed = 0.7
    dragonsteel_is_heavy = true

[rogue_system]
    enabled = true
    backstab_multiplier = 2.0
    backstab_angle_threshold = 120  # degrees
    backstab_cooldown_seconds = 3
    stealth_speed_bonus = 0.5  # 50% increase
    stealth_damage_bonus = 0.5  # 50% increase
    stealth_bonus_duration_seconds = 5
    fast_attack_speed_bonus = 0.3  # 30% increase

[spell_tiers]
    # Map spell IDs to tiers
    "irons_spellbooks:heal" = 1
    "irons_spellbooks:shield" = 1
    "irons_spellbooks:teleport" = 2
    "irons_spellbooks:magic_missile" = 3
    "irons_spellbooks:fireball" = 4
    # etc...
```

---

## 5. Testing Requirements

### Test Cases
- TC1: PvP damage reduction works correctly
- TC2: PvE damage unchanged
- TC3: Combat regen activates and deactivates
- TC4: Armor restrictions block correct spells
- TC5: Armor penalties apply correctly
- TC6: Backstab 2x damage from behind only
- TC7: Backstab cooldown prevents spam
- TC8: Stealth bonuses apply and expire
- TC9: Fast attack speed for rogues
- TC10: Dragonsteel counts as heavy armor
- TC11: Config changes take effect
- TC12: No performance degradation

### Performance Benchmarks
- Server TPS: Must stay above 18
- Event handler time: Under 1ms average
- Memory usage: No leaks over 1 hour test
- Packet size: Minimal network overhead

---

## 6. Known Edge Cases

### EC1: Armor Hot-Swapping
**Scenario:** Player casts spell, swaps armor mid-cast
**Expected:** Spell uses armor state at cast START time
**Implementation:** Capture armor state on SpellPreCast

### EC2: Backstab While Target Turning
**Scenario:** Target turns during attack animation
**Expected:** Use target facing at damage application time
**Implementation:** Check angle on LivingDamageEvent

### EC3: Regen During Teleport
**Scenario:** Player teleports while regenerating
**Expected:** Regen continues, combat flag persists
**Implementation:** Track combat flag server-side, persist through teleport

### EC4: Multiple Rogue Attackers
**Scenario:** Two rogues backstab same target simultaneously
**Expected:** Both get 2x damage
**Implementation:** Backstab cooldown is per attacker-target pair

### EC5: Dragonsteel Detection
**Scenario:** Player wears dragonsteel armor from modded mod
**Expected:** Correctly identify as heavy armor
**Implementation:** Check armor material name contains "dragonsteel"

---

**Status:** Requirements Complete
**Next Step:** Review config changes (02_CONFIG_CHANGES.md)

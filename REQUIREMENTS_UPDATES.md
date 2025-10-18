# Requirements Updates - Based on User Feedback

## Date: October 18, 2025

This document summarizes the key changes made to the requirements based on user feedback.

---

## ✅ Changes Implemented

### 1. Combat Regeneration - Now LOW PRIORITY / OPTIONAL

**Original:** Combat regen was a core feature (HIGH priority)
**Updated:** Combat regen is now LOW priority and may be DISABLED by default

**Reasoning:** User wants to focus on damage reduction as the primary TTK increase mechanism. Regen adds complexity and may be unnecessary.

**Impact:**
- Config will have `combat_regen_enabled = false` by default
- Core TTK increase comes from 30% damage reduction only
- Regen can be enabled later if needed

**Files Updated:**
- `01_REQUIREMENTS_SPEC.md` - FR2 priority changed to LOW
- `04_MODULE_1_TTK_SYSTEM.md` - Marked as optional feature

---

### 2. Mage Armor Flexibility - Battlemage Gear Allowed

**Original:** Only leather or no armor for full mage power
**Updated:** Leather, no armor, OR battlemage-specific gear for full mage power

**Reasoning:** Mages should be able to use their corresponding battlemage gear without being limited. Many mods add mage-specific armor sets that should work.

**Impact:**
- Battlemage armor (identified by name) treated as light armor
- Mages can wear protective gear designed for them
- No spell restrictions for battlemage sets

**Implementation:**
```java
// In armor classifier
if (matName.contains("battlemage") || matName.contains("mage_")) {
    return false; // Not heavy, allow full mage casting
}
```

**Files Updated:**
- `01_REQUIREMENTS_SPEC.md` - Armor classification table updated
- `05_MODULE_2_ARMOR_SYSTEM.md` - isHeavyArmor() logic updated

---

### 3. Backstab System - Weapon-Based, Not Armor-Based

**Original:** Only players in rogue armor (chain/iron) can backstab
**Updated:** ANY player with light weapons can backstab, EXCEPT those in warrior armor

**Reasoning:** Backstab should be about weapon choice and positioning, not armor type. More flexible and realistic.

**New Logic:**
- ✅ **Weapon Check:** Must use light weapon (swords, daggers, bows, NOT heavy weapons)
- ✅ **Armor Check:** Blocked ONLY by Dragonsteel or defined Warrior armor sets
- ✅ **Allowed With:** Leather, chain, iron, battlemage gear, diamond (if not warrior set), etc.

**Impact:**
- Mages can backstab with daggers
- Warriors in dragonsteel can't backstab
- Anyone with light weapon + non-warrior armor can backstab

**Implementation:**
```java
// Check 1: Is wearing warrior armor? (blocks backstab)
if (isWearingWarriorArmor(attacker)) return;

// Check 2: Is using light weapon? (required)
if (!isLightWeapon(weapon)) return;

// If both pass, backstab is allowed
```

**Files Updated:**
- `01_REQUIREMENTS_SPEC.md` - FR4.4, FR4.5, FR4.6 updated
- `06_MODULE_3_ROGUE_SYSTEM.md` - Complete backstab logic rewritten

---

### 4. Stealth Bonuses - From Spell Effects, Not Sneaking

**Original:** Stealth bonuses from being invisible or sneaking
**Updated:** Stealth bonuses from spell effects (Invisibility, Evasion, etc.)

**Reasoning:** As a rogue, these bonuses come from allowed spells, not just crouching. More tied to magic system than physical stealth.

**New Logic:**
- ✅ Check for Invisibility potion effect
- ✅ Check for Iron's Spells stealth effects (Evasion, Invisibility spell)
- ✅ Blocked by Dragonsteel or Warrior armor sets
- ✅ Works with ANY other armor if you can cast the spells

**Impact:**
- Tied to spell casting system
- Mages with invisibility get bonuses (if not in warrior armor)
- Pure sneaking doesn't grant bonuses
- More consistent with spell tier system

**Files Updated:**
- `01_REQUIREMENTS_SPEC.md` - FR5 requirements completely rewritten
- `06_MODULE_3_ROGUE_SYSTEM.md` - Detection logic updated

---

## 📊 Summary of Philosophy Changes

### Before:
- Rigid class system tied to armor
- Rogue mechanics only for chain/iron wearers
- Combat regen as core feature
- Mages limited to leather only

### After:
- Flexible system based on armor + weapon + spells
- Rogue mechanics available to anyone with right equipment
- Combat regen optional (damage reduction is core)
- Mages can use battlemage gear

### Key Principle:
**"Block specific combinations (warrior armor), not entire playstyles"**

---

## 🎯 Updated Class Definitions

### Mage
- **Armor:** Leather, none, or battlemage gear
- **Can:** Cast all spells, backstab with daggers, get stealth bonuses
- **Can't:** Wear warrior armor (dragonsteel, heavy sets)

### Rogue (Hybrid Build)
- **Armor:** Chain, iron, leather, battlemage - anything except warrior sets
- **Can:** Cast Tier 1-3 spells, backstab, get stealth bonuses from spells
- **Can't:** Wear warrior armor, cast high-tier spells without light armor

### Warrior
- **Armor:** Dragonsteel, defined warrior sets
- **Can:** Cast Tier 1-2 spells (basic utility), tank damage
- **Can't:** Backstab, get stealth bonuses, cast high-tier spells

### Battle Mage (New Possibility)
- **Armor:** Battlemage gear (medium-heavy protection, mage classification)
- **Can:** Cast all spells, backstab, moderate defense
- **Trade-off:** Less defense than warrior, but full spell access

---

## 🔧 Config Changes Needed

### New Config Options:

```toml
[ttk_system]
    # Separate enable for damage reduction vs regen
    damage_reduction_enabled = true
    combat_regen_enabled = false  # DISABLED by default

[armor_system]
    # List of armor materials treated as light for mages
    mage_allowed_materials = ["leather", "battlemage", "mage_", "cloth"]
    
    # List of armor materials that block backstab/stealth
    warrior_exclusive_materials = ["dragonsteel", "warrior_", "heavy_"]

[rogue_system]
    # Enable backstab
    backstab_enabled = true
    
    # List of weapon types that can backstab
    light_weapons = ["sword", "dagger", "knife"]
    
    # List of weapon types that CANNOT backstab
    heavy_weapons = ["axe", "greatsword", "heavy_"]
```

---

## ✅ Testing Impact

### New Test Cases Needed:

**TC13:** Mage in battlemage gear can cast all spells
**TC14:** Player with diamond armor (not warrior set) can backstab
**TC15:** Player with dragonsteel armor cannot backstab
**TC16:** Stealth bonuses from Invisibility spell effect
**TC17:** Stealth bonuses blocked by warrior armor
**TC18:** Heavy weapon cannot backstab
**TC19:** Combat regen disabled by default

---

## 📝 Documentation Updates Needed

### For AI Agent:
- Update `09_AI_AGENT_INSTRUCTIONS.md` with new logic
- Add weapon checking functions
- Add armor exclusion list handling

### For Players:
- Update README with new class flexibility
- Explain backstab is weapon + armor, not just armor
- Clarify stealth bonuses come from spells

---

## 🎮 Gameplay Impact

### More Build Diversity:
- Battlemage: Full caster with moderate protection
- Assassin Mage: Light armor, daggers, spells
- Spell Blade: Medium armor, swords, utility spells
- Pure Warrior: Heavy armor, melee only

### Clearer Restrictions:
- "Dragonsteel blocks rogue mechanics" - simple rule
- "Light weapons backstab, heavy weapons don't" - intuitive
- "Spells give stealth bonuses" - consistent with magic system

---

## ⚠️ Implementation Notes

### Priority Order:
1. Update armor classifier (battlemage gear)
2. Update backstab logic (weapon + armor checks)
3. Update stealth bonus triggers (spell effects)
4. Make combat regen optional
5. Add config lists for flexibility

### Watch Out For:
- Modded armor materials (need flexible string matching)
- Modded weapons (need weapon type checking)
- Iron's Spells API (need to check for spell effects)
- Config reloading (lists should be hot-reloadable)

---

**Status:** Requirements updated based on user feedback
**Next Step:** Implement changes in AI agent coding phase
**Updated Files:** 3 specification files, 3 module files

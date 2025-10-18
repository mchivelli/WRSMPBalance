# SMP Combat Balancer Mod - Project Overview

## 🎯 Project Goal
Create a custom Forge mod for Minecraft 1.20.1 that balances PvP combat on an SMP server using Epic Fight and Iron's Spells 'n Spellbooks by:
1. Increasing Time-To-Kill (TTK) from 5-10s to 30-60s
2. Implementing armor-based spell tier restrictions
3. Adding Rogue class mechanics (backstab, stealth bonuses)
4. Preventing teleport spam while maintaining viability

## 📋 Project Structure

```
SMP_Combat_Balancer_Mod/
├── 00_PROJECT_OVERVIEW.md          (This file)
├── 01_REQUIREMENTS_SPEC.md         (Detailed requirements)
├── 02_CONFIG_CHANGES.md            (Server config modifications)
├── 03_MOD_ARCHITECTURE.md          (Code structure & design)
├── 04_MODULE_1_TTK_SYSTEM.md       (Damage reduction + regen)
├── 05_MODULE_2_ARMOR_SYSTEM.md     (Spell tier restrictions)
├── 06_MODULE_3_ROGUE_SYSTEM.md     (Backstab + stealth)
├── 07_TESTING_PLAN.md              (How to test each feature)
├── 08_IMPLEMENTATION_ORDER.md      (Step-by-step build guide)
└── 09_AI_AGENT_INSTRUCTIONS.md     (Specific coding instructions)
```

## 🔧 Technical Stack

**Minecraft Version:** 1.20.1
**Mod Loader:** Forge
**Primary Dependencies:**
- Epic Fight (latest for 1.20.1)
- Iron's Spells 'n Spellbooks (latest for 1.20.1)

**Development Tools:**
- IntelliJ IDEA or Eclipse
- Java 17+ JDK
- Gradle (included with Forge)

## 📦 Deliverables

### Phase 1: Config Changes (No Code)
- Modified `efiscompat.toml`
- Modified `irons_spellbooks-server.toml`
- Testing checklist

### Phase 2: Custom Mod
- Complete Forge mod source code
- Configuration files
- Installation guide
- Testing scenarios

## 🎮 Key Features

### Feature 1: TTK Increase System
- **Global Damage Reduction:** 30% less damage in PvP
- **Combat Regeneration:** 0.5 HP/sec during combat, 2 HP/sec out of combat
- **Goal:** 30-60 second fights instead of 5-10 seconds

### Feature 2: Armor-Based Spell Tiers
- **Mages (Leather/No Armor):** All spells, 100% power, 100% speed
- **Rogues (Chain/Iron/Leather):** Tier 1-3 spells, 85% power, 90% speed
- **Warriors (Diamond/Netherite):** Tier 1-2 spells, 75% power, 70% speed
- **Exception:** Dragonsteel armor = heavy tier (warrior category)

### Feature 3: Rogue Mechanics
- **Backstab:** 2x damage when attacking from behind (physical only)
- **Stealth Bonus:** +50% speed while invisible/sneaking
- **Fast Attacks:** +30% attack speed with swords/bows
- **Detection:** Particles and feedback for backstab

## 📊 Balance Goals

### Class Distribution
- **Current:** 80% Mage, 15% Melee, 5% Other
- **Target:** 40% Mage, 30% Warrior, 30% Rogue

### Fight Duration
- **Current:** 5-10 seconds average
- **Target:** 30-60 seconds average

### Teleport Usage
- **Current:** 5-10+ teleports per fight
- **Target:** 1-2 teleports per fight

### Player Satisfaction
- "Fights feel fair and skill-based"
- "Multiple viable builds"
- "Can counter any strategy"

## ⚠️ Critical Constraints

1. **Don't Break Existing Gameplay**
   - PvE should remain mostly unaffected
   - No server-breaking lag
   - Compatible with existing mods

2. **Maintain Mage Viability**
   - Mages should still be powerful
   - Just not unkillable via teleport spam
   - Skill > class choice

3. **Clear Feedback to Players**
   - Visual/audio cues for restrictions
   - Chat messages for blocked actions
   - HUD indicators for bonuses

4. **Performance**
   - No tick lag
   - Efficient event handlers
   - Minimal network traffic

## 🚀 Success Criteria

✅ **Config changes reduce teleport spam** (25s cooldown minimum)
✅ **Fights consistently last 30-60 seconds** (measured in testing)
✅ **All three classes viable in PvP** (tested in arena)
✅ **Players understand armor restrictions** (no confusion reports)
✅ **Backstab system works reliably** (2x damage from behind)
✅ **No performance issues** (server TPS stays above 18)
✅ **Compatible with Epic Fight** (no animation bugs)
✅ **Compatible with Iron's Spells** (no spell casting bugs)

## 📝 Development Notes

### Known Issues to Address
1. Epic Fight's `castingDelay = 0.0` allows instant spell spam
2. Teleport spell has only 3 second cooldown currently
3. No backstab detection in vanilla/Epic Fight
4. No armor-based spell restriction system exists

### Integration Points
1. **Epic Fight Events:** Attack damage, combat mode
2. **Iron's Spells Events:** Spell casting, mana usage
3. **Forge Events:** Player tick, equipment change, damage calculation

### Testing Environment
- Private test server
- 2-4 player PvP scenarios
- Arena setup for controlled tests
- Open world raid simulations

## 📅 Estimated Timeline

- **Config Changes:** 30 minutes
- **Module 1 (TTK):** 4-6 hours development
- **Module 2 (Armor):** 6-8 hours development
- **Module 3 (Rogue):** 4-6 hours development
- **Testing & Bug Fixes:** 6-8 hours
- **Documentation:** 2-3 hours
- **Total:** 22-31 hours (3-4 days full-time)

## 🔗 Related Files

See individual module files (01-09) for detailed specifications and implementation guides.

---

**Status:** Planning Phase
**Last Updated:** October 18, 2025
**Next Step:** Review requirements specification (01_REQUIREMENTS_SPEC.md)

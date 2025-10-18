# Comprehensive Testing Plan

## Test Categories
1. **Unit Tests** - Individual module features
2. **Integration Tests** - Cross-module functionality  
3. **Performance Tests** - Server impact
4. **Acceptance Tests** - Player experience

---

## Module 1: TTK System Tests

| Test ID | Feature | Expected | Pass Criteria |
|---------|---------|----------|---------------|
| TTK-1 | PvP Damage Reduction | 30% less damage | Damage = base * 0.7 |
| TTK-2 | PvE Damage Unchanged | Normal mob damage | Damage = base * 1.0 |
| TTK-3 | Combat Flag | Both players in combat | Flag set for 10s |
| TTK-4 | Combat Regen | 0.5 HP per second | Heal 5 HP in 10s |
| TTK-5 | Out-of-Combat Regen | 2.0 HP per second | Heal 10 HP in 5s |

---

## Module 2: Armor System Tests

| Test ID | Feature | Expected | Pass Criteria |
|---------|---------|----------|---------------|
| ARM-1 | Mage Tier | All spells, 100% power | No restrictions |
| ARM-2 | Rogue Tier | Tier 1-3, 85% power | Tier 4+ blocked |
| ARM-3 | Warrior Tier | Tier 1-2, 75% power | Tier 3+ blocked |
| ARM-4 | Dragonsteel | Counts as heavy | Same as diamond |
| ARM-5 | Hot-Swap | Uses starting armor | No mid-cast change |

---

## Module 3: Rogue System Tests

| Test ID | Feature | Expected | Pass Criteria |
|---------|---------|----------|---------------|
| ROG-1 | Backstab Damage | 2x from behind | 2x base damage |
| ROG-2 | Backstab Angle | Only 120+ degrees | No front damage |
| ROG-3 | Backstab Cooldown | 3 second wait | One per 3s |
| ROG-4 | Stealth Speed | 50% faster | Noticeable speed |
| ROG-5 | Stealth Damage | 50% bonus | Next hit boosted |
| ROG-6 | Fast Attack | 30% faster | More attacks/sec |

---

## Integration Tests

### INT-1: TTK + Armor
- Warrior casts Tier 1 spell in PvP
- Expected: 75% spell power, then 30% PvP reduction
- Both systems apply

### INT-2: TTK + Rogue  
- Rogue backstabs in PvP
- Expected: base * 2.0 * 0.7 = 1.4x damage
- Backstab then TTK reduction

### INT-3: All Systems
- Full combat with all features
- Fight lasts 30-60 seconds
- No conflicts

---

## Performance Tests

| Test ID | Metric | Target | Pass Criteria |
|---------|--------|--------|---------------|
| PERF-1 | Server TPS | > 18 TPS | No lag during combat |
| PERF-2 | Event Handler Time | < 1ms | Fast processing |
| PERF-3 | Memory Usage | Stable | No leaks |
| PERF-4 | Network Traffic | < 5% overhead | Minimal packets |

---

## Acceptance Tests

### ACC-1: Fight Duration
- Test 20 PvP matches
- Expected: Average 30-60 seconds
- Survey: "Fights feel longer?"

### ACC-2: Class Balance
- Test each matchup 10 times
- Expected: ~50/50 win rates
- Survey: "All classes viable?"

### ACC-3: Teleport Spam
- Count teleports per fight
- Expected: 1-2 max
- Survey: "Can't spam teleport?"

### ACC-4: Player Satisfaction
- Survey 10+ players
- Expected: > 70% positive
- Questions:
  - "More balanced than before?"
  - "Fights more fun?"
  - "Would you keep these changes?"

---

## Test Environment Setup

### Requirements:
- Test server (1.20.1 Forge)
- 4+ test players
- Arena with clear boundaries
- Combat log plugin
- Performance monitoring tool

### Test Data Collection:
- Damage dealt (combat log)
- Fight duration (stopwatch)
- Player health (screenshots)
- Server TPS (monitoring)
- Player feedback (survey)

---

## Bug Severity Levels

**CRITICAL:** Game-breaking, must fix before release
- Server crashes
- Infinite damage
- TPS below 10

**HIGH:** Major feature broken
- Backstab not working
- Spells always blocked
- Combat flag stuck

**MEDIUM:** Feature works but buggy
- Wrong damage values
- Inconsistent cooldowns
- Missing feedback

**LOW:** Minor issues
- Typos in messages
- Particle effects off
- Sound delay

---

## Testing Schedule

**Week 1:** Unit Tests
- Day 1-2: TTK System
- Day 3-4: Armor System  
- Day 5-6: Rogue System
- Day 7: Bug fixes

**Week 2:** Integration & Performance
- Day 1-2: Integration tests
- Day 3-4: Performance tests
- Day 5-6: Optimization
- Day 7: Final bugs

**Week 3:** Player Testing
- Day 1-3: Alpha test (5 players)
- Day 4-5: Fixes from feedback
- Day 6-7: Beta test (10+ players)

---

## Test Report Template

```markdown
# Test Report: [Test ID]

**Date:** YYYY-MM-DD
**Tester:** Name
**Build Version:** X.Y.Z

## Test Setup
- Environment: [Test server / Local]
- Players: [Number]
- Mods: [Versions]

## Test Steps
1. Step one
2. Step two
3. Step three

## Results
- Expected: [What should happen]
- Actual: [What did happen]
- Pass/Fail: [Result]

## Evidence
- Screenshots: [Links]
- Logs: [Excerpt]
- Video: [Link]

## Issues Found
- [None] or [List issues]

## Notes
- [Additional observations]
```

---

**Status:** Testing Plan Complete
**Next Step:** Implementation order (08_IMPLEMENTATION_ORDER.md)

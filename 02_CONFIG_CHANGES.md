# Server Config Changes

## Phase 1: Config-Only Changes (No Mod Required)

These changes can be applied immediately before the mod is developed.

---

## File 1: `config/efiscompat.toml`

### Change: Fix Casting Delay

**Location:** Line 10
**Current Value:**
```toml
castingDelay = 0.0
```

**New Value:**
```toml
castingDelay = 0.75
```

**Impact:** Prevents instant spell casting after melee attacks. Adds approximately 0.6-1.2 second delay based on weapon speed.

---

## File 2: `serverconfig/irons_spellbooks-server.toml`

### Change Group 1: Teleport Mobility Spells (CRITICAL)

#### Teleport (Line 642)
**Current:**
```toml
[Spells."irons_spellbooks:teleport"]
    Enabled = true
    School = "irons_spellbooks:ender"
    MaxLevel = 8
    MinRarity = "UNCOMMON"
    ManaCostMultiplier = 1.0
    SpellPowerMultiplier = 1.0
    CooldownInSeconds = 3.0
    AllowCrafting = true
```

**New:**
```toml
[Spells."irons_spellbooks:teleport"]
    Enabled = true
    School = "irons_spellbooks:ender"
    MaxLevel = 8
    MinRarity = "UNCOMMON"
    ManaCostMultiplier = 2.0
    SpellPowerMultiplier = 1.0
    CooldownInSeconds = 25.0
    AllowCrafting = true
```

#### Blood Step (Line 920)
**Current:**
```toml
CooldownInSeconds = 5.0
ManaCostMultiplier = 1.0
```

**New:**
```toml
CooldownInSeconds = 20.0
ManaCostMultiplier = 2.0
```

#### Thunder Step (Line 1008)
**Current:**
```toml
CooldownInSeconds = 8.0
ManaCostMultiplier = 1.0
```

**New:**
```toml
CooldownInSeconds = 18.0
ManaCostMultiplier = 1.5
```

#### Frost Step (Line 365)
**Current:**
```toml
CooldownInSeconds = 10.0
ManaCostMultiplier = 1.0
```

**New:**
```toml
CooldownInSeconds = 18.0
ManaCostMultiplier = 1.5
```

**Impact:** Prevents teleport spam. Players get 1-2 teleports per fight instead of 5-10. Mana costs prevent immediate re-casting even if cooldown is ready.

---

### Change Group 2: Spam Spells

#### Firebolt (Line 154)
**Current:**
```toml
CooldownInSeconds = 1.0
ManaCostMultiplier = 1.0
SpellPowerMultiplier = 1.0
```

**New:**
```toml
CooldownInSeconds = 2.0
ManaCostMultiplier = 1.2
SpellPowerMultiplier = 1.0
```

#### Magic Missile (Line 609)
**Current:**
```toml
CooldownInSeconds = 1.0
ManaCostMultiplier = 1.0
SpellPowerMultiplier = 1.0
```

**New:**
```toml
CooldownInSeconds = 2.0
ManaCostMultiplier = 1.2
SpellPowerMultiplier = 1.0
```

#### Lightning Lance (Line 1042)
**Current:**
```toml
CooldownInSeconds = 8.0
ManaCostMultiplier = 1.0
SpellPowerMultiplier = 1.0
```

**New:**
```toml
CooldownInSeconds = 12.0
ManaCostMultiplier = 1.2
SpellPowerMultiplier = 1.0
```

**Impact:** Prevents 1-second spell spam. Doubles cooldown on fastest spells. Increases mana cost to drain resources faster.

---

### Change Group 3: Buff Spells

#### Haste (Line 842)
**Current:**
```toml
CooldownInSeconds = 80.0
ManaCostMultiplier = 1.0
```

**New:**
```toml
CooldownInSeconds = 100.0
ManaCostMultiplier = 1.2
```

#### Shield (Line 509)
**Current:**
```toml
CooldownInSeconds = 8.0
ManaCostMultiplier = 1.0
```

**New:**
```toml
CooldownInSeconds = 12.0
ManaCostMultiplier = 1.2
```

**Impact:** Reduces uptime on defensive buffs. Cannot maintain constant shields.

---

## Complete Change Summary

### Files Modified: 2
1. `config/efiscompat.toml` (1 change)
2. `serverconfig/irons_spellbooks-server.toml` (10 changes)f

### Total Line Changes: 11

### Expected Results:
- Teleport usage: -80% (1-2 per fight instead of 5-10)
- Spell spam: -50% (2s cooldown vs 1s)
- Buff uptime: -30% (longer cooldowns)
- Fight duration: +100-200% (20-30s instead of 5-10s with config only)

### Rollback Strategy:
Keep backup copies of both files. If changes are too aggressive:
- Reduce teleport CDs by 20% (25s -> 20s, 20s -> 16s)
- Reduce mana multipliers by 0.2 (2.0 -> 1.8, 1.5 -> 1.3)

---

## Testing Procedure

### Step 1: Backup
```bash
cp config/efiscompat.toml config/efiscompat.toml.backup
cp serverconfig/irons_spellbooks-server.toml serverconfig/irons_spellbooks-server.toml.backup
```

### Step 2: Apply Changes
- Edit both files with the new values
- Double-check line numbers match
- Save files

### Step 3: Restart Server
```bash
# Stop server
# Wait for clean shutdown
# Start server
# Verify no errors in logs
```

### Step 4: Test in Arena
- 1v1 Mage vs Mage (test teleport spam prevention)
- 1v1 Warrior vs Mage (test if warrior can catch mage)
- 1v1 Rogue vs Mage (test spell spam reduction)
- Measure average fight duration

### Step 5: Gather Feedback
- Ask players: "Can you still kite effectively?"
- Ask players: "Do fights feel longer?"
- Ask players: "Is it more balanced?"

### Step 6: Iterate
- If too aggressive: Apply rollback strategy
- If not enough: Move to Phase 2 (custom mod)

---

## Quick Apply Script

For fast deployment, here's a PowerShell script:

```powershell
# backup-and-apply-configs.ps1

# Backup
Copy-Item "config/efiscompat.toml" "config/efiscompat.toml.backup"
Copy-Item "serverconfig/irons_spellbooks-server.toml" "serverconfig/irons_spellbooks-server.toml.backup"

# Apply efiscompat change
(Get-Content "config/efiscompat.toml") -replace 'castingDelay = 0.0', 'castingDelay = 0.75' | Set-Content "config/efiscompat.toml"

# Apply irons_spellbooks changes (would need more complex script)
# Recommend manual edit for first time

Write-Host "Config changes applied. Restart server to take effect."
```

---

**Status:** Ready to Apply
**Estimated Time:** 15 minutes
**Next Step:** Apply changes, restart, test

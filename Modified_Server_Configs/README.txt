===========================================
MODIFIED SERVER CONFIGS - INSTALLATION GUIDE
===========================================

These are the modified config files for balancing PvP combat on your Minecraft SMP server.

WHAT'S CHANGED:
===============
1. config/efiscompat.toml
   - castingDelay: 0.0 → 0.75
   - Prevents instant spell spam after melee attacks

2. serverconfig/irons_spellbooks-server.toml
   - 10 spell changes total (teleport nerfs, spam spell cooldowns, buff adjustments)

CHANGES SUMMARY:
================

TELEPORT SPELLS (Major Nerfs):
- Teleport:      3s → 25s cooldown,  1.0x → 2.0x mana cost
- Blood Step:    5s → 20s cooldown,  1.0x → 2.0x mana cost  
- Thunder Step:  8s → 18s cooldown,  1.0x → 1.5x mana cost
- Frost Step:   10s → 18s cooldown,  1.0x → 1.5x mana cost

SPAM SPELLS (Moderate Nerfs):
- Firebolt:        1s → 2s cooldown,  1.0x → 1.2x mana cost
- Magic Missile:   1s → 2s cooldown,  1.0x → 1.2x mana cost
- Lightning Lance: 8s → 12s cooldown, 1.0x → 1.2x mana cost
- Cone of Cold:   12s → 18s cooldown, 1.0x → 1.3x mana cost

BUFF SPELLS (Minor Nerfs):
- Haste:  80s → 100s cooldown, 1.0x → 1.2x mana cost
- Shield:  8s → 12s cooldown,  1.0x → 1.2x mana cost

INSTALLATION:
=============
1. BACKUP YOUR CURRENT CONFIGS!
   - Copy your current config/ and serverconfig/ folders somewhere safe

2. Stop your Minecraft server

3. Copy the contents of this Modified_Server_Configs folder:
   - Copy config/ folder → Your server's config/ folder (replace efiscompat.toml)
   - Copy serverconfig/ folder → Your server's serverconfig/ folder (replace irons_spellbooks-server.toml)

4. Start your Minecraft server

5. Test in arena (1v1 PvP)

EXPECTED RESULTS:
=================
- Teleport spam STOPPED (can only teleport 1-2 times per fight)
- Spell spam REDUCED (2s cooldown minimum on fast spells)
- Fight duration INCREASED (from 5-10s to 20-30s)
- Mages still viable, just not unkillable

TESTING:
========
After applying changes, test these scenarios:

1. Mage vs Mage (1v1)
   - Try to teleport spam → Should only get 1-2 teleports per fight
   - Try to spam Firebolt → Should have 2s cooldown between casts

2. Warrior vs Mage (1v1)
   - Warrior should be able to catch and punish mage
   - Mage can still escape once, but not repeatedly

3. Fight Duration
   - Time several fights
   - Should last 20-30 seconds on average (up from 5-10s)

TROUBLESHOOTING:
================
If changes are too aggressive:
- See APPLY_THESE_CHANGES.md in parent folder for rollback values
- Or restore your backup configs

If changes aren't enough:
- See 02_CONFIG_CHANGES.md in parent folder for Phase 2 (more aggressive nerfs)
- Consider the custom mod development for additional features

ROLLBACK:
=========
To undo changes:
1. Stop server
2. Restore your backup config files
3. Restart server

NEXT STEPS:
===========
After testing these config changes for 24-48 hours:
- Gather player feedback
- Monitor fight durations
- Check if mage dominance is reduced

If you need MORE balance changes:
- See the parent SMP_Combat_Balancer_Mod folder
- Contains plans for custom mod with:
  * Armor-based spell restrictions
  * Backstab system for rogues
  * TTK increase mechanics
  * And more!

===========================================
Questions? See the documentation in:
SMP_Combat_Balancer_Mod/00_PROJECT_OVERVIEW.md
===========================================

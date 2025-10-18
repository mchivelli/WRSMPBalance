# Build Instructions - SMP Combat Balancer

## Prerequisites

### Required Software
- **Java JDK 17** or higher
- **IntelliJ IDEA** or **Eclipse** (recommended)
- **Git** (optional, for version control)

### Download JDK
- Oracle JDK: https://www.oracle.com/java/technologies/downloads/
- AdoptOpenJDK: https://adoptium.net/

---

## Initial Setup

### Step 1: Prepare Workspace

```bash
cd "C:\Users\paulm\OneDrive\Desktop\SMP_Combat_Balancer_Mod\templateforge1.20.1"
```

### Step 2: Generate IDE Files

**For IntelliJ IDEA:**
```bash
gradlew genIntellijRuns
```

**For Eclipse:**
```bash
gradlew eclipse
```

### Step 3: Import Project

**IntelliJ IDEA:**
1. Open IntelliJ IDEA
2. File → Open
3. Select the `templateforge1.20.1` folder
4. Wait for Gradle to finish indexing

**Eclipse:**
1. Open Eclipse
2. File → Import → Existing Gradle Project
3. Select the `templateforge1.20.1` folder
4. Finish

---

## Building the Mod

### Option 1: Build JAR (Command Line)

```bash
# Windows
gradlew build

# The built JAR will be in:
# build/libs/smpcombatbalancer-1.0.0.jar
```

### Option 2: Build in IDE

**IntelliJ IDEA:**
1. Open Gradle panel (right side)
2. Tasks → build → build
3. Double-click to run

**Eclipse:**
1. Right-click project
2. Gradle → Gradle Tasks
3. Select build → build

---

## Running/Testing

### Run Client (for testing)

```bash
gradlew runClient
```

This launches Minecraft with your mod loaded.

### Run Server (for dedicated testing)

```bash
gradlew runServer
```

This launches a dedicated server with your mod.

### Run in IDE

**IntelliJ IDEA:**
1. Top-right: Select "runClient" or "runServer"
2. Click green play button

**Eclipse:**
1. Run → Run Configurations
2. Select Gradle Task → runClient
3. Click Run

---

## Common Issues

### Issue 1: "Java version mismatch"

**Solution:**
- Ensure Java 17 is installed
- Set JAVA_HOME environment variable:
```bash
set JAVA_HOME=C:\Path\To\Java17
```

### Issue 2: "Could not resolve dependencies"

**Solution:**
```bash
# Clean and rebuild
gradlew clean
gradlew build --refresh-dependencies
```

### Issue 3: "Iron's Spells not found"

The mod references Iron's Spells API but uses curse.maven for dependencies. If you get compilation errors:

**Option A:** Update file IDs in `build.gradle`:
```gradle
implementation fg.deobf("curse.maven:irons-spells-n-spellbooks-855414:FILEID")
```
Replace FILEID with latest version from CurseForge.

**Option B:** Comment out Iron's Spells API code:
- The SpellPreCastEvent handler is already commented in `ArmorSystemHandler.java`
- Basic functionality works without full API integration

### Issue 4: "Gradle daemon disappeared unexpectedly"

**Solution:**
```bash
# Increase memory
# Edit gradle.properties:
org.gradle.jvmargs=-Xmx4G
```

---

## Development Workflow

### 1. Make Code Changes
- Edit files in `src/main/java/`
- Edit configs in `src/main/resources/`

### 2. Test Changes
```bash
gradlew runClient
# Or run in IDE
```

### 3: Build for Deployment
```bash
gradlew build
```

### 4. Deploy to Server
- Copy `build/libs/smpcombatbalancer-1.0.0.jar` to server's `mods/` folder
- Install Iron's Spells and Epic Fight on server
- Restart server

---

## Project Structure

```
templateforge1.20.1/
├── src/main/java/com/mchivelli/smpcombatbalancer/
│   ├── SMPCombatBalancerMod.java          # Main mod class
│   ├── config/
│   │   └── SMPConfig.java                  # Configuration
│   ├── events/
│   │   ├── TTKEventHandler.java            # Module 1: Damage reduction
│   │   ├── ArmorSystemHandler.java         # Module 2: Armor tiers
│   │   └── RogueSystemHandler.java         # Module 3: Backstab
│   ├── data/
│   │   ├── CombatTracker.java              # Combat state tracking
│   │   └── BackstabCooldown.java           # Backstab cooldowns
│   └── util/
│       ├── ArmorClassifier.java            # Armor tier detection
│       └── GeometryUtil.java               # Backstab angle calculation
├── src/main/resources/
│   └── META-INF/
│       └── mods.toml                        # Mod metadata
├── build.gradle                             # Build configuration
├── gradle.properties                        # Mod properties
└── README_MOD.md                           # Mod documentation
```

---

## Configuration Files

### gradle.properties
Contains mod metadata:
```properties
mod_id=smpcombatbalancer
mod_name=SMP Combat Balancer
mod_version=1.0.0
mod_authors=mchivelli
```

### build.gradle
Contains dependencies:
```gradle
implementation fg.deobf("curse.maven:irons-spells-n-spellbooks-855414:5416310")
implementation fg.deobf("curse.maven:epic-fight-405076:5445936")
```

### mods.toml
Contains mod requirements and load order.

---

## Deployment Checklist

Before releasing:

- [ ] Build succeeds without errors
- [ ] All three modules functional
- [ ] Config file generates correctly
- [ ] No console errors on startup
- [ ] Tested damage reduction (verify ~30% less)
- [ ] Tested backstab (verify 2x from behind)
- [ ] Tested armor tier changes (verify messages)
- [ ] Server TPS > 18 during combat
- [ ] Compatible with Iron's Spells
- [ ] Compatible with Epic Fight
- [ ] README updated
- [ ] Version number incremented

---

## Advanced: Hot Reload

For faster testing without restarting Minecraft:

1. Build while game is running:
```bash
gradlew build
```

2. Use `/reload` command in-game (requires mod support)

**Note:** Not all changes can be hot-reloaded. Event handlers usually require restart.

---

## Gradle Commands Reference

```bash
# Build the mod
gradlew build

# Clean build artifacts
gradlew clean

# Run client (test in-game)
gradlew runClient

# Run server (dedicated server)
gradlew runServer

# Generate IDE files
gradlew genIntellijRuns
gradlew eclipse

# Refresh dependencies
gradlew build --refresh-dependencies

# Build without tests (faster)
gradlew build -x test
```

---

## Troubleshooting Compilation

### Error: "Cannot find symbol: SpellPreCastEvent"

**Cause:** Iron's Spells API not properly loaded

**Solution:** The code is already structured to work without it. Full spell restriction is commented out in `ArmorSystemHandler.java`. The mod will compile and run, just without spell tier restrictions.

### Error: "ArmorMaterial cannot be resolved"

**Cause:** Minecraft/Forge API change

**Solution:** Check Minecraft version matches (1.20.1) and Forge mappings are correct in `gradle.properties`.

### Error: "Task 'build' not found"

**Cause:** Not in project root directory

**Solution:** 
```bash
cd "C:\Users\paulm\OneDrive\Desktop\SMP_Combat_Balancer_Mod\templateforge1.20.1"
```

---

## Building for Production

### Release Build:

```bash
# Clean previous builds
gradlew clean

# Build with full optimization
gradlew build

# Output JAR:
# build/libs/smpcombatbalancer-1.0.0.jar
```

### Version Management:

To change version number:

1. Edit `gradle.properties`:
```properties
mod_version=1.1.0
```

2. Rebuild:
```bash
gradlew clean build
```

---

## Next Steps

After successful build:

1. ✅ Test in single player
2. ✅ Test on test server with 2+ players
3. ✅ Verify config changes work
4. ✅ Check server logs for errors
5. ✅ Deploy to production server
6. ✅ Monitor server TPS
7. ✅ Gather player feedback

---

**Need Help?**
- Check Forge Documentation: https://docs.minecraftforge.net/
- ForgeGradle Docs: https://forgegradle.readthedocs.io/
- Minecraft Modding Discord: https://discord.gg/minecraftforge

**Build successful? You're ready to deploy!** 🚀

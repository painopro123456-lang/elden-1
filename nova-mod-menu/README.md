# NOVA Mod Menu

A standalone Fabric client mod with a custom NOVA in-game module interface. Open it with **Right Shift**.

## Module set

The registry contains **182 distinct modules** across HUD, Info, Visual, Movement, and Utility. HUD/Info modules read live local Minecraft state (player health, hunger, armor, position, motion, world time, weather, dimension, input, target state, and related values). Warning modules show live alerts. Fullbright, No View Bob, Wide FOV, and Auto Sprint apply client/gameplay settings; reversible visual settings restore their previous values when disabled. Module enabled states persist in `config/nova-menu.properties`.

The menu supports category navigation, focused text filtering, scrolling, and per-module toggles. Each of the 182 entries has a live local-state display provider or one of the four explicit client actions (Fullbright, No View Bob, Wide FOV, Auto Sprint). Target block/entity and biome readouts use the actual crosshair/world registry data; session time measures time since the client mod initialized. Option changes are restored on shutdown and reversible options restore their prior values when toggled off. It is client-side and does not fabricate server data or include PvP/cheat modules.

A static coverage check is included at `scripts/validate_modules.py`; CI runs it before attempting the Fabric build.

## Target

- Minecraft 26.2 (port in progress)
- Fabric Loader 0.19.3+
- Fabric API 0.152.2+26.2
- Java 25

## Build

Requires JDK 25 and Gradle 9.5.1 with Fabric Loom 1.17 for the 26.2 port.

```bash
gradle build
```

The JAR is produced in `build/libs/`. GitHub Actions is configured to build the project and upload the JAR artifact on push, pull request, or manual workflow dispatch.

**Port status:** the 26.2 branch is being migrated from the previous 1.21.4 APIs and mappings. Do not treat it as a release until the dedicated 26.2 GitHub Actions build succeeds.

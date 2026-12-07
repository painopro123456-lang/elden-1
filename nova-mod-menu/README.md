# NOVA Mod Menu

A client-side Fabric mod for Minecraft 26.2. Open the menu with **Right Shift** and the HUD editor with **Right Alt**.

## Current implementation

The registry contains 182 module entries. **45 are currently implemented**; unfinished entries are labelled **SOON** in the menu and cannot be toggled as if they worked.

Implemented features:
- FPS counter and player status HUD: health, max/missing health, absorption, hunger, saturation, air, XP, direction, yaw, pitch, and sprint state.
- Position and movement HUDs: precise XYZ, block XYZ, horizontal speed, velocity XYZ, on-ground, sneaking, swimming, and fall distance.
- Traditional Keystrokes HUD.
- Armor Status HUD with live remaining durability for helmet, chestplate, leggings, and boots.
- Bright Gamma (maximum vanilla gamma), No View Bob, adjustable Wide FOV, and Auto Sprint.
- Persistent module toggles, HUD visibility/position storage, and FOV setting.
- HUD editor with visibility controls and 8-pixel movement steps.
- Settings screen for Wide FOV.
- Right Shift / Right Alt keybinds with English labels.

This is not yet the requested 133 fully working modules. The other registry entries are reserved and visibly marked **SOON** rather than being represented as functional.

## Target toolchain

- Minecraft 26.2
- Fabric Loader 0.19.3+
- Fabric API 0.152.2+26.2
- Java 25
- Gradle 9.5.1
- Fabric Loom 1.17-SNAPSHOT

## Build

From this directory, with JDK 25 installed:

```bash
gradle build --no-daemon
```

The remapped mod JAR should be in `build/libs/`.

**Build status:** source changes are committed to `port/minecraft-26.2`. The Minecraft 26.2 compilation has not yet completed successfully, so no JAR is being presented as verified.

# NOVA module test checklist — 55 modules

Test on Minecraft Java 26.2 with Java 25, Fabric Loader 0.19.5 and Fabric API 0.161.1+26.2. Right Shift opens the menu; click a tile to toggle it. Confirm each module works when enabled and stops when disabled.

## Base modules (12)
- [ ] FPS — live frame rate.
- [ ] Coordinates — block X/Y/Z update while moving.
- [ ] CPS — left/right click counts over one second.
- [ ] Keystrokes — W/A/S/D/Space state.
- [ ] Ping — latency while connected to a server; no line in singleplayer.
- [ ] Clock — local HH:mm time.
- [ ] Direction — facing direction.
- [ ] Biome — current biome name.
- [ ] Toggle sprint — holds sprint key with no screen open; releases on disable.
- [ ] Toggle sneak — holds sneak key with no screen open; releases on disable.
- [ ] Zoom — hold C to narrow FOV; restore original FOV on release/disable.
- [ ] Fullbright — night vision while enabled; remove effect on disable.

## HUD / information modules (43)
- [ ] Health — current / maximum health.
- [ ] Hunger — food level.
- [ ] Saturation — saturation level.
- [ ] Armor points — armor value.
- [ ] Air supply — remaining air when below maximum.
- [ ] XP level — experience level.
- [ ] XP progress — progress percentage.
- [ ] Helmet durability — remaining helmet durability.
- [ ] Chestplate durability — remaining chestplate durability.
- [ ] Leggings durability — remaining leggings durability.
- [ ] Boots durability — remaining boots durability.
- [ ] Main hand durability — held-item durability if damageable.
- [ ] Offhand durability — offhand durability if damageable.
- [ ] Totem counter — inventory totems.
- [ ] Arrow counter — inventory arrows.
- [ ] Golden apple counter — inventory golden apples.
- [ ] Ender pearl counter — inventory pearls.
- [ ] XP bottle counter — inventory experience bottles.
- [ ] Rocket counter — inventory fireworks.
- [ ] Obsidian counter — inventory obsidian.
- [ ] Torch counter — inventory torches.
- [ ] Held item — item name and stack count; hidden for empty hand.
- [ ] Speed meter — horizontal blocks per second.
- [ ] Vertical speed — vertical movement speed.
- [ ] Fall distance — appears when fall distance is at least one block.
- [ ] Yaw — player yaw.
- [ ] Pitch — player pitch.
- [ ] Elytra info — gliding status and pitch while gliding.
- [ ] Nether coords — converted coordinates for the other dimension.
- [ ] Chunk position — current chunk X/Z.
- [ ] Dimension — current dimension name.
- [ ] Block light — block-light level at player position.
- [ ] Sky light — sky-light level at player position.
- [ ] Looking at block — targeted block name.
- [ ] Looking at entity — targeted entity name.
- [ ] Memory usage — used / max JVM memory.
- [ ] Session time — elapsed client session.
- [ ] Date — local date.
- [ ] Server address — server IP or Singleplayer.
- [ ] Players online — online player count.
- [ ] Low health alert — appears at six health or below.
- [ ] Hunger alert — appears at six food points or below.
- [ ] Durability alert — warns at ten percent durability or below.

## General regression checks
- [ ] Right Shift opens menu; menu does not pause the world.
- [ ] Scrolling reaches all tiles.
- [ ] Enabled states persist after client restart.
- [ ] HUD remains visible at common GUI scales/resolutions.
- [ ] No exceptions in latest.log while opening/toggling, joining/leaving worlds, changing dimensions, or disconnecting.

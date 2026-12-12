# NOVA module test checklist (100 modules)

Test in Minecraft Java 26.2 with Fabric Loader 0.19.5 and Fabric API 0.161.1+26.2. Open the menu with Right Shift. Toggle each module and verify its HUD line or behavior. For HUD modules, test both enabled and disabled states and confirm the display disappears when disabled.

## Base modules (12)

- [ ] FPS — displays a changing frame-rate value.
- [ ] Coordinates — displays the player's block X/Y/Z coordinates and updates while moving.
- [ ] CPS — counts actual left and right mouse press events over a rolling one-second window; GUI clicks are excluded.
- [ ] Keystrokes — reflects W/A/S/D and Space key states.
- [ ] Ping — displays the local player's server latency; gracefully shows nothing in singleplayer.
- [ ] Clock — displays local time in HH:mm format.
- [ ] Direction — displays the player's current facing direction.
- [ ] Biome — displays the current biome name.
- [ ] Toggle sprint — holds the vanilla sprint key while enabled and no screen is open; releases it when disabled.
- [ ] Toggle sneak — holds the vanilla sneak key while enabled and no screen is open; releases it when disabled.
- [ ] Zoom — holding C narrows FOV while enabled; releasing C or disabling the module restores the previous FOV.
- [ ] Fullbright — brightens the client lightmap while enabled and restores normal lighting when disabled; does not add a potion effect.

## HUD / information modules (43)

- [ ] Health — current and maximum health.
- [ ] Hunger — current food level.
- [ ] Saturation — current saturation.
- [ ] Armor points — current armor value.
- [ ] Air supply — remaining air when not at full air.
- [ ] XP level — current experience level.
- [ ] XP progress — experience progress percentage.
- [ ] Helmet durability — remaining durability of helmet.
- [ ] Chestplate durability — remaining durability of chestplate.
- [ ] Leggings durability — remaining durability of leggings.
- [ ] Boots durability — remaining durability of boots.
- [ ] Main hand durability — remaining durability of held item when damageable.
- [ ] Offhand durability — remaining durability of offhand item when damageable.
- [ ] Totem counter — total totems in inventory.
- [ ] Arrow counter — total arrows in inventory.
- [ ] Golden apple counter — total golden apples in inventory.
- [ ] Ender pearl counter — total ender pearls in inventory.
- [ ] XP bottle counter — total experience bottles in inventory.
- [ ] Rocket counter — total firework rockets in inventory.
- [ ] Obsidian counter — total obsidian in inventory.
- [ ] Torch counter — total torches in inventory.
- [ ] Held item — held item name and stack count; hidden for empty hand.
- [ ] Speed meter — horizontal movement speed in blocks per second.
- [ ] Vertical speed — vertical movement speed.
- [ ] Fall distance — appears when fall distance reaches the configured display threshold.
- [ ] Yaw — player yaw.
- [ ] Pitch — player pitch.
- [ ] Elytra info — gliding status and pitch while gliding.
- [ ] Nether coords — converted coordinates for the other dimension.
- [ ] Chunk position — current chunk X/Z.
- [ ] Dimension — current dimension name.
- [ ] Block light — block-light level at player position.
- [ ] Sky light — sky-light level at player position.
- [ ] Looking at block — targeted block name when targeting a block.
- [ ] Looking at entity — targeted entity name when targeting an entity.
- [ ] Memory usage — used and maximum JVM memory.
- [ ] Session time — elapsed client session time.
- [ ] Date — local date.
- [ ] Server address — current server IP or Singleplayer.
- [ ] Players online — online player count when connected.
- [ ] Low health alert — appears at or below six health points.
- [ ] Hunger alert — appears at or below six food points.
- [ ] Durability alert — warns when a damageable equipped item is at or below ten percent durability.

## Additional inventory counters (25)

- [ ] Diamond counter — counts diamonds in the player inventory.
- [ ] Emerald counter — counts emeralds in the player inventory.
- [ ] Gold ingot counter — counts gold ingots in the player inventory.
- [ ] Iron ingot counter — counts iron ingots in the player inventory.
- [ ] Netherite ingot counter — counts netherite ingots in the player inventory.
- [ ] Netherite scrap counter — counts netherite scraps in the player inventory.
- [ ] Lapis counter — counts lapis lazuli in the player inventory.
- [ ] Redstone counter — counts redstone in the player inventory.
- [ ] Coal counter — counts coal in the player inventory.
- [ ] Copper counter — counts copper ingots in the player inventory.
- [ ] Quartz counter — counts nether quartz in the player inventory.
- [ ] Ancient debris counter — counts ancient debris in the player inventory.
- [ ] Diamond block counter — counts diamond blocks in the player inventory.
- [ ] Gold block counter — counts gold blocks in the player inventory.
- [ ] Iron block counter — counts iron blocks in the player inventory.
- [ ] Ender chest counter — counts ender chests in the player inventory.
- [ ] Crafting table counter — counts crafting tables in the player inventory.
- [ ] Anvil counter — counts anvils in the player inventory.
- [ ] Shield counter — counts shields in the player inventory.
- [ ] Water bucket counter — counts water buckets in the player inventory.
- [ ] Lava bucket counter — counts lava buckets in the player inventory.
- [ ] Bucket counter — counts empty buckets in the player inventory.
- [ ] Trident counter — counts tridents in the player inventory.
- [ ] Bow counter — counts bows in the player inventory.
- [ ] Crossbow counter — counts crossbows in the player inventory.

## Additional player state HUDs (20)

- [ ] Absorption — current absorption health.
- [ ] Attack strength — current attack cooldown strength percentage.
- [ ] On ground — indicates grounded or airborne state.
- [ ] Sprinting — indicates whether sprinting.
- [ ] Sneaking — indicates whether sneaking.
- [ ] Swimming — appears while swimming.
- [ ] In water — appears while in water.
- [ ] In lava — appears while in lava.
- [ ] On fire — appears while burning.
- [ ] Riding — appears while riding an entity.
- [ ] Using item — shows the item currently being used.
- [ ] Blocking — appears while blocking with a shield.
- [ ] Alive — indicates whether the player is alive.
- [ ] Creative mode — appears in Creative mode.
- [ ] Spectator mode — appears in Spectator mode.
- [ ] Underwater — appears while underwater.
- [ ] Powder snow — appears while in powder snow.
- [ ] Inside block — appears while inside a block.
- [ ] Main hand item — shows the main-hand item name or empty state.
- [ ] Offhand item — shows the offhand item name or empty state.

## General regression checks

- [ ] Menu opens/closes with Right Shift and does not pause the world.
- [ ] Menu scrolling reaches all module tiles.
- [ ] Module enabled state persists after restarting the client.
- [ ] HUD columns remain visible at common GUI scales and resolutions.
- [ ] No exceptions appear in `latest.log` while opening the menu, toggling modules, changing dimensions, joining/leaving servers, or disconnecting.

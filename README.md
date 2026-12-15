# Nova Client for Minecraft 26.2

Client-side Fabric mod based on the uploaded Nova Studio HTML interface.

Requirements: Minecraft Java 26.2, Fabric Loader 0.20.1+, Fabric API 0.161.2+26.2, Java 25.

Open the menu with Right Shift. Right-click a module tile to pin it to Quick access. Select a module to inspect it; working modules can be toggled and assigned a key. Profiles are PvP, Survival and Builder. Settings are saved locally in .minecraft/config/nova.json.

The full 117-entry catalogue from NovaStudio.html is included. This build has 33 working modules; remaining entries are visibly marked as not wired rather than pretending to work.

Implemented: hold-to-zoom (C), fullbright, custom crosshair, Armor Status, FPS, Coordinates, CPS, Keystrokes, Ping, Toggle Sprint, Clock, Speedometer, Direction, Memory Usage, Held Item, Item Counter, Arrow Counter, Hunger Info, XP Progress, Health Text, Chunk Coordinates, Server Address, Player Count, Playtime, Totem Counter, Day Counter, Light Level, Biome Overlay, Time of Day, Spawn Distance, Block Info, Height Limit, Nether Coordinates and Death Coordinates.

Build with Java 25 and Gradle 9.5.1 by running gradle build. The JAR is in build/libs. GitHub Actions also builds and publishes a JAR artifact.

This is a client-only mod. Do not install it on a server.

# NOVA Fabric Mod Menu

A client-side Fabric mod menu for **Minecraft Java 26.2**.

## Build target

- Minecraft: `26.2`
- Java: `25`
- Fabric Loader: `0.19.5`
- Fabric API: `0.161.1+26.2`
- Fabric Loom: `1.17.21`
- Gradle: `9.5.1`

The versions above are pinned to published Fabric/Minecraft releases. GitHub Actions compiles the project and uploads the resulting JAR as the `nova-jar` artifact.

## Controls

- **Right Shift** — open/close the NOVA menu.
- **Click a tile** — toggle a module.
- **C** — hold to activate Zoom while the Zoom module is enabled.

The source currently registers 55 modules: 12 base modules and 43 HUD/information modules. The list is generated from `Modules.ALL` and `HudModules`; no module is removed or replaced to make the build pass.

## Build locally

Use JDK 25 and Gradle 9.5.1:

```sh
gradle --no-daemon clean build
```

The JAR is written to `build/libs/`.

## Testing

Use [MODULE_TEST_CHECKLIST.md](MODULE_TEST_CHECKLIST.md) to test every registered module in-game. A successful Actions build confirms compilation and packaging, not that every feature has been verified in a live Minecraft client.

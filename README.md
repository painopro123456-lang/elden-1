# NOVA Mod Menu

This repository now contains the standalone NOVA Fabric in-game mod menu project.

- Minecraft: 1.21.4
- Fabric Loader: 0.16.10+
- Fabric API: 0.119.2+1.21.4
- Java: 21
- Menu key: Right Shift
- 182 registered modules across HUD, Info, Visual, Movement, and Utility.

The complete source project is stored in `NOVA-Mod-Menu-source.zip.xz`. Extract it with:

```bash
xz -dc NOVA-Mod-Menu-source.zip.xz > NOVA-Mod-Menu-source.zip
unzip NOVA-Mod-Menu-source.zip
cd nova-mod-menu
gradle build
```

GitHub Actions automatically builds the Fabric JAR on each push and uploads it as the **NOVA-Mod-Menu** workflow artifact. The workflow runs the module-coverage validation before compiling.

**Build status:** the source coverage check has passed locally. The actual Fabric compilation has not yet been verified; use the latest Actions run to confirm the JAR build.

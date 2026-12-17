# Nova Client

Client-side Minecraft utility modules, traditional HUD elements and the Nova Studio interface.

## One universal JAR

Nova is packaged as **one JAR** with the Fabric Loader Minecraft dependency range `>=26.2 <26.4`. Install that same file on Minecraft 26.2 or Minecraft 26.3.

Fabric API releases remain game-version-specific. Use Fabric API `0.161.2+26.2` on Minecraft 26.2 or `0.169.4+26.3` on Minecraft 26.3. The mod declares Fabric API as a required dependency without pinning one game's API version.

## Cross-version implementation

Minecraft 26.3 uses SDL instead of GLFW for window and input handling. Nova's shared input code uses Minecraft's `InputConstants` and a compatibility helper for key polling, focus detection and window titles. Optional legacy raw-mouse and controller functions are handled safely when unavailable. The custom-sky module handles both the 26.2 integer sky-color value and the 26.3 vector value.

## Continuous integration

GitHub Actions compiles the source against both Minecraft/Fabric API combinations. It publishes **only one universal JAR**, packaged against the 26.2 baseline, after the source passes both compile checks and the embedded Minecraft range is verified.

A successful CI run confirms compilation, packaging and dependency metadata. In-game smoke testing on both Minecraft versions is still required before calling every module runtime-verified.

## Local build

The checked-in Gradle properties use Minecraft 26.2 as the bytecode baseline. Use JDK 25 and Gradle 9.5.1, then run:

```sh
gradle --no-daemon clean build
```

The universal JAR is written to `build/libs/nova-client-universal-0.1.0.jar`.

# Nova Client

Client-side Minecraft utility modules, traditional HUD elements and the Nova Studio interface.

## Supported Minecraft builds

The build workflow creates separate JARs for Minecraft 26.2 and 26.3. These are separate game builds, not one JAR with a widened version range.

| Minecraft | Fabric Loader | Fabric API | Java | Fabric Loom | Gradle |
|---|---:|---:|---:|---:|---:|
| 26.2 | 0.20.1 | 0.161.2+26.2 | 25 | 1.17.1 | 9.5.1 |
| 26.3 | 0.20.1 | 0.169.4+26.3 | 25 | 1.19-SNAPSHOT | 9.8.2 |

Install the JAR that matches the Minecraft version and use that version's Fabric API. Fabric API builds are version-specific; this does not claim compatibility with every historical or future Fabric API release.

## 26.3 input compatibility

Minecraft 26.3 uses SDL instead of GLFW for window and input handling. Nova's shared input code uses Minecraft's `InputConstants` and a small compatibility helper for key polling, focus detection, window titles and optional legacy functions. The raw-mouse preference is a no-op on 26.3 because the game now manages relative mouse mode. Controller enumeration is reported as unavailable where the old GLFW controller API is absent.

## CI artifacts

Each successful matrix job uploads one JAR:

- `NovaClient-26.2`
- `NovaClient-26.3`

A successful CI build confirms compilation, packaging and the embedded Minecraft version metadata. It does not replace an in-game smoke test on each Minecraft version.

## Local build

The checked-in `gradle.properties` defaults to Minecraft 26.2. Use JDK 25 and Gradle 9.5.1, then run:

```sh
gradle --no-daemon clean build
```

The JAR is written to `build/libs/`.

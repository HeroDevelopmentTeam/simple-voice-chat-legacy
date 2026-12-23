# Simple Voice Chat Legacy (1.8.9)

Backport of [henkelmax/simple-voice-chat](https://github.com/henkelmax/simple-voice-chat) (`2.6.x/1.12.2` branch) to **Minecraft 1.8.9** for both **Forge 1.8.9** and **Legacy Fabric 1.8.9**.

## Compatibility

- **Mod Version:** `1.8.9-2.6.28`
- **Simple Voice Chat Protocol / Compatibility Version:** `20` (`2.6.x`)
- **API Version:** `2.6.27`
- **Target Minecraft Version:** `1.8.9` (Java 8 bytecode, classfile version 52)
- **Audio Backend:** Java Sound (`JavaSpeaker` / `MonoJavaSpeaker`) with bundled Opus (`opus4j` + relocated `Concentus`), RNNoise (`rnnoise4j`), LAME (`lame4j`), and Speex (`speex4j`).
- **Networking:**
  - Widens custom payload channel length from 20 to 64 characters on both C2S and S2C packets via Mixin so `voicechat:*` channels work in 1.8.9.
  - Handles custom payloads on the main thread after `PacketThreadUtil.checkThreadAndEnqueue` (Forge) / `NetworkThreadUtils.forceMainThread` (Fabric) using defensive buffer copies to avoid double-consumption bugs.
  - Accepts both `vc:<path>` and `voicechat:<path>` channel namespaces.
- **Server Support:** Compatible with Simple Voice Chat `2.6.x` servers/plugins supporting Minecraft 1.8.9 (compatibility version 20). Remember to expose UDP port `24454` (default) on the server.

## Project Structure

```
simple-voice-chat-legacy/
├── api/                 # Simple Voice Chat API (shared by Forge and Fabric)
├── common-resources/    # Shared 1.8.9 assets (xx_YY.lang casing, pack_format=1)
├── forge/               # Forge 1.8.9 subproject (Gradle 8.8 + Architectury/Essential Loom)
├── fabric/              # Legacy Fabric 1.8.9 subproject (Gradle 9.2.0 + Fabric Loom 1.15.5 + legacy-looming 1.15.3)
├── build.gradle         # Unified root build orchestrating :api, Forge, and Fabric
├── settings.gradle
└── gradle.properties
```

Forge and Fabric remain isolated Gradle builds internally so their Loom plugins do not conflict, while the root `build.gradle` provides a single entry point to clean and build everything into `build/libs/`.

## Building

Requires **JDK 21** to run Gradle and a **JDK 8** toolchain for compiling the Forge 1.8.9 target (Fabric compiles with `--release 8`).

### Build Both Loaders (Recommended)

```powershell
# Windows (PowerShell)
.\gradlew.bat build --no-daemon
```

```bash
# Linux / macOS
./gradlew build --no-daemon
```

Output JARs are copied to `build/libs/`:
- `build/libs/voicechat-forge-1.8.9-2.6.28.jar`
- `build/libs/voicechat-fabric-1.8.9-2.6.28.jar`

### Individual Tasks

- `./gradlew buildForge` — Build only Forge 1.8.9
- `./gradlew buildFabric` — Build only Legacy Fabric 1.8.9
- `./gradlew clean` — Clean `:api`, `forge/`, `fabric/`, and root `build/`

# Contributing to Hapsis

Build with JDK 25 and the Gradle wrapper. Run `bash gradlew build` on Unix-like systems or `gradlew.bat build` on Windows.

Open pull requests against `dev`. The `main` branch tracks releases.

In a Git checkout, run `bash gradlew build testmodClasses` to compile the library and development test mod, or `bash gradlew runTestmodClient` to try the sample blocks in Minecraft. Add `-PmcTarget=26.1.2` to either command to select another entry from [the Minecraft target catalog](gradle/minecraft-targets.json). Use `gradlew.bat` on Windows. The default target uses `build/` and `run/`. Other targets use separate build outputs under `out/minecraft/` and game directories under `run/targets/`.

Shared sources live under `src/`. The target catalog selects compatibility code under `versions/` for client platform calls, Fabric render events, and renderer registration in the test mod. Keep version-specific calls in those adapters so targets can share the interaction and rendering logic.

Describe the expected behavior and include steps to reproduce changes to interaction or rendering. For multiplayer reports, say what each client and the server observed.

Keep server-side interaction and state independent of rendering. Place common code in `src/main` and Minecraft client code in `src/client`. Check serialization and synchronization when changing stored state, and run `releaseArtifacts` when changing release packaging.

# Contributing to Hapsis

Build with JDK 25 and the Gradle wrapper. Run `bash gradlew build` on Unix-like systems or `gradlew.bat build` on Windows.

Open pull requests against `dev`. The `main` branch tracks releases.

In a Git checkout, run `bash gradlew testmodClasses` to compile the development test mod or `bash gradlew runTestmodClient` to try the sample blocks in Minecraft. Use `gradlew.bat` on Windows. The examples in `src/testmod` are available in the Git checkout. The library artifacts are built from `src/main` and `src/client`.

Describe the expected behavior and include steps to reproduce changes to interaction or rendering. For multiplayer reports, say what each client and the server observed.

Keep server-side interaction and state independent of rendering. Place common code in `src/main` and Minecraft client code in `src/client`. Check serialization and synchronization when changing stored state, and run `releaseArtifacts` when changing release packaging.

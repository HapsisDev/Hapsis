# Hapsis

Hapsis is a Fabric library for interactive parts on Minecraft blocks. Mods can attach controllers and hitboxes to parts, synchronize their state, and choose between Hapsis rendering and their own renderer.

## Install for Minecraft

Hapsis 1.0.0 targets Minecraft 26.1 with Java 25, Fabric Loader 0.20.1 or newer, and Fabric API 0.145.1+26.1 or newer for your Minecraft version.

Put `hapsis-1.0.0.jar` and Fabric API in the Fabric `mods` directory. Install Hapsis on both the server and the client for mods that use it in multiplayer. The library provides functionality to other mods.

## Use in a mod

For a Maven dependency, extract `hapsis-1.0.0-maven.zip` into a directory named `hapsis-maven` in your Fabric Loom project:

```groovy
repositories {
    maven {
        url = uri("hapsis-maven")
        content {
            includeGroup("grnk.hapsis")
        }
    }
}

dependencies {
    implementation "grnk.hapsis:hapsis:1.0.0"
}
```

For a local JAR, put it in your project's `libs` directory and use `implementation files("libs/hapsis-1.0.0.jar")` as the dependency. Put `"hapsis": ">=1.0.0"` inside your mod's `fabric.mod.json` `depends` object.

Start with the [developer guide](docs/integration.md). It links to the guides for interactions, state, item slots, client rendering, and troubleshooting. Match the runtime version when attaching `-sources.jar` or `-javadoc.jar` for IDE help.

## Build from source

Use JDK 25 and the included Gradle wrapper:

```sh
bash gradlew releaseArtifacts
```

- `build/libs/` contains the runtime, sources, and Javadoc JARs.
- `build/docs/javadoc/index.html` is the generated API reference entry point.
- `build/distributions/` contains the Maven repository ZIP and the public source ZIP.

Use `gradlew.bat releaseArtifacts` on Windows. See [CONTRIBUTING.md](CONTRIBUTING.md) for contribution and verification guidance.

## License

Hapsis uses [CC0 1.0 Universal](LICENSE).

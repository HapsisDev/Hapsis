# Hapsis

Hapsis is a Fabric library for interactive parts on Minecraft blocks. Mods can attach controllers and hitboxes to parts, synchronize their state, and choose between Hapsis rendering and their own renderer.

## Install for Minecraft

Hapsis 1.1.0 can be built for Minecraft 26.1, 26.1.1, 26.1.2, 26.2, 26.3, 26.4, and 26.4.1. Use Java 25, Fabric Loader 0.20.1 or newer, and the Fabric API version listed for your game in the [target catalog](gradle/minecraft-targets.json).

Put the Hapsis JAR for your Minecraft version and Fabric API in the Fabric `mods` directory. Choose a file with the matching Minecraft version in its name, such as `hapsis-1.1.0-mc26.1.jar` or `hapsis-1.1.0-mc26.4.1.jar`. Install the matching build on both the server and client for multiplayer.

## Use in a mod

For a Maven dependency, extract the release's `hapsis-1.1.0-maven.zip` into `hapsis-maven` in your Fabric Loom project. The archive includes every supported Minecraft variant and its sources and Javadoc. For Minecraft 26.1, use:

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
    implementation "grnk.hapsis:hapsis:1.1.0+mc26.1"
}
```

For other targets, use the corresponding Minecraft version suffix, for example `grnk.hapsis:hapsis:1.1.0+mc26.4.1`. For a local JAR, put the matching file in `libs` and declare it with `implementation files("libs/hapsis-1.1.0-mc26.1.jar")`, adjusting the filename for your target. Put `"hapsis": ">=1.1.0"` inside your mod's `fabric.mod.json` `depends` object.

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

To build for another Minecraft version in [the target catalog](gradle/minecraft-targets.json), run `bash gradlew -PmcTarget=26.1.2 releaseArtifacts`. Its artifacts are under `out/minecraft/26.1.2/`. Each local Maven ZIP contains the selected variant.

## License

Hapsis uses [CC0 1.0 Universal](LICENSE).

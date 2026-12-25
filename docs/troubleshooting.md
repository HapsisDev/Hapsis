# Troubleshooting and verification

## Setup and dependencies

| Symptom | What to check |
| --- | --- |
| Gradle cannot resolve `grnk.hapsis:hapsis` | Extract the Maven ZIP. The repository URL should point at the directory that directly contains `grnk/`. Check that the requested version exists under `grnk/hapsis/hapsis/`. |
| IDE can see classes but is missing tooltips | Use the matching `-sources.jar` or `-javadoc.jar` and refresh the project. For a manually attached runtime JAR, attach the documentation separately. |
| Minecraft reports a missing mod | Install the runtime JAR, Fabric Loader, and Fabric API for the same Minecraft version. Put Hapsis on both logical endpoints for multiplayer. |
| A dedicated server cannot load a client class | Check the consumer's common initializer and common classes for imports or initialization of `grnk.hapsis.client.api` or `net.minecraft.client`. Move renderer bindings to client code. |
| Gradle uses the wrong Java | Set the Gradle JVM and terminal Java to JDK 25. Check `bash gradlew --version`. |

## Part selection and rendering

- **The model is visible but use does nothing.** Toggle F8 and confirm the cursor picks the correct block and part. Check the vanilla selection shape, block-local coordinates, and registration in the common initializer. Test with both ends of the moving range.
- **The shape is far larger than the model.** A full block is 1 unit in Hapsis geometry. Divide model-grid units by 16. The vanilla selection shape can intentionally be wider than the exact Hapsis hitbox.
- **The part model is missing or drawn twice.** Check the extra model key and resource path. Confirm the client registered a renderer for the correct entity type. Put moving geometry in the separate model and keep the stationary geometry in the normal block model.
- **The part moves but the hitbox stays behind.** Use the same state key, units, axis, and pivot on both sides. Share the transform definition. If using visual interpolation, compare at a settled pose or remove interpolation for parts that must stay precisely clickable.
- **F8 makes the hitbox visible, but normal hover does not.** Check the resolved highlight style and whether it is `InteractionHighlight.NONE`. A transparent color or zero line width disables the corresponding component.

## State and multiplayer

- **A value resets on reopen.** Confirm that the block entity implements `IInteractionStateProvider` and uses a change callback. Its save and load methods must use the same data path. Transient booleans are deliberately skipped on disk.
- **One client sees the old value.** Check both clients are using the same mod versions, part IDs, and model registrations. Test a mutation from an active controller. A mutation outside that lifecycle is not automatically broadcast live.
- **A slot accepts no items.** Confirm the block entity provider is present, the filter accepts the held item, and the slot is empty. Retrieval requires an empty main hand.
- **A slot fails to drop its item.** Verify that the block entity calls `ItemSlotController.dropContents` for each slot in its server-side removal hook. Unloading a chunk is a save/load event.

## Checks for a consumer mod

1. Run the client and confirm a new block has the expected default values. Test each part independently.
2. Press, hold, release, and cancel a session where applicable. For a slider or valve, check both endpoints and resume after another interaction.
3. Check a dedicated server or LAN with two clients. Test live updates and a late observer who enters the chunk after the state changes.
4. For persistent fixtures, save and reopen the world. Check both the loaded value and subsequent updates.
5. For moving parts, check both ends of the motion with F8 and make sure vacant regions stop accepting clicks.
6. Rebuild the consumer distribution and check its runtime dependencies on an installation without development assets.

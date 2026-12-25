# Integrating Hapsis

Hapsis connects block-local hit shapes to controllers and state. Minecraft first selects a block; Hapsis then selects a part on it. A server controller changes state, and clients can use that state for visuals.

## Choose what to use

| Goal | Starting point |
| --- | --- |
| Add a button, toggle, dial, or slider | [Parts and controllers](interactions.md) |
| Store part values across world saves | [State and block entities](state-and-slots.md) |
| Let players insert and remove a visible item | [World item slots](state-and-slots.md#world-item-slots) |
| Move a model, customize outlines, or use your own renderer | [Client rendering](rendering.md) |
| Diagnose picking, save, or setup issues | [Troubleshooting](troubleshooting.md) |

## Add Hapsis to a Fabric project

Start with a Fabric Loom mod and JDK 25. Choose the Hapsis build for your Minecraft version from the [target catalog](../gradle/minecraft-targets.json). The [README](../README.md#use-in-a-mod) shows the Maven repository and local JAR alternatives. Extract the Maven archive and point Gradle at the directory containing `grnk/`. Keep the normal Minecraft, Fabric Loader, and Fabric API dependencies in your project.

When using a separate Hapsis mod JAR at runtime, declare it under your mod's `depends` in `fabric.mod.json`. Install the same Hapsis version on the client and server when using its interactions in multiplayer.

```json
{
  "depends": {
    "hapsis": ">=1.1.0"
  }
}
```

This fragment belongs inside your existing manifest with your other dependencies.

## Find API documentation in your IDE

- Use Gradle's Maven dependency when possible so the IDE can resolve both `-sources.jar` and `-javadoc.jar` for the same version. After refreshing Gradle, download or attach dependency sources and documentation if your IDE did not do so automatically.
- In IntelliJ IDEA, try **View → Quick Documentation** or `Ctrl+Q` in the default Windows and Linux keymap. For a manually added JAR, attach the matching sources or Javadoc JAR to the library.
- To read the HTML locally, extract the Javadoc JAR and open `index.html`. A source checkout can generate the same site with `bash gradlew javadoc` in `build/docs/javadoc/`.

The consumer API lives under `grnk.hapsis.api` and `grnk.hapsis.client.api`. Load client render API only on the physical client. Implementation classes and network payloads are outside the consumer API.

## Register a button

In your common Fabric initializer, register an `InteractionModel` for a block your mod already registered. A part ID is unique within its model. The coordinates are block-local, where 0 to 1 spans a full block.

```java
import grnk.hapsis.api.controller.builtin.ButtonController;
import grnk.hapsis.api.geometry.AABBShape;
import grnk.hapsis.api.interaction.InteractionModel;
import grnk.hapsis.api.interaction.InteractionPart;
import grnk.hapsis.api.interaction.InteractionRegistry;
import net.minecraft.world.level.block.Block;

public final class PanelInteractions {
    public static void register(Block panel) {
        var part = new InteractionPart(
                "button",
                new AABBShape(0.25, 0.5, 0.25, 0.75, 0.625, 0.75),
                new ButtonController()
        );
        InteractionRegistry.register(panel, new InteractionModel().addPart(part));
    }
}
```

Hapsis starts picking from Minecraft's targeted block. For movable parts, the block's selection shape should cover the full motion. Hapsis uses the exact part shape to resolve the hit, including shapes registered with `InteractionPart.withStatefulShape`.

At this point the button can receive interaction and update state. To make it visibly depress, either read its state in your own renderer or use the [optional part renderer](rendering.md#render-a-moving-button-cap).

## State and controllers

`IInteractionController` defines `canInteract`, `onStart`, `onUpdate`, `onEnd`, and `onCancel`. The server executes interaction callbacks. Use `context.state()` for part state and keep `canInteract` free of side effects, since the client also calls it.

Use `InteractionStates.get(level, pos, partId)` to read a part's state outside a controller. The default storage is in memory. For world-save persistence, implement `IInteractionStateProvider` on a block entity and return an `InteractionStateStorage` created with `this::setChanged`. Save and load the storage from `saveAdditional` and `loadAdditional`. Live snapshots cover state changed through interaction callbacks. Initial snapshots send existing state when a client receives the chunk.

Built-in controllers include `ButtonController`, `ToggleController`, `SliderController`, `LeverController`, `ValveController`, and `ItemSlotController`.

## Optional rendering

Register renderers from a client initializer. To use `InteractionPartRenderer`, register the moving model through Fabric's extra-model loading API. Pass the model key, part ID, and a transform callback. The callback receives synchronized state and a block-local matrix initialized to identity.

To rotate a model and its hitbox together, share one `PartRotation` definition. Pass `rotation.shape(restShape)` to `InteractionPart.withStatefulShape` and `rotation::apply` to the renderer. A custom renderer can read the same state through `InteractionStates`. F8 toggles the debug HUD and hitbox outlines by default.

## World item slots

`ItemSlotController` accepts one item from the main hand and returns a stored stack to an empty main hand. Its block entity must implement `IInteractionStateProvider`. Save the storage as described above and call `ItemSlotController.dropContents` for each slot on server-side removal.

`ItemSlotRenderer.Slot` associates a part ID with a local display transform. The renderer uses the native item model by default. Use `ItemSlotRenderer.registerAppearance` on the client to register a custom appearance for an item.

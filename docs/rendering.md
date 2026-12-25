# Client rendering and outlines

Hapsis interactions run without a custom renderer. Keep registration and controllers in common code. Register renderers, baked model keys, and highlight styles from a client initializer.

| Use case | Approach |
| --- | --- |
| Static block | Use an ordinary Minecraft block model. |
| Moving mechanical part | Use `InteractionPartRenderer` on a block entity, or read state in your own renderer. |
| Visible item slot | Use `ItemSlotRenderer` or draw the stored stack yourself. |
| Check hitbox alignment | Use F8. This also toggles the Hapsis debug HUD. |

## Render a moving button cap

1. Put the stationary base in the regular blockstate model.
2. Put the moving cap in a separate baked block model, in its resting pose and in the same block coordinates. Remove the cap from the static world model to avoid drawing it twice. An item model can combine both pieces in the resting pose.
3. Register the extra model and choose the part ID from the common interaction model.
4. Attach the renderer to the block entity type. That block entity can exist only as a render anchor, or it can also provide persistent interaction state.

The example assumes an existing fixture with a `button` part and a model at `assets/example/models/block/panel_cap.json`:

```java
import grnk.hapsis.client.api.render.InteractionPartAnimations;
import grnk.hapsis.client.api.render.InteractionPartRenderer;
import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.SimpleUnbakedExtraModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class PanelVisuals {
    private static final ExtraModelKey<BlockStateModel> CAP = ExtraModelKey.create(() -> "Panel cap");

    public static <T extends BlockEntity> void register(BlockEntityType<T> type) {
        var model = Identifier.fromNamespaceAndPath("example", "block/panel_cap");
        ModelLoadingPlugin.register(context -> context.addModel(
                CAP, SimpleUnbakedExtraModel.blockStateModel(model)
        ));
        BlockEntityRenderers.register(type, context -> new InteractionPartRenderer<>(
                CAP, "button", InteractionPartAnimations.buttonPress(0, -1 / 16F, 0)
        ));
    }
}
```

For multiple moving parts use the `InteractionPartRenderer(List<Part>)` constructor. Each `Part` binds its own model key, interaction ID, and local transform callback. That matrix starts at identity each extraction; positions and offsets use block units.

## Coordinate visuals with moving hitboxes

For rotations, share the local pivot, axis, and angle reader between the common shape and client renderer. The [wheel example](interactions.md#available-hit-shapes) does this with `PartRotation`. For a slider, derive one translation from state. Move the hitbox by that translation and call `pose.translate` with the same offset for the model.

`InteractionPartAnimations.smooth` converts a numeric target to a client-only visual transition at a configured speed. Its speed uses the same units as the supplied value per second; angles usually use degrees per second. The first sample starts at the synchronized target. Use interpolation where brief visual differences are acceptable. For a draggable part that must match its clickable shape exactly, use the synchronized value directly.

For a custom renderer, resolve `InteractionStates.get(level, pos, partId)` during render-state extraction and copy the needed values into your render state. Submit geometry from the extracted data. Perform controller and world mutations in server logic.

## Hover styles and vanilla outlines

`InteractionHighlights` resolves styles in this order: part, block, block registry namespace, default. Colors use ARGB. An alpha of zero makes a fill or outline transparent, and an outline width of zero disables the line.

```java
InteractionHighlights.registerPart(
        panelBlock, "button", new InteractionHighlight(0x4465B8FF, 0xFF80CDFF, 2.0F)
);
```

These classes are in `grnk.hapsis.client.api.render`. Use `InteractionHighlight.NONE` to hide the normal highlight for a targeted part. Use `InteractionOutlines.hideVanillaFor(block)` only when you want the vanilla contour hidden for the whole block type, including areas outside its interactive parts. This changes drawing only. For a visible body outline narrower than the picking sweep, a client integration can change the extracted outline geometry for its own block through Fabric's block-outline extraction event.

With F8 enabled, green marks the targeted part and yellow marks the other parts on the same block. The HUD reports the part ID, distance, and synchronized state. F8 can be rebound under **Options → Controls → Key Binds → Hapsis**.

## Render a stored item

```java
BlockEntityRenderers.register(rackEntityType, context -> new ItemSlotRenderer<>(List.of(
        new ItemSlotRenderer.Slot("left_slot", new Matrix4f().translation(0.25F, 0.375F, 0.5F).scale(0.45F)),
        new ItemSlotRenderer.Slot("right_slot", new Matrix4f().translation(0.75F, 0.375F, 0.5F).scale(0.45F))
)));
```

This snippet uses `ItemSlotRenderer`, `BlockEntityRenderers`, `List`, and JOML's `Matrix4f`. The part IDs must match the two controllers. The slot transform is block-local and locates the item display, independently of the slot's hitbox. The built-in renderer defaults to the vanilla item model.

To override an item in Hapsis slots, register an `ItemSlotRenderer.Icon` or `ItemSlotRenderer.Model` during client initialization. The override is associated with the item type and applies across slots; inventory rendering is unaffected. The appearance's transform is applied relative to each slot's transform. A stack-aware registration can return `null` to keep the normal model for some stacks. Register an item type only once.

Use a transform that fits the item in the available space. Verify both a flat-looking item and a block item, and check that a custom appearance renders consistently in different slots.

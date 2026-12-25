# Interaction parts and controllers

## Model and coordinates

Register one `InteractionModel` per block type in common initialization, after the block is registered. Add all interactive parts to that model. A part ID identifies the same part in the model, state storage, packets, and render bindings. Use stable IDs such as `left_button` or `slot`; renaming a part used in saved worlds requires a migration.

Shape coordinates are local to the block's lower corner. A full cube spans `(0, 0, 0)` to `(1, 1, 1)`. For geometry authored on a 16-pixel block grid, divide coordinates by 16. Ray origins and intersections used by `IInteractionShape` are block-local. `InteractionRaycaster.raycast` accepts world coordinates for a single candidate block and returns a world-space hit.

Keep these roles separate:

| Shape | Purpose |
| --- | --- |
| Minecraft selection shape | Allows the block to become the candidate under the cursor. Cover the sweep of a moving part. |
| Hapsis interaction shape | Resolves which part is under the cursor. This can move with the part state. |
| Physical collision | Determines what entities can walk through. The part hitbox does not change collision. |
| Render model | Determines what is drawn. Plan how the image tracks the hitbox for moving parts. |

## Available hit shapes

- `AABBShape` takes a Minecraft `AABB` or six block-local coordinates for an axis-aligned box.
- `OBBShape` rotates an AABB about a local pivot with a quaternion.
- `CompoundShape` checks child shapes and returns the nearest hit. It keeps the gaps between children open.
- `RotatedShape` rotates any supported interaction shape about a local pivot.

For a static part, call `new InteractionPart(id, shape, controller)`. For a moving part, use `InteractionPart.withStatefulShape`. Its factory is called on both sides, so build the result from state and keep it free of side effects. The no-context `shape()` accessor does not resolve current per-block state. Use `shape(level, pos)` for that.

This example builds a stateful wheel with a gap and returns the rotation so the client can reuse it in a renderer:

```java
import com.mojang.math.Axis;
import grnk.hapsis.api.controller.builtin.ValveController;
import grnk.hapsis.api.geometry.AABBShape;
import grnk.hapsis.api.geometry.CompoundShape;
import grnk.hapsis.api.interaction.InteractionPart;
import grnk.hapsis.api.interaction.PartRotation;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public final class WheelInteraction {
    public static final String PART = "wheel";
    public static final PartRotation ROTATION =
            new PartRotation(new Vec3(0.5, 0.75, 0.5), Axis.YP, ValveController.ANGLE_KEY);

    public static InteractionPart create() {
        var wheel = new CompoundShape(List.of(
                new AABBShape(0.2, 0.6875, 0.2, 0.8, 0.8125, 0.3),
                new AABBShape(0.2, 0.6875, 0.7, 0.8, 0.8125, 0.8),
                new AABBShape(0.2, 0.6875, 0.3, 0.3, 0.8125, 0.7),
                new AABBShape(0.7, 0.6875, 0.3, 0.8, 0.8125, 0.7)
        ));
        return InteractionPart.withStatefulShape(PART, ROTATION.shape(wheel), new ValveController());
    }
}
```

Add the returned part to a model. Use `WheelInteraction.ROTATION::apply` for the wheel model's transform. Its zero-angle model should match the four rest boxes.

## Built-in controllers

| Controller | State key and value | Input and result |
| --- | --- | --- |
| `ButtonController` | `STATE_KEY`, boolean `pressed` | Press sets true. Release or cancellation resets it. |
| `ToggleController` | `STATE_KEY`, boolean `enabled` | Each accepted press flips the value. Holding and releasing retain it. |
| `SliderController` | `VALUE_KEY`, double `value` | Drag horizontally by default; the constructor supports vertical drag and configurable bounds and sensitivity. Scroll also adjusts the value. Default range is 0 to 1. |
| `LeverController` | `ANGLE_KEY`, double `angle` in degrees | Vertical drag or scroll. The default range is -45 to 45; `continuous()` wraps a full turn. |
| `ValveController` | `ANGLE_KEY`, double `angle` in degrees | Horizontal drag. Default range is 0 to 360 with hard limits. Custom bounds are supported. |
| `ItemSlotController` | `STACK_KEY`, item stack `item_stack` | Insert one item into an empty slot; retrieve with an empty hand. Requires a block entity state provider. |

Read slider values through `value(state)` or normalized progress through `progress(state)`. Read a lever through `angle(state)` to apply its bound or wrapping policy. Controllers can be shared between parts if the controller instance keeps only configuration; per-part values belong in `InteractionState`.

## Session lifecycle

1. The client proposes a session for the part it picked. Treat `canInteract` as a query that can run on both sides. Use state and player data there without side effects.
2. The server independently checks the player's target, reach, permissions, and whether that part is occupied. It runs `onStart` for an accepted session.
3. While use is held, `onUpdate` runs with mouse and scroll deltas accepted by the server. The server limits accepted updates to one per tick; do not count on each captured mouse event getting its own callback.
4. `onEnd` handles a normal release. `onCancel` handles interruptions such as focus loss, invalid targets, a timeout, or disconnect. Reset temporary state in both callbacks when needed.

The built-in flow uses the main hand. `lockCamera` and `captureScroll` are client input policies for an active interaction. Neither changes camera orientation or position. Leave them at their defaults if a controller only handles clicks.

## Write a custom controller

This part cycles through four modes once per accepted press. Register it on a part instead of a built-in controller and read the mode from synchronized state in a renderer.

```java
import grnk.hapsis.api.controller.IInteractionController;
import grnk.hapsis.api.interaction.InteractionContext;

public final class ModeSelector implements IInteractionController {
    public static final String MODE = "mode";

    @Override
    public void onStart(InteractionContext context) {
        var state = context.state();
        double current = state.getDouble(MODE, 0);
        state.setDouble(MODE, (current + 1) % 4);
    }
}
```

If an operation affects the world or inventory, execute it in a server callback and validate its conditions there. Keep presentation in client code.

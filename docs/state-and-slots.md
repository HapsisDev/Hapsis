# State, persistence, and world item slots

## State lookup and value choices

Inside a controller, use `context.state()`. For a custom renderer or another caller, use `InteractionStates.get(level, pos, partId)` with the correct level. The server state is authoritative. On the client, use the value for presentation, availability checks, and client hit shapes.

- Doubles are useful for positions, normalized progress, and angles. Agree on one unit per key. Store finite values and supply a sensible fallback when reading.
- Booleans are useful for switches. Use `setTransientBoolean` for a flag that should be visible over the network but should not survive a world save.
- Item stacks preserve their components. Getters and setters copy stacks. To change a stored stack, write the updated value back through `setItemStack`. An empty stack removes the key.

Block-local state entries are keyed by level, position, and part ID. The in-memory fallback survives chunk unload on the same running server but is discarded when the block type changes or the level is discarded. It does not survive a server or world restart.

## Persistent storage on a block entity

Implement `IInteractionStateProvider` when a block needs to survive reloads. Keep one `InteractionStateStorage` per entity and call `setChanged` on mutation. Using a named child keeps Hapsis data separate from the entity's other save data.

```java
import grnk.hapsis.api.state.IInteractionStateProvider;
import grnk.hapsis.api.state.InteractionStateStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class StatefulPanelEntity extends BlockEntity implements IInteractionStateProvider {
    private final InteractionStateStorage parts = new InteractionStateStorage(this::setChanged);

    public StatefulPanelEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public InteractionStateStorage getInteractionStorage() {
        return parts;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        parts.save(output.child("hapsis_parts"));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        parts.load(input.childOrEmpty("hapsis_parts"));
    }
}
```

Register a matching block entity type and create it from your block on both sides. Keep the child name and part IDs stable across releases. Loading replaces the contents of the storage, so resolve a part's state at the point of use rather than keeping an old reference across reloads.

## Synchronization

- A client receiving a chunk gets initial snapshots for its registered parts that have stored values. A new part with no stored values starts with the defaults used by the reader.
- Hapsis sends the current part state when a valid interaction starts, changes its state during updates, and finishes. Clients already watching the block receive those live snapshots.
- Hapsis's initial snapshot follows the vanilla chunk data. Its state replication works with either storage backend. A block entity can use ordinary Minecraft update packets for unrelated fields independently.
- A mutation performed outside the interaction lifecycle, for example by a block tick or redstone logic, does not automatically get a live Hapsis broadcast. A later initial snapshot can still include the value. Do not use the library's internal networking classes as a public integration API.

## World item slots

1. Make the block entity persistent as shown above.
2. Give each slot a separate part ID and hitbox. Register `new ItemSlotController()` for any item, or supply a `Predicate<ItemStack>` to filter insertion. The filter sees a copy of a single item. Use a query that works on both sides.
3. On server-side block removal, drop and clear each slot through `ItemSlotController.dropContents`. Leave chunk unload to normal save/load handling.
4. Register `ItemSlotRenderer` on the client if the item should be visible, or read the stack yourself under `ItemSlotController.STACK_KEY`.

For example, a block with two slots can add the following override to the block entity class. The part IDs must match the registered model:

```java
@Override
public void preRemoveSideEffects(BlockPos pos, BlockState state) {
    if (getLevel() instanceof ServerLevel level) {
        var storage = getInteractionStorage();
        ItemSlotController.dropContents(level, pos, storage.get("left_slot"));
        ItemSlotController.dropContents(level, pos, storage.get("right_slot"));
    }
    super.preRemoveSideEffects(pos, state);
}
```

This override uses `net.minecraft.server.level.ServerLevel` and `grnk.hapsis.api.controller.builtin.ItemSlotController`. `dropContents` clears state as part of the operation so later calls for the same already empty slot do not drop a duplicate.

To verify a rack, insert a renamed item from a larger stack, confirm only one item was removed from the hand, and try inserting into the occupied slot. Retrieve with an empty main hand and verify the name is preserved. Reopen the world with an occupied slot to check persistence. With two clients, check that the observer sees the item and that only one player wins a simultaneous retrieval.

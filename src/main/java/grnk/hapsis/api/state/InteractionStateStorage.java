package grnk.hapsis.api.state;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * Owns all named part states for one block. Delegate to {@link #save} and {@link #load} to persist them.
 */
public final class InteractionStateStorage {

    private final Map<String, InteractionState> states =
            new HashMap<>();

    private final Runnable onChanged;

    /**
     * Creates storage with a callback for part-state mutations, typically {@code this::setChanged} in a block entity.
     */
    public InteractionStateStorage(Runnable onChanged) {
        this.onChanged = onChanged;
    }

    public InteractionStateStorage() {
        this(() -> {});
    }

    /**
     * Gets or creates the state for the given model-local part ID.
     */
    public InteractionState get(String partId) {
        return states.computeIfAbsent(
                partId,
                id -> new InteractionState(onChanged)
        );
    }

    /**
     * Visits existing part states. Do not add or remove parts from this storage during the visit.
     */
    public void forEach(BiConsumer<String, InteractionState> action) {
        states.forEach(action);
    }

    /**
     * Saves the named parts and their persistent values to the supplied output.
     */
    public void save(ValueOutput output) {
        var list = output.childrenList("parts");

        states.forEach((id, state) -> {
            var entry = list.addChild();

            entry.putString("id", id);
            state.save(entry);
        });
    }

    /**
     * Replaces the stored parts with saved data without notifying the change callback.
     */
    public void load(ValueInput input) {
        states.clear();

        for (var entry : input.childrenListOrEmpty("parts")) {
            String id = entry.getStringOr("id", "");

            if (!id.isEmpty()) {
                get(id).load(entry);
            }
        }
    }
}

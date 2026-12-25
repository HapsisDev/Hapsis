package grnk.hapsis.api.interaction;

import java.util.*;

/**
 * An ordered set of named interaction parts for one block type.
 */
public class InteractionModel {
    private final Map<String, InteractionPart> parts =
            new LinkedHashMap<>();

    /**
     * Adds a part and returns this model for chaining.
     *
     * @throws IllegalArgumentException if the part ID already exists
     */
    public InteractionModel addPart(InteractionPart part) {
        if (parts.putIfAbsent(part.id(), part) != null) {
            throw new IllegalArgumentException(
                    "Duplicate part ID: " + part.id()
            );
        }

        return this;
    }

    /**
     * Finds a part by its model-local identifier.
     */
    public Optional<InteractionPart> getPart(String id) {
        return Optional.ofNullable(parts.get(id));
    }

    /**
     * Returns a read-only view in registration order.
     */
    public Collection<InteractionPart> getParts() {
        return Collections.unmodifiableCollection(
                parts.values()
        );
    }
}

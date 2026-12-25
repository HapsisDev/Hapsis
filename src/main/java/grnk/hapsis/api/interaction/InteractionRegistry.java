package grnk.hapsis.api.interaction;

import net.minecraft.world.level.block.Block;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Registers interaction models shared by the client and server. Register models during common initialization.
 */
public final class InteractionRegistry {

    private static final Map<Block, InteractionModel> MODELS =
            new HashMap<>();

    private InteractionRegistry() {
    }

    /**
     * Registers a model for an already registered block type.
     *
     * @throws IllegalStateException if the block already has a model
     */
    public static void register(
            Block block,
            InteractionModel model
    ) {
        Objects.requireNonNull(block);
        Objects.requireNonNull(model);

        if (MODELS.putIfAbsent(block, model) != null) {
            throw new IllegalStateException(
                    "Interaction model already registered for " + block
            );
        }
    }

    /**
     * Returns the model registered for the block type, if present.
     */
    public static Optional<InteractionModel> get(Block block) {
        return Optional.ofNullable(MODELS.get(block));
    }

    /**
     * Returns whether the block type has a registered model.
     */
    public static boolean contains(Block block) {
        return MODELS.containsKey(block);
    }
}

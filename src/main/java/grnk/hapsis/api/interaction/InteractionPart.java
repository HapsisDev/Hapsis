package grnk.hapsis.api.interaction;

import grnk.hapsis.api.controller.IInteractionController;
import grnk.hapsis.api.geometry.IInteractionShape;
import grnk.hapsis.api.state.InteractionState;
import grnk.hapsis.api.state.InteractionStates;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * A uniquely named part with a block-local hit shape and a controller.
 * Keep the ID stable when part state is saved to disk or used in a renderer.
 *
 * @param id the model-local ID used for state and renderer bindings
 * @param shape the part's interaction shape
 * @param controller the controller used when the part is targeted
 */
public record InteractionPart (
    String id,
    IInteractionShape shape,
    IInteractionController controller
) {
    public InteractionPart {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(shape, "shape");
        Objects.requireNonNull(controller, "controller");

        if (id.isBlank()) {
            throw new IllegalArgumentException(
                    "Part ID cannot be empty"
            );
        }
    }

    /**
     * Creates a part whose hit shape is derived from its current state. The factory may run on either side
     * and should be deterministic and free of side effects. For moving parts, the block's vanilla selection
     * shape should cover their full motion.
     */
    public static InteractionPart withStatefulShape(
            String id, Function<InteractionState, ? extends IInteractionShape> shapeFactory,
            IInteractionController controller
    ) {
        return new InteractionPart(id, new StatefulShape(shapeFactory), controller);
    }

    /**
     * Resolves the hit shape for this block instance. Use this overload for stateful parts.
     */
    public IInteractionShape shape(Level level, BlockPos pos) {
        if (shape instanceof StatefulShape stateful) {
            return stateful.resolve(InteractionStates.get(level, pos, id));
        }
        return shape;
    }

    private record StatefulShape(Function<InteractionState, ? extends IInteractionShape> factory)
            implements IInteractionShape {
        private StatefulShape {
            Objects.requireNonNull(factory, "shapeFactory");
        }

        private IInteractionShape resolve(InteractionState state) {
            return Objects.requireNonNull(factory.apply(state), "resolved shape");
        }

        @Override
        public Optional<Vec3> raycast(Vec3 start, Vec3 end) {
            return resolve(new InteractionState()).raycast(start, end);
        }
    }
}

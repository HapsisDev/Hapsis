package grnk.hapsis.api.interaction;

import com.mojang.math.Axis;
import grnk.hapsis.api.geometry.IInteractionShape;
import grnk.hapsis.api.geometry.RotatedShape;
import grnk.hapsis.api.state.InteractionState;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

import java.util.Objects;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;

/**
 * A block-local rotation that can drive both a moving hit shape and its visual model.
 *
 * @param pivot the rotation center in block coordinates
 * @param axis the rotation axis
 * @param angleDegrees reads the rotation angle in degrees from the part state
 */
public record PartRotation(Vec3 pivot, Axis axis, ToDoubleFunction<InteractionState> angleDegrees) {
    public PartRotation {
        Objects.requireNonNull(pivot, "pivot");
        Objects.requireNonNull(axis, "axis");
        Objects.requireNonNull(angleDegrees, "angleDegrees");
    }

    /**
     * Creates a rotation that reads the named double from state and defaults to zero degrees.
     */
    public PartRotation(Vec3 pivot, Axis axis, String angleKey) {
        this(pivot, axis, state -> state.getDouble(angleKey, 0));
        Objects.requireNonNull(angleKey, "angleKey");
    }

    /**
     * Returns a shape factory that rotates the supplied rest shape for the current state.
     */
    public Function<InteractionState, IInteractionShape> shape(IInteractionShape shape) {
        Objects.requireNonNull(shape, "shape");
        return state -> new RotatedShape(shape, pivot, rotation(state));
    }

    /**
     * Appends the resolved rotation to the given block-local render matrix.
     */
    public void apply(InteractionState state, Matrix4f transform) {
        transform.rotateAround(rotation(state), (float) pivot.x, (float) pivot.y, (float) pivot.z);
    }

    private Quaternionf rotation(InteractionState state) {
        return axis.rotationDegrees((float) (angleDegrees.applyAsDouble(state) % 360.0));
    }
}

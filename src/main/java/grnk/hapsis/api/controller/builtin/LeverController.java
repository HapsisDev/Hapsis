package grnk.hapsis.api.controller.builtin;

import grnk.hapsis.api.controller.IInteractionController;
import grnk.hapsis.api.interaction.InteractionContext;
import grnk.hapsis.api.interaction.InteractionInput;
import grnk.hapsis.api.state.InteractionState;

import java.util.function.DoubleUnaryOperator;

/**
 * A retained angle driven by vertical mouse movement and the scroll wheel while the part is used.
 */
public class LeverController implements IInteractionController {
    /**
     * The stored angle in degrees.
     */
    public static final String ANGLE_KEY = "angle";
    private final DoubleUnaryOperator constrainAngle;

    /**
     * Creates a lever with an inclusive range from -45 to 45 degrees.
     */
    public LeverController() {
        this(-45, 45);
    }

    /**
     * Creates a lever with finite, increasing angle bounds in degrees.
     */
    public LeverController(double minAngle, double maxAngle) {
        if (!Double.isFinite(minAngle) || !Double.isFinite(maxAngle) || minAngle >= maxAngle) {
            throw new IllegalArgumentException("Angle range must be finite and increasing");
        }
        this.constrainAngle = angle -> Math.clamp(angle, minAngle, maxAngle);
    }

    private LeverController(DoubleUnaryOperator constrainAngle) {
        this.constrainAngle = constrainAngle;
    }

    /**
     * Creates a lever that wraps in either direction in the range [0, 360) degrees.
     */
    public static LeverController continuous() {
        return new LeverController(angle -> {
            double wrapped = angle % 360;
            return wrapped < 0 ? wrapped + 360 : wrapped;
        });
    }

    /**
     * Returns the stored angle after applying this lever's bounds or wrapping policy.
     */
    public double angle(InteractionState state) {
        return constrainAngle.applyAsDouble(state.getDouble(ANGLE_KEY, 0));
    }

    @Override
    public boolean lockCamera(InteractionContext context) {
        return true;
    }

    @Override
    public boolean captureScroll(InteractionContext context) {
        return true;
    }

    @Override
    public void onUpdate(InteractionContext context, InteractionInput input) {
        double delta = -input.mouseDeltaY() * 0.5 + input.scrollDelta() * 5.0;
        if (delta == 0) {
            return;
        }

        var state = context.state();
        state.setDouble(ANGLE_KEY, constrainAngle.applyAsDouble(angle(state) + delta));
    }
}

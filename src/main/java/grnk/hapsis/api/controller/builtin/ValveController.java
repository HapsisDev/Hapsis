package grnk.hapsis.api.controller.builtin;

import grnk.hapsis.api.controller.IInteractionController;
import grnk.hapsis.api.interaction.InteractionContext;
import grnk.hapsis.api.interaction.InteractionInput;

import java.util.function.DoubleUnaryOperator;

/**
 * A retained angle driven by horizontal mouse movement while the part is used.
 */
public class ValveController implements IInteractionController {
    /**
     * The stored angle in degrees.
     */
    public static final String ANGLE_KEY = "angle";
    private final DoubleUnaryOperator constrainAngle;

    /**
     * Creates a valve with an inclusive range from 0 to 360 degrees.
     */
    public ValveController() {
        this(0.0, 360.0);
    }

    /**
     * Creates a valve with finite, increasing angle bounds in degrees.
     */
    public ValveController(double minAngle, double maxAngle) {
        if (!Double.isFinite(minAngle) || !Double.isFinite(maxAngle) || minAngle >= maxAngle) {
            throw new IllegalArgumentException("Angle range must be finite and increasing");
        }
        this.constrainAngle = angle -> Math.clamp(angle, minAngle, maxAngle);
    }

    @Override
    public boolean lockCamera(InteractionContext context) {
        return true;
    }

    @Override
    public void onUpdate(InteractionContext context, InteractionInput input) {
        if (input.mouseDeltaX() == 0) {
            return;
        }

        var state = context.state();
        double angle = constrainAngle.applyAsDouble(
                state.getDouble(ANGLE_KEY, 0) + input.mouseDeltaX() * 0.5
        );
        state.setDouble(ANGLE_KEY, angle);
    }
}

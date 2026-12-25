package grnk.hapsis.api.controller.builtin;

import grnk.hapsis.api.controller.IInteractionController;
import grnk.hapsis.api.interaction.InteractionContext;
import grnk.hapsis.api.interaction.InteractionInput;
import grnk.hapsis.api.state.InteractionState;

/**
 * Adjusts a bounded value using a mouse axis and the scroll wheel. Retains the value after use.
 */
public class SliderController implements IInteractionController {
    /**
     * The stored double value. Its default is the lower bound.
     */
    public static final String VALUE_KEY = "value";

    private final double minValue;
    private final double maxValue;
    private final double sensitivity;
    private final Axis axis;

    /**
     * The mouse axis used for dragging the slider.
     */
    public enum Axis {
        HORIZONTAL,
        VERTICAL
    }

    /**
     * Creates a horizontal slider with an inclusive range from 0 to 1.
     */
    public SliderController() {
        this(0.0, 1.0);
    }

    /**
     * Creates a horizontal slider with custom bounds and the default sensitivity of 0.005 units per mouse delta.
     */
    public SliderController(double minValue, double maxValue) {
        this(minValue, maxValue, Axis.HORIZONTAL, 0.005);
    }

    /**
     * Creates a slider with a configured range, drag axis, and positive sensitivity.
     * A positive scroll step adds ten times the sensitivity.
     *
     * @throws IllegalArgumentException if the bounds or sensitivity are invalid
     */
    public SliderController(
            double minValue,
            double maxValue,
            Axis axis,
            double sensitivity
    ) {
        if (!Double.isFinite(minValue)
                || !Double.isFinite(maxValue)
                || minValue >= maxValue) {
            throw new IllegalArgumentException(
                    "Value range must be finite and increasing"
            );
        }

        if (!Double.isFinite(sensitivity) || sensitivity <= 0) {
            throw new IllegalArgumentException(
                    "Sensitivity must be finite and positive"
            );
        }

        this.minValue = minValue;
        this.maxValue = maxValue;
        this.axis = java.util.Objects.requireNonNull(axis);
        this.sensitivity = sensitivity;
    }

    /**
     * Returns the current value clamped to the configured range.
     */
    public double value(InteractionState state) {
        return Math.clamp(
                state.getDouble(VALUE_KEY, minValue),
                minValue,
                maxValue
        );
    }

    /**
     * Returns the normalized position from 0 at the lower bound to 1 at the upper bound.
     */
    public double progress(InteractionState state) {
        return (value(state) - minValue) / (maxValue - minValue);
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
    public void onUpdate(
            InteractionContext context,
            InteractionInput input
    ) {
        double mouseDelta = switch (axis) {
            case HORIZONTAL -> input.mouseDeltaX();
            case VERTICAL -> -input.mouseDeltaY();
        };

        double delta = mouseDelta * sensitivity
                + input.scrollDelta() * sensitivity * 10.0;

        if (delta == 0) {
            return;
        }

        var state = context.state();

        state.setDouble(
                VALUE_KEY,
                Math.clamp(
                        value(state) + delta,
                        minValue,
                        maxValue
                )
        );
    }
}

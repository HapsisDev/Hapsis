package grnk.hapsis.client.api.render;

import grnk.hapsis.api.controller.builtin.ButtonController;
import grnk.hapsis.api.state.InteractionState;
import org.joml.Matrix4f;

import java.util.WeakHashMap;
import java.util.function.BiConsumer;
import java.util.function.ObjDoubleConsumer;
import java.util.function.ToDoubleFunction;

/**
 * Client-side helpers that derive visual motion from synchronized values without changing interaction state.
 */
public final class InteractionPartAnimations {
    private InteractionPartAnimations() {
    }

    /**
     * Creates a transform that smoothly translates a button by the supplied block-local offset while pressed.
     */
    public static BiConsumer<InteractionState, Matrix4f> buttonPress(float x, float y, float z) {
        return smooth(state -> state.getBoolean(ButtonController.STATE_KEY, false) ? 1 : 0,
                12, (transform, progress) -> {
                    float offset = (float) progress;
                    transform.translate(x * offset, y * offset, z * offset);
                });
    }

    /**
     * Creates a visual transform that approaches a target at {@code unitsPerSecond}. The first sample starts
     * at the current target. This interpolation is for rendering, so moving hitboxes should use authoritative
     * state rather than the interpolated value.
     */
    public static BiConsumer<InteractionState, Matrix4f> smooth(
            ToDoubleFunction<InteractionState> target, double unitsPerSecond, ObjDoubleConsumer<Matrix4f> apply
    ) {
        if (!Double.isFinite(unitsPerSecond) || unitsPerSecond <= 0) {
            throw new IllegalArgumentException("Animation speed must be finite and positive");
        }

        var samples = new WeakHashMap<InteractionState, Sample>();
        return (state, transform) -> {
            long now = System.nanoTime();
            double nextTarget = target.applyAsDouble(state);
            var sample = samples.computeIfAbsent(state, key -> new Sample(nextTarget, now));
            double maxStep = (now - sample.time) * 1e-9 * unitsPerSecond;
            sample.value += Math.clamp(sample.target - sample.value, -maxStep, maxStep);
            sample.target = nextTarget;
            sample.time = now;
            apply.accept(transform, sample.value);
        };
    }

    private static final class Sample {
        private double value;
        private double target;
        private long time;

        private Sample(double target, long time) {
            this.value = target;
            this.target = target;
            this.time = time;
        }
    }
}

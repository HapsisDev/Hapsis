package grnk.hapsis.api.interaction;

/**
 * Mouse and wheel movement accumulated for a session update.
 *
 * @param mouseDeltaX horizontal mouse delta
 * @param mouseDeltaY vertical mouse delta
 * @param scrollDelta vertical scroll delta
 */
public record InteractionInput(
        double mouseDeltaX,
        double mouseDeltaY,
        double scrollDelta
) {
}

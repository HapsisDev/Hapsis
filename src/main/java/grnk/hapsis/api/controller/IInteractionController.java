package grnk.hapsis.api.controller;

import grnk.hapsis.api.interaction.InteractionContext;
import grnk.hapsis.api.interaction.InteractionInput;

/**
 * Behavior for a registered interaction part.
 * The client performs an eligibility check and captures input. The logical server validates the target
 * and calls the lifecycle methods. Keep per-block values in {@link InteractionContext#state()}
 * so one controller can serve many blocks.
 */
public interface IInteractionController {
    /**
     * Checks whether a session may start. Both sides may call this method, so it should have no side effects.
     */
    default boolean canInteract(InteractionContext context) {
        return true;
    }

    /**
     * Runs on the server after it accepts a new session for the part.
     */
    default void onStart(InteractionContext context) {}

    /**
     * Processes an accepted server input update while the session is active. Updates are limited to one per server tick.
     */
    default void onUpdate(InteractionContext context, InteractionInput input) {}

    /**
     * Runs on the server when the player releases use and the session ends normally.
     */
    default void onEnd(InteractionContext context) {}

    /**
     * Runs on the server when a session is interrupted. Clear any temporary state that must not survive cancellation.
     */
    default void onCancel(InteractionContext context) {}

    /**
     * Returns whether to suppress vanilla mouse look on the client during use.
     */
    default boolean lockCamera(InteractionContext context) {
        return false;
    }

    /**
     * Returns whether to consume vertical scrolling on the client during use.
     */
    default boolean captureScroll(InteractionContext context) {
        return false;
    }
}

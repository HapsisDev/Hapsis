package grnk.hapsis.api.controller.builtin;

import grnk.hapsis.api.controller.IInteractionController;
import grnk.hapsis.api.interaction.InteractionContext;

/**
 * A toggle that flips its boolean once per accepted press and retains the result after release.
 */
public class ToggleController implements IInteractionController {
    /**
     * The boolean state key. Use {@code false} as the default when reading it.
     */
    public static final String STATE_KEY = "enabled";

    @Override
    public void onStart(InteractionContext context) {
        var state = context.state();
        state.setBoolean(STATE_KEY, !state.getBoolean(STATE_KEY, false));
    }
}

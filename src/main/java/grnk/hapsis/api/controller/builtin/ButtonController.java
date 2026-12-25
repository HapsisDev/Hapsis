package grnk.hapsis.api.controller.builtin;

import grnk.hapsis.api.controller.IInteractionController;
import grnk.hapsis.api.interaction.InteractionContext;

/**
 * A momentary switch. Sets the pressed flag on start and clears it on release or cancellation.
 */
public class ButtonController implements IInteractionController {
    /**
     * The boolean state key. Use {@code false} as the default when reading it.
     */
    public static final String STATE_KEY = "pressed";

    @Override
    public void onStart(InteractionContext context) {
        context.state().setBoolean(STATE_KEY, true);
    }

    @Override
    public void onEnd(InteractionContext context) {
        context.state().setBoolean(STATE_KEY, false);
    }

    @Override
    public void onCancel(InteractionContext context) {
        context.state().setBoolean(STATE_KEY, false);
    }
}

package grnk.hapsis.client.input;

import grnk.hapsis.api.interaction.InteractionContext;
import grnk.hapsis.api.interaction.InteractionInput;
import grnk.hapsis.client.compat.ClientUi;
import grnk.hapsis.client.interaction.InteractionManager;
import net.minecraft.client.Minecraft;

public final class InteractionInputHandler {

    private static double mouseDeltaX;
    private static double mouseDeltaY;
    private static double scrollDelta;

    private InteractionInputHandler() {}

    public static boolean handleMouseMovement(
            Minecraft client, double dx, double dy
    ) {
        var context = getInputContext(client);

        if (context == null) return false;

        mouseDeltaX += dx;
        mouseDeltaY += dy;

        return context.part().controller().lockCamera(context);
    }

    public static boolean handleScroll(
            Minecraft client, double delta
    ) {
        var context = getInputContext(client);

        if (context == null) return false;

        scrollDelta += delta;

        return context.part().controller().captureScroll(context);
    }

    private static InteractionContext getInputContext(
            Minecraft client
    ) {
        if (client.player == null
                || client.level == null
                || ClientUi.hasScreen(client)
                || ClientUi.hasOverlay(client)
                || !client.isWindowActive()
                || !client.mouseHandler.isMouseGrabbed()
                || !client.options.keyUse.isDown()) {
            return null;
        }

        return InteractionManager.getActiveContext()
                .filter(context ->
                        context.player() == client.player
                                && context.level() == client.level)
                .orElse(null);
    }

    public static InteractionInput consume() {
        var input = new InteractionInput(
                mouseDeltaX,
                mouseDeltaY,
                scrollDelta
        );

        clear();

        return input;
    }

    public static void clear() {
        mouseDeltaX = 0;
        mouseDeltaY = 0;
        scrollDelta = 0;
    }
}

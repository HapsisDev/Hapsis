package grnk.hapsis.client.interaction;

import grnk.hapsis.api.interaction.InteractionContext;
import grnk.hapsis.api.interaction.InteractionInput;
import grnk.hapsis.client.compat.ClientUi;
import grnk.hapsis.client.input.InteractionInputHandler;
import grnk.hapsis.client.picking.InteractionPicker;
import grnk.hapsis.internal.network.payload.InteractionPayload;
import grnk.hapsis.internal.network.payload.InteractionStatusPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;

import java.util.Optional;

public final class InteractionManager {

    private static InteractionContext activeContext;
    private static boolean useChecked;

    private static long nextSessionId = 0;
    private static long activeSessionId = 0;

    private static boolean confirmed = false;
    private static int waitingTicks = 0;

    private InteractionManager() {}

    public static void tick(Minecraft client) {
        boolean isDown = client.options.keyUse.isDown();

        if (!isDown) {
            useChecked = false;
        }

        if (client.player == null
                || client.level == null
                || ClientUi.hasScreen(client)
                || !client.isWindowActive()) {
            cancel();
            return;
        }

        if (activeContext == null) {
            return;
        }

        if (activeContext.level() != client.level
                || activeContext.player() != client.player) {
            cancel();
            return;
        }

        if (isDown) {
            update();
        } else {
            end();
        }
    }

    public static boolean handleUse(Minecraft client) {
        if (activeContext != null) {
            return true;
        }

        if (!ClientPlayNetworking.canSend(
                InteractionPayload.TYPE)) {
            return false;
        }

        if (useChecked) {
            return false;
        }

        useChecked = true;

        if (client.player == null
                || client.level == null
                || ClientUi.hasScreen(client)
                || client.player.isSpectator()) {
            return false;
        }

        InteractionPicker.update(client);

        var hit = InteractionPicker.getCurrentHit().orElse(null);

        if (hit == null) {
            return false;
        }

        var context = new InteractionContext(
                client.level,
                client.player,
                InteractionHand.MAIN_HAND,
                hit
        );

        var controller = hit.part().controller();

        if (!controller.canInteract(context)) {
            return false;
        }

        InteractionInputHandler.clear();
        activeContext = context;
        activeSessionId = ++nextSessionId;

        confirmed = false;
        waitingTicks = 0;

        send(context, InteractionPayload.START);

        return true;
    }

    private static void update() {
        if (!confirmed) {
            if (++waitingTicks > 60) {
                cancel();
            }

            return;
        }

        send(
                activeContext,
                InteractionPayload.UPDATE,
                InteractionInputHandler.consume()
        );
    }

    private static void end() {
        if (activeContext == null) return;

        send(activeContext, InteractionPayload.END);

        clearLocal();
    }

    public static void cancel() {
        if (activeContext == null) return;

        send(activeContext, InteractionPayload.CANCEL);

        clearLocal();
    }

    public static boolean isInteracting() {
        return activeContext != null;
    }

    public static Optional<InteractionContext> getActiveContext() {
        return Optional.ofNullable(activeContext);
    }

    private static void send(
            InteractionContext context,
            int action,
            InteractionInput input
    ) {
        if (!ClientPlayNetworking.canSend(
                InteractionPayload.TYPE)) {
            return;
        }

        ClientPlayNetworking.send(
                new InteractionPayload(
                        activeSessionId,
                        action,
                        context.blockPos(),
                        context.part().id(),
                        input.mouseDeltaX(),
                        input.mouseDeltaY(),
                        input.scrollDelta()
                )
        );
    }

    private static void send(
            InteractionContext context,
            int action
    ) {
        send(
                context,
                action,
                new InteractionInput(0, 0, 0)
        );
    }

    public static void handleStatus(
            InteractionStatusPayload payload
    ) {
        if (activeContext == null) return;

        if (activeSessionId != payload.sessionId()) return;

        switch (payload.status()) {
            case InteractionStatusPayload.ACCEPTED -> {
                confirmed = true;
                waitingTicks = 0;
            }

            case InteractionStatusPayload.REJECTED,
                 InteractionStatusPayload.CLOSED -> {
                clearLocal();
            }
        }
    }

    private static void clearLocal() {
        activeContext = null;
        activeSessionId = 0;

        confirmed = false;
        waitingTicks = 0;

        InteractionInputHandler.clear();
    }
}

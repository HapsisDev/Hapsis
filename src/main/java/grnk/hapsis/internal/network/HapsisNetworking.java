package grnk.hapsis.internal.network;

import grnk.hapsis.internal.interaction.ServerInteractionManager;
import grnk.hapsis.internal.network.payload.InteractionPayload;
import grnk.hapsis.internal.network.payload.InteractionStatePayload;
import grnk.hapsis.internal.network.payload.InteractionStatusPayload;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

public final class HapsisNetworking {

    public static void init() {

        PayloadTypeRegistry.serverboundPlay().register(
                InteractionPayload.TYPE,
                InteractionPayload.CODEC
        );

        PayloadTypeRegistry.clientboundPlay().register(
                InteractionStatusPayload.TYPE,
                InteractionStatusPayload.CODEC
        );

        PayloadTypeRegistry.clientboundPlay().register(
                InteractionStatePayload.TYPE,
                InteractionStatePayload.CODEC
        );

        ServerPlayNetworking.registerGlobalReceiver(
                InteractionPayload.TYPE,
                (payload, context) ->
                        ServerInteractionManager.handle(
                                context.player(),
                                payload
                        )
        );

        ServerTickEvents.END_SERVER_TICK.register(
                server -> ServerInteractionManager.tick()
        );

        ServerPlayConnectionEvents.DISCONNECT.register(
                (handler, server) ->
                        ServerInteractionManager.finish(
                                handler.player,
                                true,
                                false
                        )
        );


    }
}
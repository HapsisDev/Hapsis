package grnk.hapsis.client.network;

import grnk.hapsis.api.interaction.InteractionRegistry;
import grnk.hapsis.api.state.InteractionStates;
import grnk.hapsis.client.interaction.InteractionManager;
import grnk.hapsis.internal.network.payload.InteractionStatePayload;
import grnk.hapsis.internal.network.payload.InteractionStatusPayload;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.ChunkPos;

public final class HapsisClientNetworking {

    public static void init() {
        ClientChunkEvents.CHUNK_LOAD.register((level, chunk) -> {
            if (chunk != null) {
                InteractionStates.removeChunk(level, chunk.getPos());
            }
        });
        ClientChunkEvents.CHUNK_UNLOAD.register(
                (level, chunk) -> InteractionStates.removeChunk(level, chunk.getPos())
        );

        ClientPlayNetworking.registerGlobalReceiver(
                InteractionStatusPayload.TYPE,
                (payload, context) ->
                        InteractionManager.handleStatus(payload)
        );

        ClientPlayNetworking.registerGlobalReceiver(
                InteractionStatePayload.TYPE,
                (payload, context) ->
                        handleState(payload, context.client())
        );
    }

    private static void handleState(
            InteractionStatePayload payload,
            Minecraft client
    ) {
        if (client.level == null) return;

        var level = client.level;

        if (!level.dimension().identifier().toString()
                .equals(payload.dimension())) {
            return;
        }

        var chunkPos = ChunkPos.containing(payload.pos());
        var chunk = level.getChunkSource().getChunkNow(chunkPos.x(), chunkPos.z());
        if (chunk == null) return;

        var block = chunk.getBlockState(payload.pos()).getBlock();

        var blockId = BuiltInRegistries.BLOCK.getKey(block);

        if (blockId == null
                || !blockId.toString().equals(payload.blockId())) {
            return;
        }

        var model = InteractionRegistry.get(block);

        if (model.isEmpty()
                || model.get().getPart(payload.partId()).isEmpty()) {
            return;
        }

        var state = InteractionStates.get(
                level,
                payload.pos(),
                payload.partId()
        );

        state.applySnapshot(payload.values());
    }
}

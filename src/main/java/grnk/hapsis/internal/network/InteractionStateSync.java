package grnk.hapsis.internal.network;

import grnk.hapsis.api.interaction.InteractionContext;
import grnk.hapsis.api.interaction.InteractionRegistry;
import grnk.hapsis.api.state.InteractionState;
import grnk.hapsis.api.state.InteractionStates;
import grnk.hapsis.internal.network.payload.InteractionStatePayload;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.LevelChunk;

public final class InteractionStateSync {

    private InteractionStateSync() {}

    public static void broadcast(InteractionContext context) {
        broadcast(context, null);
    }

    public static void broadcast(
            InteractionContext context,
            ServerPlayer excludedPlayer
    ) {
        if (!(context.level() instanceof ServerLevel level)) {
            return;
        }

        var pos = context.blockPos();

        if (!level.hasChunkAt(pos)) return;

        var block = level.getBlockState(pos).getBlock();
        var payload = createPayload(level, pos, block, context.part().id(), context.state());
        if (payload == null) return;

        for (var player : PlayerLookup.tracking(level, pos)) {
            if (player != excludedPlayer && canSend(player)) {
                ServerPlayNetworking.send(player, payload);
            }
        }
    }

    public static void sendInitial(ServerPlayer player, ServerLevel level, LevelChunk chunk) {
        if (!canSend(player)) return;

        InteractionStates.forEachInChunk(chunk, (pos, storage) -> {
            var block = chunk.getBlockState(pos).getBlock();
            var model = InteractionRegistry.get(block).orElse(null);
            if (model == null) return;

            storage.forEach((partId, state) -> {
                if (model.getPart(partId).isEmpty()) return;

                var payload = createPayload(level, pos, block, partId, state);
                if (payload != null && !payload.values().isEmpty()) {
                    ServerPlayNetworking.send(player, payload);
                }
            });
        });
    }

    private static boolean canSend(ServerPlayer player) {
        return !player.hasDisconnected()
                && ServerPlayNetworking.canSend(player, InteractionStatePayload.TYPE);
    }

    private static InteractionStatePayload createPayload(
            ServerLevel level,
            BlockPos pos,
            Block block,
            String partId,
            InteractionState state
    ) {
        var blockId = BuiltInRegistries.BLOCK.getKey(block);
        if (blockId == null) return null;

        var values = state.snapshot();

        if (values.size() > InteractionStatePayload.MAX_VALUES
                || values.keySet().stream()
                .anyMatch(key -> key.length() > 128)
                || partId.length() > 128) {

            System.err.println("Hapsis: state exceeds network limits");
            return null;
        }

        return new InteractionStatePayload(
                level.dimension().identifier().toString(),
                pos,
                blockId.toString(),
                partId,
                values
        );
    }
}

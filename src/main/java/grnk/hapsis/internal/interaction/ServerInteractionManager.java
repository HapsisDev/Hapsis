package grnk.hapsis.internal.interaction;

import grnk.hapsis.api.interaction.InteractionContext;
import grnk.hapsis.api.interaction.InteractionInput;
import grnk.hapsis.api.interaction.InteractionRaycaster;
import grnk.hapsis.api.state.InteractionStates;
import grnk.hapsis.internal.network.InteractionStateSync;
import grnk.hapsis.internal.network.payload.InteractionPayload;
import grnk.hapsis.internal.network.payload.InteractionStatusPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public final class ServerInteractionManager {

    private static final Map<ServerPlayer, Session> SESSIONS =
            new HashMap<>();

    private static final Map<ServerPlayer, Long> LAST_START =
            new WeakHashMap<>();

    private static final int TIMEOUT = 40;

    private static class Session {

        final InteractionContext context;
        final Block block;
        final BlockEntity blockEntity;
        final long sessionId;

        long lastUpdate;

        Session(InteractionContext context, long sessionId) {
            this.context = context;
            this.sessionId = sessionId;

            var level = context.level();
            var pos = context.blockPos();

            this.block = level.getBlockState(pos).getBlock();
            this.blockEntity = level.getBlockEntity(pos);
            this.lastUpdate = level.getGameTime() - 1;
        }
    }

    public static void handle(
            ServerPlayer player,
            InteractionPayload payload
    ) {
        if (payload.action() == InteractionPayload.START) {
            if (!ServerPlayNetworking.canSend(
                    player, InteractionStatusPayload.TYPE)) {
                return;
            }

            start(player, payload);

            var session = SESSIONS.get(player);

            boolean accepted = session != null
                    && session.sessionId == payload.sessionId();

            sendStatus(
                    player,
                    payload.sessionId(),
                    accepted
                            ? InteractionStatusPayload.ACCEPTED
                            : InteractionStatusPayload.REJECTED
            );

            return;
        }

        Session session = SESSIONS.get(player);

        if (session == null) return;

        if (session.sessionId != payload.sessionId()) return;

        var context = session.context;

        if (!context.blockPos().equals(payload.pos())
                || !context.part().id().equals(payload.partId())) {
            return;
        }

        if (!isValid(player, session)) {
            finish(player, true);
            return;
        }

        switch (payload.action()) {
            case InteractionPayload.UPDATE -> update(player, session, payload);

            case InteractionPayload.END -> finish(player, false);

            case InteractionPayload.CANCEL -> finish(player, true);
        }
    }

    private static void start(
            ServerPlayer player,
            InteractionPayload payload
    ) {
        if (SESSIONS.containsKey(player)) return;

        if (!player.isAlive() || player.isSpectator()) return;

        ServerLevel level = (ServerLevel) player.level();

        long now = level.getGameTime();

        if (LAST_START.getOrDefault(player, -1L) == now) {
            return;
        }

        LAST_START.put(player, now);

        if (!level.hasChunkAt(payload.pos())) return;

        if (!player.mayInteract(level, payload.pos())) return;

        double reach = player.blockInteractionRange();

        var start = player.getEyePosition();

        var end = start.add(
                player.getViewVector(1.0f).scale(reach)
        );

        var vanillaHit = player.pick(reach, 1.0f, false);

        if (!(vanillaHit instanceof BlockHitResult blockHit)
                || blockHit.getType() != HitResult.Type.BLOCK
                || !blockHit.getBlockPos().equals(payload.pos())) {
            return;
        }

        var result = InteractionRaycaster.raycast(
                level, payload.pos(), start, end
        );

        if (result.isEmpty()) return;

        var hit = result.get();

        if (!hit.part().id().equals(payload.partId())) return;

        var context = new InteractionContext(
                level,
                player,
                InteractionHand.MAIN_HAND,
                hit
        );

        boolean occupied = SESSIONS.values().stream()
                .anyMatch(session ->
                        session.context.level() == level
                                && session.context.blockPos()
                                .equals(context.blockPos())
                                && session.context.part().id()
                                .equals(context.part().id())
                );

        if (occupied) return;

        var controller = context.part().controller();

        if (!controller.canInteract(context)) return;

        SESSIONS.put(
                player,
                new Session(context, payload.sessionId())
        );

        controller.onStart(context);
        InteractionStateSync.broadcast(context);
    }

    private static void sendStatus(
            ServerPlayer player,
            long sessionId,
            int status
    ) {
        if (player.hasDisconnected()) return;

        if (!ServerPlayNetworking.canSend(
                player, InteractionStatusPayload.TYPE)) {
            return;
        }

        ServerPlayNetworking.send(
                player,
                new InteractionStatusPayload(sessionId, status)
        );
    }

    private static void update(
            ServerPlayer player,
            Session session,
            InteractionPayload payload
    ) {
        long now = player.level().getGameTime();

        if (session.lastUpdate == now) return;

        if (!Double.isFinite(payload.dx())
                || !Double.isFinite(payload.dy())
                || !Double.isFinite(payload.scroll())) {

            finish(player, true);
            return;
        }

        session.lastUpdate = now;

        var input = new InteractionInput(
                Math.clamp(payload.dx(), -500.0, 500.0),
                Math.clamp(payload.dy(), -500.0, 500.0),
                Math.clamp(payload.scroll(), -10.0, 10.0)
        );

        var context = session.context;

        var before = context.state().snapshot();

        context.part().controller().onUpdate(
                context, input
        );

        if (!context.state().matchesSnapshot(before)) {
            InteractionStateSync.broadcast(context);
        }
    }

    private static boolean isValid(
            ServerPlayer player,
            Session session
    ) {
        var context = session.context;
        var pos = context.blockPos();

        if (!player.isAlive()
                || player.isSpectator()
                || player.hasDisconnected()) {
            return false;
        }

        if (player.level() != context.level()) return false;

        ServerLevel level = (ServerLevel) player.level();

        if (!level.hasChunkAt(pos)) return false;

        if (!player.mayInteract(level, pos)) return false;

        if (level.getBlockState(pos).getBlock()
                != session.block) {
            return false;
        }

        if (level.getBlockEntity(pos) != session.blockEntity || !hasCurrentState(context)) {
            return false;
        }

        var eye = player.getEyePosition();
        var target = context.hit().position();

        if (eye.distanceTo(target)
                > player.blockInteractionRange()) {
            return false;
        }

        var obstruction = level.clip(new ClipContext(
                eye,
                target,
                ClipContext.Block.OUTLINE,
                ClipContext.Fluid.NONE,
                player
        ));

        return obstruction.getType() == HitResult.Type.MISS
                || obstruction.getBlockPos().equals(pos);
    }

    private static boolean hasCurrentState(InteractionContext context) {
        return InteractionStates.get(context.level(), context.blockPos(), context.part().id())
                == context.state();
    }

    public static void finish(
            ServerPlayer player,
            boolean cancelled
    ) {
        finish(player, cancelled, true);
    }

    public static void finish(
            ServerPlayer player,
            boolean cancelled,
            boolean notifyClient
    ) {
        Session session = SESSIONS.remove(player);

        if (session == null) return;

        var context = session.context;
        var controller = context.part().controller();

        if (cancelled) {
            controller.onCancel(context);
        } else {
            controller.onEnd(context);
        }

        var level = context.level();
        var pos = context.blockPos();

        if (level.hasChunkAt(pos)
                && level.getBlockState(pos).getBlock()
                == session.block
                && level.getBlockEntity(pos)
                == session.blockEntity
                && hasCurrentState(context)) {

            InteractionStateSync.broadcast(
                    context,
                    notifyClient ? null : player
            );
        }

        if (notifyClient) {
            sendStatus(
                    player,
                    session.sessionId,
                    InteractionStatusPayload.CLOSED
            );
        }
    }

    public static void tick() {
        for (var player : List.copyOf(SESSIONS.keySet())) {
            var session = SESSIONS.get(player);

            if (session == null) continue;

            boolean expired =
                    player.level().getGameTime()
                            - session.lastUpdate > TIMEOUT;

            if (expired || !isValid(player, session)) {
                finish(player, true);
            }
        }
    }
}

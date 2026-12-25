package grnk.hapsis.api.interaction;

import grnk.hapsis.api.state.InteractionState;
import grnk.hapsis.api.state.InteractionStates;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * The world, player, target, and current part state used by a controller.
 * The same API is available on both logical sides. Authoritative mutations belong in server lifecycle callbacks.
 */
public record InteractionContext(
        Level level,
        Player player,
        InteractionHand hand,
        InteractionHit hit,
        InteractionState state
) {

    public InteractionContext(
            Level level,
            Player player,
            InteractionHand hand,
            InteractionHit hit
    ) {
        this(
                level,
                player,
                hand,
                hit,
                InteractionStates.get(
                        level,
                        hit.blockPos(),
                        hit.part().id()
                )
        );
    }

    /**
     * Returns the target block position in world coordinates.
     */
    public BlockPos blockPos() {
        return hit.blockPos();
    }

    /**
     * Returns the registered part selected by the raycast.
     */
    public InteractionPart part() {
        return hit.part();
    }
}

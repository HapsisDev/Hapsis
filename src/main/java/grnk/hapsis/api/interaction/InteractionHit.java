package grnk.hapsis.api.interaction;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/**
 * The result of a raycast against a registered interaction part.
 *
 * @param blockPos the targeted block position
 * @param part the intersected part
 * @param position the hit point in world coordinates
 * @param distance the distance from the ray origin in blocks
 */
public record InteractionHit(
        BlockPos blockPos,
        InteractionPart part,
        Vec3 position,
        double distance
) {
}

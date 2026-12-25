package grnk.hapsis.api.interaction;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

/**
 * Resolves a hit among the parts of a single candidate block.
 */
public final class InteractionRaycaster {

    private InteractionRaycaster() {
    }

    /**
     * Returns the nearest part hit on a finite world-space segment. Converts endpoints to block-local coordinates
     * for the shapes, then converts the hit back to world space. Select the candidate block and check world
     * obstructions separately when using this method outside the built-in picker.
     */
    public static Optional<InteractionHit> raycast(
            Level level,
            BlockPos blockPos,
            Vec3 start,
            Vec3 end
    ) {
        var block = level.getBlockState(blockPos).getBlock();

        var model = InteractionRegistry.get(block);

        if (model.isEmpty()) {
            return Optional.empty();
        }

        Vec3 origin = Vec3.atLowerCornerOf(blockPos);

        Vec3 localStart = start.subtract(origin);
        Vec3 localEnd = end.subtract(origin);

        InteractionHit closest = null;

        for (var part : model.get().getParts()) {

            var hit = part.shape(level, blockPos).raycast(
                    localStart,
                    localEnd
            );

            if (hit.isEmpty()) {
                continue;
            }

            Vec3 worldHit = hit.get().add(origin);
            double distance = start.distanceTo(worldHit);

            if (closest == null ||
                    distance < closest.distance()) {

                closest = new InteractionHit(
                        blockPos,
                        part,
                        worldHit,
                        distance
                );
            }
        }

        return Optional.ofNullable(closest);
    }
}

package grnk.hapsis.api.geometry;

import net.minecraft.world.phys.Vec3;

import java.util.Optional;

/**
 * A shape used for part targeting. Shape coordinates are block-local and are independent of physical collision.
 */
public interface IInteractionShape {
    /**
     * Returns the nearest hit on the finite segment from {@code start} to {@code end}, in block-local coordinates.
     * Return an empty result if the segment misses the shape.
     */
    Optional<Vec3> raycast(Vec3 start, Vec3 end);
}

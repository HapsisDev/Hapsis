package grnk.hapsis.api.geometry;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

/**
 * An axis-aligned box in block-local coordinates. A segment starting inside the box hits at its start.
 *
 * @param bounds the box bounds
 */
public record AABBShape(AABB bounds)
        implements IInteractionShape {

    public AABBShape(
            double minX, double minY, double minZ,
            double maxX, double maxY, double maxZ
    ) {
        this(new AABB(
                minX, minY, minZ,
                maxX, maxY, maxZ
        ));
    }

    @Override
    public Optional<Vec3> raycast(Vec3 start, Vec3 end) {
        if (bounds.contains(start)) {
            return Optional.of(start);
        }

        return bounds.clip(start, end);
    }
}

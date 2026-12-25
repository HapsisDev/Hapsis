package grnk.hapsis.api.geometry;

import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

/**
 * A collection of shapes that returns the nearest child hit. Spaces between the children remain open.
 *
 * @param shapes the child shapes, copied at construction
 */
public record CompoundShape(List<? extends IInteractionShape> shapes) implements IInteractionShape {
    public CompoundShape {
        shapes = List.copyOf(shapes);
    }

    @Override
    public Optional<Vec3> raycast(Vec3 start, Vec3 end) {
        Vec3 closest = null;
        double closestDistance = Double.POSITIVE_INFINITY;
        for (var shape : shapes) {
            var hit = shape.raycast(start, end);
            if (hit.isPresent()) {
                double distance = start.distanceToSqr(hit.get());
                if (distance < closestDistance) {
                    closest = hit.get();
                    closestDistance = distance;
                }
            }
        }
        return Optional.ofNullable(closest);
    }
}

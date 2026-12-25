package grnk.hapsis.api.geometry;

import net.minecraft.world.phys.Vec3;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3d;

import java.util.Objects;
import java.util.Optional;

/**
 * Rotates another interaction shape around a block-local pivot using a normalized quaternion.
 */
public final class RotatedShape implements IInteractionShape {
    private final IInteractionShape shape;
    private final Vec3 pivot;
    private final Quaterniond rotation;
    private final Quaterniond inverseRotation;

    /**
     * Wraps a rest shape with a copied rotation. Segment endpoints and hit points are transformed about the pivot.
     *
     * @throws IllegalArgumentException if the rotation is zero or non-finite
     */
    public RotatedShape(IInteractionShape shape, Vec3 pivot, Quaternionfc rotation) {
        this.shape = Objects.requireNonNull(shape, "shape");
        this.pivot = Objects.requireNonNull(pivot, "pivot");
        this.rotation = new Quaterniond(rotation);
        double magnitudeSquared = this.rotation.lengthSquared();
        if (!Double.isFinite(magnitudeSquared) || magnitudeSquared == 0) {
            throw new IllegalArgumentException("Rotation must be finite and nonzero");
        }

        this.rotation.normalize();
        this.inverseRotation = new Quaterniond(this.rotation).conjugate();
    }

    /**
     * Returns the unrotated child shape.
     */
    public IInteractionShape shape() {
        return shape;
    }

    public Vec3 pivot() {
        return pivot;
    }

    /**
     * Returns a copy of the rotation quaternion.
     */
    public Quaternionf rotation() {
        return new Quaternionf(rotation);
    }

    @Override
    public Optional<Vec3> raycast(Vec3 start, Vec3 end) {
        Vec3 localStart = rotateAroundPivot(start, inverseRotation);
        Vec3 localEnd = rotateAroundPivot(end, inverseRotation);
        return shape.raycast(localStart, localEnd).map(hit -> hit.equals(localStart)
                ? start
                : rotateAroundPivot(hit, rotation));
    }

    private Vec3 rotateAroundPivot(Vec3 point, Quaterniondc rotation) {
        var rotated = rotation.transform(new Vector3d(point.x - pivot.x, point.y - pivot.y, point.z - pivot.z));
        return pivot.add(rotated.x, rotated.y, rotated.z);
    }
}

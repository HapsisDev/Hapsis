package grnk.hapsis.api.geometry;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;

import java.util.Objects;
import java.util.Optional;

/**
 * An oriented box defined by rest bounds, a block-local pivot, and a rotation quaternion.
 */
public final class OBBShape implements IInteractionShape {
    private final AABB bounds;
    private final RotatedShape rotated;

    /**
     * Creates a box rotated about {@code pivot}. The rotation is copied and normalized.
     *
     * @throws IllegalArgumentException if the rotation is zero or non-finite
     */
    public OBBShape(AABB bounds, Vec3 pivot, Quaternionfc rotation) {
        this.bounds = Objects.requireNonNull(bounds, "bounds");
        this.rotated = new RotatedShape(new AABBShape(this.bounds), pivot, rotation);
    }

    /**
     * Returns the unrotated box bounds.
     */
    public AABB bounds() {
        return bounds;
    }

    public Vec3 pivot() {
        return rotated.pivot();
    }

    /**
     * Returns a copy of the rotation quaternion.
     */
    public Quaternionf rotation() {
        return rotated.rotation();
    }

    @Override
    public Optional<Vec3> raycast(Vec3 start, Vec3 end) {
        return rotated.raycast(start, end);
    }
}

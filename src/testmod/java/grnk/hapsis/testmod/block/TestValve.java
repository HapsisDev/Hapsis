package grnk.hapsis.testmod.block;

import com.mojang.math.Axis;
import grnk.hapsis.api.controller.builtin.ValveController;
import grnk.hapsis.api.geometry.AABBShape;
import grnk.hapsis.api.geometry.CompoundShape;
import grnk.hapsis.api.interaction.InteractionModel;
import grnk.hapsis.api.interaction.InteractionPart;
import grnk.hapsis.api.interaction.PartRotation;
import grnk.hapsis.testmod.block.entity.TestStateBlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Arrays;

public final class TestValve {
    public static final String BLOCK = "test_valve";
    public static final String PART = "valve";
    public static final PartRotation ROTATION = new PartRotation(new Vec3(0.5, 0.8125, 0.5), Axis.YP, ValveController.ANGLE_KEY);

    private TestValve() {
    }

    static TestBlocks.RegisteredBlock<TestStateBlockEntity> register() {
        VoxelShape[] wheelPieces = {
                Block.box(2.5, 12, 2.5, 13.5, 14, 4.5),
                Block.box(2.5, 12, 11.5, 13.5, 14, 13.5),
                Block.box(2.5, 12, 4.5, 4.5, 14, 11.5),
                Block.box(11.5, 12, 4.5, 13.5, 14, 11.5),
                Block.box(4.5, 12, 7, 11.5, 14, 9)
        };
        var wheelHitbox = new CompoundShape(Arrays.stream(wheelPieces)
                .map(piece -> new AABBShape(piece.bounds()))
                .toList()
        );
        var base = Shapes.or(Block.box(0, 0, 0, 16, 4, 16), Block.box(7, 4, 7, 9, 12, 9));
        return TestBlocks.register(BLOCK,
                Shapes.or(base, wheelPieces),
                Shapes.or(base, Block.box(0, 12, 0, 16, 14, 16)),
                base,
                new InteractionModel().addPart(InteractionPart.withStatefulShape(
                        PART, ROTATION.shape(wheelHitbox), new ValveController()
                )),
                TestStateBlockEntity::new
        );
    }
}

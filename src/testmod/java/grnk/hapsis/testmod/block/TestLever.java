package grnk.hapsis.testmod.block;

import com.mojang.math.Axis;
import grnk.hapsis.api.controller.builtin.LeverController;
import grnk.hapsis.api.geometry.AABBShape;
import grnk.hapsis.api.geometry.CompoundShape;
import grnk.hapsis.api.interaction.InteractionModel;
import grnk.hapsis.api.interaction.InteractionPart;
import grnk.hapsis.api.interaction.PartRotation;
import grnk.hapsis.testmod.block.entity.TestBlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;

import java.util.List;

public final class TestLever {
    public static final String BLOCK = "test_lever";
    public static final String PART = "lever";
    private static final LeverController CONTROLLER = LeverController.continuous();
    public static final PartRotation ROTATION = new PartRotation(new Vec3(0.5, 9 / 16.0, 0.5), Axis.XP, CONTROLLER::angle);

    private TestLever() {
    }

    static TestBlocks.RegisteredBlock<TestBlockEntity> register() {
        var shaft = Block.box(7, 9, 7, 9, 12, 9);
        var grip = Block.box(4, 12, 6, 12, 14, 10);
        var movingPart = new CompoundShape(List.of(new AABBShape(shaft.bounds()), new AABBShape(grip.bounds())));
        var base = Shapes.or(
                Block.box(0, 0, 0, 16, 3, 16),
                Block.box(2, 3, 6, 4, 10, 10),
                Block.box(12, 3, 6, 14, 10, 10),
                Block.box(4, 8.5, 7.5, 12, 9.5, 8.5)
        );
        return TestBlocks.register(BLOCK,
                base,
                Shapes.or(base, Block.box(4, 3, 2, 12, 15, 14)),
                new InteractionModel().addPart(InteractionPart.withStatefulShape(
                        PART, ROTATION.shape(movingPart), CONTROLLER
                )),
                TestBlockEntity::new
        );
    }
}

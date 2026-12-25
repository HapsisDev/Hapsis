package grnk.hapsis.testmod.block;

import grnk.hapsis.api.controller.builtin.ToggleController;
import grnk.hapsis.api.geometry.AABBShape;
import grnk.hapsis.api.interaction.InteractionModel;
import grnk.hapsis.api.interaction.InteractionPart;
import grnk.hapsis.testmod.block.entity.TestBlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;

public final class TestToggle {
    public static final String BLOCK = "test_toggle";
    public static final String PART = "toggle";

    private TestToggle() {
    }

    static TestBlocks.RegisteredBlock<TestBlockEntity> register() {
        var handle = Block.box(4, 8, 5, 12, 12, 11);
        return TestBlocks.register(BLOCK,
                Shapes.or(Block.box(0, 0, 0, 16, 8, 16), handle),
                new InteractionModel().addPart(new InteractionPart(
                        PART, new AABBShape(handle.bounds()), new ToggleController()
                )),
                TestBlockEntity::new
        );
    }
}

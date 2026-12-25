package grnk.hapsis.testmod.block;

import grnk.hapsis.api.controller.builtin.ButtonController;
import grnk.hapsis.api.geometry.AABBShape;
import grnk.hapsis.api.interaction.InteractionModel;
import grnk.hapsis.api.interaction.InteractionPart;
import grnk.hapsis.testmod.block.entity.TestBlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;

public final class TestButtonPanel {
    public static final String LEFT_PART = "left_button";
    public static final String RIGHT_PART = "right_button";

    private TestButtonPanel() {
    }

    static TestBlocks.RegisteredBlock<TestBlockEntity> register() {
        var left = Block.box(2, 12, 5, 7, 14, 11);
        var right = Block.box(9, 12, 5, 14, 14, 11);
        return TestBlocks.register("button_panel",
                Shapes.or(Block.box(0, 0, 0, 16, 12, 16), left, right),
                new InteractionModel()
                        .addPart(new InteractionPart(LEFT_PART, new AABBShape(left.bounds()), new ButtonController()))
                        .addPart(new InteractionPart(RIGHT_PART, new AABBShape(right.bounds()), new ButtonController())),
                TestBlockEntity::new
        );
    }
}

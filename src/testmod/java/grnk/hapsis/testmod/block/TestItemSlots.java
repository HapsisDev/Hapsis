package grnk.hapsis.testmod.block;

import grnk.hapsis.api.controller.builtin.ItemSlotController;
import grnk.hapsis.api.geometry.AABBShape;
import grnk.hapsis.api.interaction.InteractionModel;
import grnk.hapsis.api.interaction.InteractionPart;
import grnk.hapsis.testmod.block.entity.TestSlotBlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;

public final class TestItemSlots {
    public static final String BLOCK = "test_item_slots";
    public static final String LEFT_PART = "icon_slot";
    public static final String RIGHT_PART = "model_slot";

    private TestItemSlots() {
    }

    static TestBlocks.RegisteredBlock<TestSlotBlockEntity> register() {
        var base = Shapes.or(
                Block.box(0, 0, 0, 16, 4, 16),
                Block.box(1, 4, 4, 7, 5, 12),
                Block.box(9, 4, 4, 15, 5, 12)
        );
        var leftSlot = Block.box(1, 4, 4, 7, 15, 12);
        var rightSlot = Block.box(9, 4, 4, 15, 15, 12);
        var controller = new ItemSlotController();
        return TestBlocks.register(BLOCK, base, Shapes.or(base, leftSlot, rightSlot),
                new InteractionModel()
                        .addPart(new InteractionPart(LEFT_PART, new AABBShape(leftSlot.bounds()), controller))
                        .addPart(new InteractionPart(RIGHT_PART, new AABBShape(rightSlot.bounds()), controller)),
                TestSlotBlockEntity::new
        );
    }
}

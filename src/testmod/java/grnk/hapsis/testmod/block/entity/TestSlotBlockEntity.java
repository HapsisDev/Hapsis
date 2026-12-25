package grnk.hapsis.testmod.block.entity;

import grnk.hapsis.api.controller.builtin.ItemSlotController;
import grnk.hapsis.testmod.block.TestItemSlots;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

public final class TestSlotBlockEntity extends TestStateBlockEntity {
    public TestSlotBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (getLevel() instanceof ServerLevel level) {
            var storage = getInteractionStorage();
            ItemSlotController.dropContents(level, pos, storage.get(TestItemSlots.LEFT_PART));
            ItemSlotController.dropContents(level, pos, storage.get(TestItemSlots.RIGHT_PART));
        }
        super.preRemoveSideEffects(pos, state);
    }
}

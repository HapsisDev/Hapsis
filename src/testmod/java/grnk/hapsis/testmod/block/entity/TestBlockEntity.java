package grnk.hapsis.testmod.block.entity;

import grnk.hapsis.testmod.block.TestBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class TestBlockEntity extends BlockEntity {
    public TestBlockEntity(BlockPos pos, BlockState state) {
        super(((TestBlock) state.getBlock()).entityType(), pos, state);
    }
}

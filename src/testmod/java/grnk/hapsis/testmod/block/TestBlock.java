package grnk.hapsis.testmod.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class TestBlock extends Block implements EntityBlock {
    private final VoxelShape collision;
    private final VoxelShape selection;
    private final VoxelShape bodyOutline;
    BlockEntityType<?> entityType;

    TestBlock(Properties properties, VoxelShape collision, VoxelShape selection, VoxelShape bodyOutline) {
        super(properties);
        this.collision = collision;
        this.selection = selection;
        this.bodyOutline = bodyOutline;
    }

    public BlockEntityType<?> entityType() {
        return entityType;
    }

    public VoxelShape bodyOutline() {
        return bodyOutline;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return selection;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return collision;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return entityType.create(pos, state);
    }
}

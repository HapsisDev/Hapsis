package grnk.hapsis.testmod.block.entity;

import grnk.hapsis.api.state.IInteractionStateProvider;
import grnk.hapsis.api.state.InteractionStateStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class TestStateBlockEntity extends TestBlockEntity implements IInteractionStateProvider {
    private final InteractionStateStorage interactionStorage = new InteractionStateStorage(this::setChanged);

    public TestStateBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public InteractionStateStorage getInteractionStorage() {
        return interactionStorage;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        interactionStorage.save(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        interactionStorage.load(input);
    }
}

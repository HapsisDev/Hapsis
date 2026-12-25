package grnk.hapsis.testmod.block;

import grnk.hapsis.api.controller.builtin.SliderController;
import grnk.hapsis.api.geometry.AABBShape;
import grnk.hapsis.api.interaction.InteractionModel;
import grnk.hapsis.api.interaction.InteractionPart;
import grnk.hapsis.api.state.InteractionState;
import grnk.hapsis.testmod.block.entity.TestBlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;

public final class TestSlider {
    public static final String BLOCK = "test_slider";
    public static final String PART = "slider";
    private static final SliderController CONTROLLER = new SliderController();

    private TestSlider() {}

    public static float offset(InteractionState state) {
        return (float) CONTROLLER.progress(state) * (10 / 16F);
    }

    static TestBlocks.RegisteredBlock<TestBlockEntity> register() {
        var base = Shapes.or(Block.box(0, 0, 0, 16, 4, 16), Block.box(1, 4, 6, 15, 5, 10));
        var knob = Block.box(1, 5, 5, 5, 9, 11).bounds();
        var sweep = Block.box(1, 5, 5, 15, 9, 11);
        return TestBlocks.register(BLOCK, base, Shapes.or(base, sweep),
                new InteractionModel().addPart(InteractionPart.withStatefulShape(
                        PART, state -> new AABBShape(knob.move(offset(state), 0, 0)), CONTROLLER
                )),
                TestBlockEntity::new
        );
    }
}

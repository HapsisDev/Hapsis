package grnk.hapsis.testmod.client.render;

import com.mojang.math.Axis;
import grnk.hapsis.api.controller.builtin.ToggleController;
import grnk.hapsis.api.state.InteractionState;
import grnk.hapsis.client.api.render.InteractionPartAnimations;
import grnk.hapsis.client.api.render.InteractionPartRenderer;
import grnk.hapsis.testmod.HapsisTestmod;
import grnk.hapsis.testmod.block.TestBlocks;
import grnk.hapsis.testmod.block.TestButtonPanel;
import grnk.hapsis.testmod.block.TestLever;
import grnk.hapsis.testmod.block.TestSlider;
import grnk.hapsis.testmod.block.TestToggle;
import grnk.hapsis.testmod.block.TestValve;
import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.SimpleUnbakedExtraModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import org.joml.Matrix4f;

import java.util.List;
import java.util.function.BiConsumer;

public final class TestBlockRenderers {
    private TestBlockRenderers() {
    }

    public static void register() {
        var leftButton = part("button_panel_left", TestButtonPanel.LEFT_PART,
                InteractionPartAnimations.buttonPress(0, -1 / 16F, 0));
        var rightButton = part("button_panel_right", TestButtonPanel.RIGHT_PART,
                InteractionPartAnimations.buttonPress(0, -1 / 16F, 0));
        var toggle = part("test_toggle_handle", TestToggle.PART, InteractionPartAnimations.smooth(
                state -> state.getBoolean(ToggleController.STATE_KEY, false) ? 25 : 0,
                250, (pose, angle) -> pose.rotateAround(Axis.ZP.rotationDegrees((float) angle), 0.5F, 0.5F, 0.5F)
        ));
        var slider = part("test_slider_knob", TestSlider.PART,
                (state, pose) -> pose.translation(TestSlider.offset(state), 0, 0));
        var lever = part("test_lever_arm", TestLever.PART, TestLever.ROTATION::apply);
        var valve = part("test_valve_wheel", TestValve.PART, TestValve.ROTATION::apply);

        BlockEntityRenderers.register(TestBlocks.BUTTON_PANEL.entityType(),
                context -> new InteractionPartRenderer<>(List.of(leftButton, rightButton)));
        BlockEntityRenderers.register(TestBlocks.TOGGLE.entityType(),
                context -> new InteractionPartRenderer<>(List.of(toggle)));
        BlockEntityRenderers.register(TestBlocks.SLIDER.entityType(),
                context -> new InteractionPartRenderer<>(List.of(slider)));
        BlockEntityRenderers.register(TestBlocks.LEVER.entityType(),
                context -> new InteractionPartRenderer<>(List.of(lever)));
        BlockEntityRenderers.register(TestBlocks.VALVE.entityType(),
                context -> new InteractionPartRenderer<>(List.of(valve)));
    }

    private static InteractionPartRenderer.Part part(
            String model, String partId, BiConsumer<InteractionState, Matrix4f> transform
    ) {
        var key = ExtraModelKey.<BlockStateModel>create(() -> model);
        ModelLoadingPlugin.register(context -> context.addModel(
                key, SimpleUnbakedExtraModel.blockStateModel(HapsisTestmod.id("block/" + model))
        ));
        return new InteractionPartRenderer.Part(key, partId, transform);
    }
}

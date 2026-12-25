package grnk.hapsis.testmod.client.command;

import grnk.hapsis.api.controller.builtin.LeverController;
import grnk.hapsis.api.controller.builtin.SliderController;
import grnk.hapsis.api.controller.builtin.ToggleController;
import grnk.hapsis.api.controller.builtin.ValveController;
import grnk.hapsis.api.state.InteractionState;
import grnk.hapsis.api.state.InteractionStates;
import grnk.hapsis.testmod.HapsisTestmod;
import grnk.hapsis.testmod.block.TestLever;
import grnk.hapsis.testmod.block.TestSlider;
import grnk.hapsis.testmod.block.TestToggle;
import grnk.hapsis.testmod.block.TestValve;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class TestCommands {
    private TestCommands() {
    }

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registries) -> {
            dispatcher.register(ClientCommands.literal("hapsis_angle").executes(context -> showNumber(
                    context.getSource(), TestValve.BLOCK, TestValve.PART, ValveController.ANGLE_KEY, "Test Valve"
            )));
            dispatcher.register(ClientCommands.literal("hapsis_lever").executes(context -> showNumber(
                    context.getSource(), TestLever.BLOCK, TestLever.PART, LeverController.ANGLE_KEY, "Test Lever"
            )));
            dispatcher.register(ClientCommands.literal("hapsis_slider").executes(context -> showNumber(
                    context.getSource(), TestSlider.BLOCK, TestSlider.PART, SliderController.VALUE_KEY, "Test Slider"
            )));
            dispatcher.register(ClientCommands.literal("hapsis_toggle")
                    .executes(context -> showToggle(context.getSource())));
        });
    }

    private static int showNumber(
            FabricClientCommandSource source, String block, String part, String key, String name
    ) {
        var state = targetState(source, block, part);
        if (state == null) {
            source.sendError(Component.literal("Look at a " + name + " first."));
            return 0;
        }

        source.sendFeedback(Component.literal(state.contains(key)
                ? "Client " + part + " " + key + ": " + state.getDouble(key, 0)
                : "No client " + part + " " + key + " has been synced."));
        return 1;
    }

    private static int showToggle(FabricClientCommandSource source) {
        var state = targetState(source, TestToggle.BLOCK, TestToggle.PART);
        if (state == null) {
            source.sendError(Component.literal("Look at a Test Toggle first."));
            return 0;
        }

        boolean enabled = state.getBoolean(ToggleController.STATE_KEY, false);
        source.sendFeedback(Component.literal("Client toggle state: " + (enabled ? "ON" : "OFF")));
        return 1;
    }

    private static InteractionState targetState(FabricClientCommandSource source, String blockId, String partId) {
        if (!(source.getClient().hitResult instanceof BlockHitResult hit)
                || hit.getType() != HitResult.Type.BLOCK) {
            return null;
        }

        var level = source.getLevel();
        var pos = hit.getBlockPos();
        var block = level.getBlockState(pos).getBlock();
        return HapsisTestmod.id(blockId).equals(BuiltInRegistries.BLOCK.getKey(block))
                ? InteractionStates.get(level, pos, partId)
                : null;
    }
}

package grnk.hapsis.client.render;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.resources.Identifier;

import java.util.function.Consumer;
import java.util.function.Predicate;

public final class ClientRenderEvents {
    private ClientRenderEvents() {}

    static void registerHighlights(InteractionHighlightRenderer.Draw draw, Predicate<LevelRenderState> showVanilla) {
        LevelRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, outline) -> {
            var state = context.levelState();
            draw.draw(state, context.poseStack(), new HighlightDraw(context.bufferSource()));
            return showVanilla.test(state);
        });
    }

    public static void registerHud(Identifier id, Consumer<GuiGraphicsExtractor> draw) {
        HudElementRegistry.addLast(id, (graphics, tickCounter) -> draw.accept(graphics));
    }
}

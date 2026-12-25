package grnk.hapsis.testmod.client.render;

import grnk.hapsis.testmod.block.TestBlock;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;

public final class TestBlockOutlines {
    private TestBlockOutlines() {}

    public static void register() {
        LevelRenderEvents.AFTER_BLOCK_OUTLINE_EXTRACTION.register((context, hit) -> {
            var levelState = context.levelState();
            var outline = levelState.blockOutlineRenderState;
            if (outline == null || !(context.level().getBlockState(outline.pos()).getBlock() instanceof TestBlock block)
                    || outline.shape() == block.bodyOutline()) {
                return;
            }

            levelState.blockOutlineRenderState = new BlockOutlineRenderState(
                    outline.pos(), outline.isTranslucent(), outline.highContrast(), block.bodyOutline(),
                    outline.collisionShape(), outline.occlusionShape(), outline.interactionShape()
            );
        });
    }
}

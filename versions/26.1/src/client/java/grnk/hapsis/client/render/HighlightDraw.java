package grnk.hapsis.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import grnk.hapsis.client.api.render.InteractionHighlight;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.shapes.VoxelShape;

record HighlightDraw(MultiBufferSource.BufferSource buffers) {
    void fill(PoseStack poses, SubmitNodeCollector.CustomGeometryRenderer geometry) {
        geometry.render(poses.last(), buffers.getBuffer(RenderTypes.debugQuads()));
    }

    void finishFills() {
        buffers.endBatch(RenderTypes.debugQuads());
    }

    void outline(PoseStack poses, RenderType type, VoxelShape shape, InteractionHighlight style) {
        ShapeRenderer.renderShape(poses, buffers.getBuffer(type), shape,
                0, 0, 0, style.outlineColor(), style.outlineWidth());
    }

    void finishOutlines() {
        buffers.endBatch(RenderTypes.lines());
        buffers.endBatch(RenderTypes.linesTranslucent());
    }
}

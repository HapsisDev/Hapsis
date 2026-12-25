package grnk.hapsis.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import grnk.hapsis.client.api.render.InteractionHighlight;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.shapes.VoxelShape;

record HighlightDraw(SubmitNodeCollector collector) {
    void fill(PoseStack poses, SubmitNodeCollector.CustomGeometryRenderer geometry) {
        collector.submitCustomGeometry(poses, RenderTypes.debugQuads(), geometry);
    }

    void finishFills() {}

    void outline(PoseStack poses, RenderType type, VoxelShape shape, InteractionHighlight style) {
        collector.submitShapeOutline(poses, shape, type, style.outlineColor(), style.outlineWidth(), false);
    }

    void finishOutlines() {}
}

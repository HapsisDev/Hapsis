package grnk.hapsis.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import grnk.hapsis.api.geometry.AABBShape;
import grnk.hapsis.api.geometry.CompoundShape;
import grnk.hapsis.api.geometry.IInteractionShape;
import grnk.hapsis.api.geometry.OBBShape;
import grnk.hapsis.api.geometry.RotatedShape;
import grnk.hapsis.api.interaction.InteractionRegistry;
import grnk.hapsis.client.api.render.InteractionHighlight;
import grnk.hapsis.client.api.render.InteractionHighlights;
import grnk.hapsis.client.api.render.InteractionOutlines;
import grnk.hapsis.client.picking.InteractionPicker;
import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public final class InteractionHighlightRenderer {
    private static final InteractionHighlight DEBUG_IDLE = new InteractionHighlight(0, 0xFFFFFF00, 2);
    private static final InteractionHighlight DEBUG_HOVERED = new InteractionHighlight(0, 0xFF00FF00, 2);
    private static final RenderStateDataKey<Overlay> OVERLAY = RenderStateDataKey.create();
    private static final Overlay EMPTY = new Overlay(BlockPos.ZERO, List.of(), false);
    private static final double SURFACE_OFFSET = 0.001;

    private static boolean debugEnabled;

    private InteractionHighlightRenderer() {}

    public static void register() {
        LevelRenderEvents.AFTER_BLOCK_OUTLINE_EXTRACTION.register(InteractionHighlightRenderer::extract);
        LevelRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, outline) -> draw(context));
    }

    private static void extract(LevelExtractionContext context, HitResult result) {
        var renderState = (FabricRenderState) context.levelState();
        renderState.setData(OVERLAY, EMPTY);
        if (!(result instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
            return;
        }

        var level = context.level();
        var pos = hit.getBlockPos();
        var block = level.getBlockState(pos).getBlock();
        boolean hideVanilla = InteractionOutlines.isVanillaHidden(block);
        var model = InteractionRegistry.get(block).orElse(null);
        if (model == null) {
            if (hideVanilla) {
                renderState.setData(OVERLAY, new Overlay(pos, List.of(), true));
            }
            return;
        }

        var hovered = InteractionPicker.pick(Minecraft.getInstance(), result).orElse(null);
        var shapes = new ArrayList<StyledShape>();
        if (debugEnabled) {
            for (var part : model.getParts()) {
                var style = hovered != null && hovered.part() == part ? DEBUG_HOVERED : DEBUG_IDLE;
                collectShapes(shapes, part.shape(level, pos), new Matrix4f(), style);
            }
            hideVanilla |= hovered != null && !shapes.isEmpty();
        } else if (hovered != null) {
            var part = hovered.part();
            var style = InteractionHighlights.resolve(block, part.id());
            if (style.hasOutline() || style.hasFill()) {
                collectShapes(shapes, part.shape(level, pos), new Matrix4f(), style);
                mergeAlignedShapes(shapes, style);
                hideVanilla |= !shapes.isEmpty();
            } else {
                hideVanilla = true;
            }
        }

        renderState.setData(OVERLAY, new Overlay(pos, List.copyOf(shapes), hideVanilla));
    }

    private static boolean draw(LevelRenderContext context) {
        var renderState = (FabricRenderState) context.levelState();
        var overlay = renderState.getDataOrDefault(OVERLAY, EMPTY);
        if (overlay.shapes().isEmpty()) {
            return !overlay.hideVanilla();
        }

        Vec3 eye = context.levelState().cameraRenderState.pos.subtract(Vec3.atLowerCornerOf(overlay.pos()));
        var poses = context.poseStack();
        var buffers = context.bufferSource();
        poses.pushPose();
        poses.translate(-eye.x, -eye.y, -eye.z);

        for (var shape : overlay.shapes()) {
            if (shape.style().hasFill()) {
                poses.pushPose();
                poses.mulPose(shape.transform());
                fill(buffers.getBuffer(RenderTypes.debugQuads()), poses.last(), shape, eye);
                poses.popPose();
            }
        }
        buffers.endBatch(RenderTypes.debugQuads());

        for (var shape : overlay.shapes()) {
            var style = shape.style();
            if (style.hasOutline()) {
                var type = (style.outlineColor() >>> 24) == 255 ? RenderTypes.lines() : RenderTypes.linesTranslucent();
                poses.pushPose();
                poses.mulPose(shape.transform());
                ShapeRenderer.renderShape(poses, buffers.getBuffer(type), shape.geometry(),
                        0, 0, 0, style.outlineColor(), style.outlineWidth());
                poses.popPose();
            }
        }
        poses.popPose();
        buffers.endBatch(RenderTypes.lines());
        buffers.endBatch(RenderTypes.linesTranslucent());
        return !overlay.hideVanilla();
    }

    private static void collectShapes(
            List<StyledShape> shapes, IInteractionShape shape, Matrix4fc transform, InteractionHighlight style
    ) {
        switch (shape) {
            case AABBShape aligned -> shapes.add(new StyledShape(Shapes.create(aligned.bounds()), transform, style));
            case OBBShape oriented -> shapes.add(new StyledShape(Shapes.create(oriented.bounds()),
                    rotated(transform, oriented.pivot(), oriented.rotation()), style));
            case RotatedShape rotated -> collectShapes(shapes, rotated.shape(),
                    rotated(transform, rotated.pivot(), rotated.rotation()), style);
            case CompoundShape compound -> {
                for (var child : compound.shapes()) {
                    collectShapes(shapes, child, transform, style);
                }
            }
            default -> {
            }
        }
    }

    private static void mergeAlignedShapes(List<StyledShape> shapes, InteractionHighlight style) {
        if (shapes.size() < 2) return;

        var byTransform = new LinkedHashMap<Matrix4fc, VoxelShape>();
        for (var shape : shapes) {
            byTransform.merge(shape.transform(), shape.geometry(),
                    (first, second) -> Shapes.joinUnoptimized(first, second, BooleanOp.OR));
        }

        shapes.clear();
        byTransform.forEach((transform, geometry) -> shapes.add(new StyledShape(geometry, transform, style)));
    }

    private static Matrix4f rotated(Matrix4fc transform, Vec3 pivot, Quaternionfc rotation) {
        return new Matrix4f(transform).rotateAround(rotation, (float) pivot.x, (float) pivot.y, (float) pivot.z);
    }

    private static void fill(VertexConsumer buffer, PoseStack.Pose pose, StyledShape shape, Vec3 eye) {
        var localEye = new Matrix4f(shape.transform()).invert().transformPosition(
                new Vector3f((float) eye.x, (float) eye.y, (float) eye.z));
        int color = shape.style().fillColor();
        shape.geometry().forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) ->
                fillBox(buffer, pose, localEye, color, (float) minX, (float) minY, (float) minZ,
                        (float) maxX, (float) maxY, (float) maxZ));
    }

    private static void fillBox(
            VertexConsumer buffer, PoseStack.Pose pose, Vector3f localEye, int color,
            float minX, float minY, float minZ, float maxX, float maxY, float maxZ
    ) {
        if (localEye.x < minX || localEye.x > maxX) {
            float x = offsetFace(localEye.x, minX, maxX);
            buffer.addVertex(pose, x, minY, minZ).setColor(color);
            buffer.addVertex(pose, x, maxY, minZ).setColor(color);
            buffer.addVertex(pose, x, maxY, maxZ).setColor(color);
            buffer.addVertex(pose, x, minY, maxZ).setColor(color);
        }
        if (localEye.y < minY || localEye.y > maxY) {
            float y = offsetFace(localEye.y, minY, maxY);
            buffer.addVertex(pose, minX, y, minZ).setColor(color);
            buffer.addVertex(pose, maxX, y, minZ).setColor(color);
            buffer.addVertex(pose, maxX, y, maxZ).setColor(color);
            buffer.addVertex(pose, minX, y, maxZ).setColor(color);
        }
        if (localEye.z < minZ || localEye.z > maxZ) {
            float z = offsetFace(localEye.z, minZ, maxZ);
            buffer.addVertex(pose, minX, minY, z).setColor(color);
            buffer.addVertex(pose, maxX, minY, z).setColor(color);
            buffer.addVertex(pose, maxX, maxY, z).setColor(color);
            buffer.addVertex(pose, minX, maxY, z).setColor(color);
        }
    }

    private static float offsetFace(float eye, float min, float max) {
        return (float) (eye < min ? min - SURFACE_OFFSET : max + SURFACE_OFFSET);
    }

    public static void setDebugEnabled(boolean value) {
        debugEnabled = value;
    }

    public static boolean isDebugEnabled() {
        return debugEnabled;
    }

    private record StyledShape(VoxelShape geometry, Matrix4fc transform, InteractionHighlight style) {}

    private record Overlay(BlockPos pos, List<StyledShape> shapes, boolean hideVanilla) {}
}

package grnk.hapsis.client.api.render;

import com.mojang.blaze3d.vertex.PoseStack;
import grnk.hapsis.api.state.InteractionState;
import grnk.hapsis.api.state.InteractionStates;
import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * Client block entity renderer for separate baked models of moving interaction parts.
 * Register it for your block entity type from the client initializer. Transforms read synchronized part state.
 */
public final class InteractionPartRenderer<T extends BlockEntity>
        implements BlockEntityRenderer<T, InteractionPartRenderer.State> {
    private final List<Part> parts;

    /**
     * Creates a renderer for one part and a registered Fabric extra block model.
     */
    public InteractionPartRenderer(
            ExtraModelKey<BlockStateModel> modelKey, String partId,
            BiConsumer<InteractionState, Matrix4f> applyTransform
    ) {
        this(List.of(new Part(modelKey, partId, applyTransform)));
    }

    /**
     * Creates a renderer for the specified parts and copies the list.
     */
    public InteractionPartRenderer(List<Part> parts) {
        this.parts = List.copyOf(parts);
    }

    @Override
    public State createRenderState() {
        return new State(parts);
    }

    @Override
    public void extractRenderState(
            T blockEntity, State state, float partialTick, Vec3 cameraPosition, CrumblingOverlay overlay
    ) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTick, cameraPosition, overlay);
        var models = Minecraft.getInstance().getModelManager();
        var level = blockEntity.getLevel();
        for (var rendered : state.parts) {
            rendered.model.clear();
            var bakedModel = models.getModel(rendered.part.modelKey());
            if (bakedModel == null) {
                continue;
            }

            rendered.transform.identity();
            if (level != null) {
                var interaction = InteractionStates.get(level, state.blockPos, rendered.part.partId());
                rendered.part.applyTransform().accept(interaction, rendered.transform);
            }

            var modelParts = rendered.model.setupModel(rendered.transform, false);
            bakedModel.collectParts(rendered.model.scratchRandomSource(state.blockPos.asLong()), modelParts);
        }
    }

    @Override
    public void submit(State state, PoseStack poses, SubmitNodeCollector nodes, CameraRenderState camera) {
        for (var rendered : state.parts) {
            rendered.model.submit(poses, nodes, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        }
    }

    /**
     * Binds a moving model to its state and visual transform.
     *
     * @param modelKey the key registered through Fabric's extra-model API
     * @param partId the model-local interaction part ID
     * @param applyTransform reads state and transforms the block-local matrix, which starts at identity
     */
    public record Part(
            ExtraModelKey<BlockStateModel> modelKey,
            String partId,
            BiConsumer<InteractionState, Matrix4f> applyTransform
    ) {}

    private static final class RenderedPart {
        private final Part part;
        private final Matrix4f transform = new Matrix4f();
        private final BlockModelRenderState model = new BlockModelRenderState();

        private RenderedPart(Part part) {
            this.part = part;
        }
    }

    public static final class State extends BlockEntityRenderState {
        private final List<RenderedPart> parts;

        private State(List<Part> parts) {
            this.parts = new ArrayList<>(parts.size());
            for (var part : parts) {
                this.parts.add(new RenderedPart(part));
            }
        }
    }
}

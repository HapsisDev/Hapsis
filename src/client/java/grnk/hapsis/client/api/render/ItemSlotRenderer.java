package grnk.hapsis.client.api.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import grnk.hapsis.api.controller.builtin.ItemSlotController;
import grnk.hapsis.api.state.InteractionStates;
import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

/**
 * Client block entity renderer for items stored by {@link ItemSlotController}. Uses the native item model
 * unless a slot-specific appearance has been registered for the item type.
 */
public final class ItemSlotRenderer<T extends BlockEntity> implements BlockEntityRenderer<T, ItemSlotRenderer.State> {
    private static final Map<Item, Function<ItemStack, Appearance>> APPEARANCES = new HashMap<>();

    private final List<Slot> slots;

    /**
     * Creates the renderer for the given part placements and copies the list.
     */
    public ItemSlotRenderer(List<Slot> slots) {
        this.slots = List.copyOf(slots);
    }

    /**
     * Registers one fixed appearance for the item in any Hapsis slot. Its regular item model is unaffected.
     */
    public static void registerAppearance(Item item, Appearance appearance) {
        Objects.requireNonNull(appearance, "appearance");
        registerAppearance(item, stack -> appearance);
    }

    /**
     * Registers an appearance lookup for one item type. Return {@code null} to use its normal model for a stack.
     *
     * @throws IllegalArgumentException if an appearance is already registered for the item
     */
    public static void registerAppearance(Item item, Function<ItemStack, Appearance> appearance) {
        Objects.requireNonNull(item, "item");
        Objects.requireNonNull(appearance, "appearance");
        if (APPEARANCES.putIfAbsent(item, appearance) != null) {
            throw new IllegalArgumentException("Slot appearance is already registered for " + item);
        }
    }

    @Override
    public State createRenderState() {
        return new State(slots.size());
    }

    @Override
    public void extractRenderState(
            T entity, State state, float partialTick, Vec3 cameraPosition, CrumblingOverlay overlay
    ) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partialTick, cameraPosition, overlay);
        var level = entity.getLevel();
        for (int i = 0; i < slots.size(); i++) {
            var slot = slots.get(i);
            var rendered = state.slots.get(i);
            rendered.icon = null;
            rendered.model.clear();
            rendered.defaultItem.clear();
            if (level == null) {
                continue;
            }

            var stack = InteractionStates.get(level, state.blockPos, slot.partId())
                    .getItemStack(ItemSlotController.STACK_KEY);
            if (stack.isEmpty()) {
                continue;
            }

            var lookup = APPEARANCES.get(stack.getItem());
            var appearance = lookup == null ? null : lookup.apply(stack);
            rendered.transform.set(slot.transform());
            switch (appearance) {
                case Icon icon -> {
                    rendered.icon = icon;
                    rendered.transform.mul(icon.transform());
                }
                case Model model -> {
                    var baked = Minecraft.getInstance().getModelManager().getModel(model.key());
                    if (baked == null) {
                        prepareDefaultAppearance(rendered, stack, level, state.blockPos.hashCode());
                    } else {
                        rendered.transform.mul(model.transform());
                        var parts = rendered.model.setupModel(rendered.transform, false);
                        baked.collectParts(rendered.model.scratchRandomSource(state.blockPos.asLong()), parts);
                    }
                }
                case null -> prepareDefaultAppearance(rendered, stack, level, state.blockPos.hashCode());
            }
        }
    }

    @Override
    public void submit(State state, PoseStack poses, SubmitNodeCollector nodes, CameraRenderState camera) {
        for (var slot : state.slots) {
            if (slot.icon != null) {
                submitIcon(slot.icon, slot.transform, poses, nodes, state.lightCoords);
            } else if (!slot.defaultItem.isEmpty()) {
                poses.pushPose();
                poses.mulPose(slot.transform);
                slot.defaultItem.submit(poses, nodes, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
                poses.popPose();
            } else {
                slot.model.submit(poses, nodes, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            }
        }
    }

    private static void prepareDefaultAppearance(RenderedSlot rendered, ItemStack stack, Level level, int seed) {
        Minecraft.getInstance().getItemModelResolver().updateForTopItem(
                rendered.defaultItem, stack, ItemDisplayContext.NONE, level, null, seed
        );
    }

    private static void submitIcon(Icon icon, Matrix4fc transform, PoseStack poses, SubmitNodeCollector nodes, int light) {
        poses.pushPose();
        poses.mulPose(transform);
        nodes.submitCustomGeometry(poses, RenderTypes.entityCutout(icon.texture()), (pose, buffer) -> {
            vertex(buffer, pose, -0.5F, -0.5F, 0, 1, light);
            vertex(buffer, pose, 0.5F, -0.5F, 1, 1, light);
            vertex(buffer, pose, 0.5F, 0.5F, 1, 0, light);
            vertex(buffer, pose, -0.5F, 0.5F, 0, 0, light);
        });
        poses.popPose();
    }

    private static void vertex(VertexConsumer buffer, PoseStack.Pose pose, float x, float y, float u, float v, int light) {
        buffer.addVertex(pose, x, y, 0)
                .setColor(0xFFFFFFFF)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, 0, 0, 1);
    }

    /**
     * Places the stored stack for one interaction part.
     *
     * @param partId the part ID used by the slot controller
     * @param transform the block-local placement matrix, to be treated as read-only after registration
     */
    public record Slot(String partId, Matrix4fc transform) {
        public Slot {
            Objects.requireNonNull(partId, "partId");
            Objects.requireNonNull(transform, "transform");
        }
    }

    /**
     * An optional appearance used for an item type in Hapsis slots.
     */
    public sealed interface Appearance permits Icon, Model {}

    /**
     * A textured quad with a local transform relative to the slot placement.
     */
    public record Icon(Identifier texture, Matrix4fc transform) implements Appearance {}

    /**
     * A Fabric extra block model with a local transform relative to the slot placement.
     */
    public record Model(ExtraModelKey<BlockStateModel> key, Matrix4fc transform) implements Appearance {}

    private static final class RenderedSlot {
        private final BlockModelRenderState model = new BlockModelRenderState();
        private final ItemStackRenderState defaultItem = new ItemStackRenderState();
        private final Matrix4f transform = new Matrix4f();
        private Icon icon;
    }

    public static final class State extends BlockEntityRenderState {
        private final List<RenderedSlot> slots;

        private State(int size) {
            slots = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                slots.add(new RenderedSlot());
            }
        }
    }
}

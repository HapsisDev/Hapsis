package grnk.hapsis.testmod.client.render;

import grnk.hapsis.client.api.render.ItemSlotRenderer;
import grnk.hapsis.testmod.HapsisTestmod;
import grnk.hapsis.testmod.block.TestBlocks;
import grnk.hapsis.testmod.block.TestItemSlots;
import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.SimpleUnbakedExtraModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.world.item.Items;
import org.joml.Matrix4f;

import java.util.List;

public final class TestItemSlotRenderers {
    private static final ExtraModelKey<BlockStateModel> CRYSTAL_MODEL = ExtraModelKey.create(() -> "Test amethyst display");

    private TestItemSlotRenderers() {
    }

    public static void register() {
        ModelLoadingPlugin.register(context -> context.addModel(CRYSTAL_MODEL,
                SimpleUnbakedExtraModel.blockStateModel(HapsisTestmod.id("block/test_slot_crystal"))
        ));

        ItemSlotRenderer.registerAppearance(Items.AMETHYST_SHARD, new ItemSlotRenderer.Model(
                CRYSTAL_MODEL, new Matrix4f().rotateY((float) Math.toRadians(30)).translate(-0.5F, -0.5F, -0.5F)
        ));
        BlockEntityRenderers.register(TestBlocks.ITEM_SLOTS.entityType(), context -> new ItemSlotRenderer<>(List.of(
                new ItemSlotRenderer.Slot(TestItemSlots.LEFT_PART, new Matrix4f().translation(0.25F, 0.5375F, 0.5F).scale(0.45F)),
                new ItemSlotRenderer.Slot(TestItemSlots.RIGHT_PART, new Matrix4f().translation(0.75F, 0.5375F, 0.5F).scale(0.45F))
        )));
    }
}

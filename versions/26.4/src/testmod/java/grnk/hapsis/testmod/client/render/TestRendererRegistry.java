package grnk.hapsis.testmod.client.render;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.WritableRegistry;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

final class TestRendererRegistry {
    private TestRendererRegistry() {}

    static <T extends BlockEntity, S extends BlockEntityRenderState> void register(
            BlockEntityType<? extends T> type, BlockEntityRendererProvider<T, S> provider
    ) {
        var registry = (WritableRegistry<BlockEntityRendererProvider<?, ?>>) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER;
        BlockEntityRenderers.register(registry, type, provider);
    }
}

package grnk.hapsis.testmod.block;

import grnk.hapsis.api.interaction.InteractionModel;
import grnk.hapsis.api.interaction.InteractionRegistry;
import grnk.hapsis.testmod.HapsisTestmod;
import grnk.hapsis.testmod.block.entity.TestBlockEntity;
import grnk.hapsis.testmod.block.entity.TestSlotBlockEntity;
import grnk.hapsis.testmod.block.entity.TestStateBlockEntity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class TestBlocks {
    public static final RegisteredBlock<TestBlockEntity> BUTTON_PANEL = TestButtonPanel.register();
    public static final RegisteredBlock<TestBlockEntity> TOGGLE = TestToggle.register();
    public static final RegisteredBlock<TestBlockEntity> SLIDER = TestSlider.register();
    public static final RegisteredBlock<TestBlockEntity> LEVER = TestLever.register();
    public static final RegisteredBlock<TestStateBlockEntity> VALVE = TestValve.register();
    public static final RegisteredBlock<TestSlotBlockEntity> ITEM_SLOTS = TestItemSlots.register();

    private TestBlocks() {
    }

    public static void register() {
        ServerChunkEvents.CHUNK_LOAD.register((level, chunk, generated) -> restoreMissingBlockEntities(chunk));
    }

    private static void restoreMissingBlockEntities(LevelChunk chunk) {
        chunk.findBlocks(state -> state.getBlock() instanceof TestBlock, (pos, state) -> {
            if (chunk.getBlockEntity(pos, LevelChunk.EntityCreationType.CHECK) == null) {
                chunk.getBlockEntity(pos.immutable(), LevelChunk.EntityCreationType.IMMEDIATE);
                chunk.markUnsaved();
            }
        });
    }

    static <T extends BlockEntity> RegisteredBlock<T> register(
            String path, VoxelShape shape, InteractionModel model,
            FabricBlockEntityTypeBuilder.Factory<T> factory
    ) {
        return register(path, shape, shape, model, factory);
    }

    static <T extends BlockEntity> RegisteredBlock<T> register(
            String path, VoxelShape collision, VoxelShape selection, InteractionModel model,
            FabricBlockEntityTypeBuilder.Factory<T> factory
    ) {
        return register(path, collision, selection, collision, model, factory);
    }

    static <T extends BlockEntity> RegisteredBlock<T> register(
            String path, VoxelShape collision, VoxelShape selection, VoxelShape bodyOutline, InteractionModel model,
            FabricBlockEntityTypeBuilder.Factory<T> factory
    ) {
        Identifier id = HapsisTestmod.id(path);
        var blockKey = ResourceKey.create(Registries.BLOCK, id);
        var itemKey = ResourceKey.create(Registries.ITEM, id);
        var block = new TestBlock(BlockBehaviour.Properties.of().strength(1.5F).noOcclusion().setId(blockKey),
                collision, selection, bodyOutline);
        Registry.register(BuiltInRegistries.BLOCK, blockKey, block);
        InteractionRegistry.register(block, model);

        var entityType = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id,
                FabricBlockEntityTypeBuilder.create(factory, block).build());
        block.entityType = entityType;
        var item = Registry.register(BuiltInRegistries.ITEM, itemKey,
                new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));
        return new RegisteredBlock<>(item, entityType);
    }

    public record RegisteredBlock<T extends BlockEntity>(BlockItem item, BlockEntityType<T> entityType) {}
}

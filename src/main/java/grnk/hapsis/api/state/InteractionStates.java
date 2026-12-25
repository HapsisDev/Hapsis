package grnk.hapsis.api.state;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.LevelChunk;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BiConsumer;

/**
 * Resolves state on the supplied logical level. A block entity provider takes precedence over in-memory storage.
 */
public final class InteractionStates {

    private static final Map<Level, Map<Long, Map<BlockPos, BlockEntry>>> STATES =
            Collections.synchronizedMap(new WeakHashMap<>());

    private InteractionStates() {}

    /**
     * Returns the current part state, creating it if absent. Use the owning level's thread and look it up
     * again after a block or block entity is replaced. Read client values for presentation.
     */
    public static InteractionState get(
            Level level,
            BlockPos pos,
            String partId
    ) {
        if (level.getBlockEntity(pos)
                instanceof IInteractionStateProvider provider) {

            return provider.getInteractionStorage().get(partId);
        }

        var chunks = STATES.computeIfAbsent(
                level,
                key -> new HashMap<>()
        );
        var blocks = chunks.computeIfAbsent(ChunkPos.pack(pos), key -> new HashMap<>());

        Block block = level.getBlockState(pos).getBlock();

        BlockEntry entry = blocks.compute(
                pos.immutable(),
                (key, previous) -> {
                    if (previous == null || previous.block() != block) {
                        return new BlockEntry(block, new InteractionStateStorage());
                    }

                    return previous;
                }
        );

        return entry.storage().get(partId);
    }

    /**
     * Visits existing storage in a loaded chunk, including block entity providers. This does not create fallback entries.
     */
    public static void forEachInChunk(
            LevelChunk chunk,
            BiConsumer<BlockPos, InteractionStateStorage> action
    ) {
        var chunks = STATES.get(chunk.getLevel());
        var blocks = chunks == null ? null : chunks.get(chunk.getPos().pack());

        if (blocks != null) {
            blocks.forEach((pos, entry) -> {
                if (chunk.getBlockState(pos).is(entry.block())
                        && !(chunk.getBlockEntity(pos) instanceof IInteractionStateProvider)) {
                    action.accept(pos, entry.storage());
                }
            });
        }

        for (var pos : chunk.getBlockEntitiesPos()) {
            if (chunk.getBlockEntity(pos) instanceof IInteractionStateProvider provider) {
                action.accept(pos, provider.getInteractionStorage());
            }
        }
    }

    /**
     * Clears fallback state for the block position. A block entity provider's storage is unaffected.
     */
    public static void remove(Level level, BlockPos pos) {
        var chunks = STATES.get(level);
        if (chunks == null) return;

        long chunkKey = ChunkPos.pack(pos);
        var blocks = chunks.get(chunkKey);
        if (blocks != null) {
            blocks.remove(pos);
            if (blocks.isEmpty()) {
                chunks.remove(chunkKey);
            }
        }
    }

    public static void removeIfBlockChanged(Level level, BlockPos pos, Block block) {
        var chunks = STATES.get(level);
        if (chunks == null) return;

        var blocks = chunks.get(ChunkPos.pack(pos));
        var entry = blocks == null ? null : blocks.get(pos);
        if (entry != null && entry.block() != block) {
            remove(level, pos);
        }
    }

    /**
     * Clears fallback state for the given chunk.
     */
    public static void removeChunk(Level level, ChunkPos chunk) {
        var chunks = STATES.get(level);
        if (chunks != null) {
            chunks.remove(chunk.pack());
        }
    }

    /**
     * Clears all fallback state associated with the level.
     */
    public static void clear(Level level) {
        STATES.remove(level);
    }

    private record BlockEntry(
            Block block,
            InteractionStateStorage storage
    ) {}
}

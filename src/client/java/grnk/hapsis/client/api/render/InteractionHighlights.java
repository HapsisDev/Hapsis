package grnk.hapsis.client.api.render;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Client registry for part hover styles. The most specific registered style wins.
 */
public final class InteractionHighlights {
    private static final Map<String, InteractionHighlight> MOD_STYLES = new HashMap<>();
    private static final Map<Block, InteractionHighlight> BLOCK_STYLES = new HashMap<>();
    private static final Map<PartKey, InteractionHighlight> PART_STYLES = new HashMap<>();

    private InteractionHighlights() {
    }

    /**
     * Sets the fallback hover style for blocks in the registry namespace.
     */
    public static void registerMod(String namespace, InteractionHighlight highlight) {
        MOD_STYLES.put(Objects.requireNonNull(namespace, "namespace"), Objects.requireNonNull(highlight, "highlight"));
    }

    /**
     * Sets the hover style for parts on one block type unless a part overrides it.
     */
    public static void registerBlock(Block block, InteractionHighlight highlight) {
        BLOCK_STYLES.put(Objects.requireNonNull(block, "block"), Objects.requireNonNull(highlight, "highlight"));
    }

    /**
     * Sets the hover style for one part ID on one block type.
     */
    public static void registerPart(Block block, String partId, InteractionHighlight highlight) {
        var key = new PartKey(Objects.requireNonNull(block, "block"), Objects.requireNonNull(partId, "partId"));
        PART_STYLES.put(key, Objects.requireNonNull(highlight, "highlight"));
    }

    /**
     * Resolves the effective style in part, block, namespace, then default order.
     */
    public static InteractionHighlight resolve(Block block, String partId) {
        var partStyle = PART_STYLES.get(new PartKey(block, partId));
        if (partStyle != null) {
            return partStyle;
        }

        var blockStyle = BLOCK_STYLES.get(block);
        if (blockStyle != null) {
            return blockStyle;
        }

        var id = BuiltInRegistries.BLOCK.getKey(block);
        return id == null ? InteractionHighlight.DEFAULT
                : MOD_STYLES.getOrDefault(id.getNamespace(), InteractionHighlight.DEFAULT);
    }

    private record PartKey(Block block, String partId) {}
}

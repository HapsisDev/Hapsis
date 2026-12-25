package grnk.hapsis.client.api.render;

import net.minecraft.world.level.block.Block;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Client-only settings for vanilla selection outline drawing.
 */
public final class InteractionOutlines {
    private static final Set<Block> HIDDEN_VANILLA_OUTLINES = new HashSet<>();

    private InteractionOutlines() {
    }

    /**
     * Suppresses the vanilla outline for a block type, even when the cursor misses its interactive parts.
     * Selection, physical collision, and Hapsis hitbox debug rendering still use their own shapes.
     */
    public static void hideVanillaFor(Block block) {
        HIDDEN_VANILLA_OUTLINES.add(Objects.requireNonNull(block, "block"));
    }

    /**
     * Returns whether the block type explicitly hides its vanilla outline.
     */
    public static boolean isVanillaHidden(Block block) {
        return HIDDEN_VANILLA_OUTLINES.contains(block);
    }
}

package grnk.hapsis.testmod.client.render;

import grnk.hapsis.client.api.render.InteractionHighlight;
import grnk.hapsis.client.api.render.InteractionHighlights;
import grnk.hapsis.testmod.HapsisTestmod;
import grnk.hapsis.testmod.block.TestBlocks;
import grnk.hapsis.testmod.block.TestItemSlots;

public final class TestHighlights {
    private TestHighlights() {}

    public static void register() {
        InteractionHighlights.registerMod(HapsisTestmod.MOD_ID, InteractionHighlight.DEFAULT);
        InteractionHighlights.registerBlock(TestBlocks.VALVE.item().getBlock(), new InteractionHighlight(0x35FFAE42, 0xFFFFB563, 2.5F));
        InteractionHighlights.registerBlock(TestBlocks.TOGGLE.item().getBlock(), InteractionHighlight.NONE);
        InteractionHighlights.registerPart(TestBlocks.ITEM_SLOTS.item().getBlock(), TestItemSlots.LEFT_PART,
                new InteractionHighlight(0x4865B8FF, 0xC080CDFF, 3));
    }
}

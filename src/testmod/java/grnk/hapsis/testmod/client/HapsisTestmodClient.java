package grnk.hapsis.testmod.client;

import grnk.hapsis.testmod.client.command.TestCommands;
import grnk.hapsis.testmod.client.render.TestBlockOutlines;
import grnk.hapsis.testmod.client.render.TestBlockRenderers;
import grnk.hapsis.testmod.client.render.TestHighlights;
import grnk.hapsis.testmod.client.render.TestItemSlotRenderers;
import net.fabricmc.api.ClientModInitializer;

public final class HapsisTestmodClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        TestBlockOutlines.register();
        TestBlockRenderers.register();
        TestItemSlotRenderers.register();
        TestHighlights.register();
        TestCommands.register();
    }
}

package grnk.hapsis.testmod;

import grnk.hapsis.Hapsis;
import grnk.hapsis.testmod.block.TestBlocks;
import grnk.hapsis.testmod.creative.TestCreativeTab;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

public class HapsisTestmod implements ModInitializer {
    public static final String MOD_ID = "hapsis-testmod";

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

	@Override
	public void onInitialize() {
		TestBlocks.register();
		TestCreativeTab.register();
		Hapsis.LOGGER.info("Hapsis test mod loaded!");
	}
}

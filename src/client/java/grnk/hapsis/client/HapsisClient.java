package grnk.hapsis.client;

import com.mojang.blaze3d.platform.InputConstants;
import grnk.hapsis.client.compat.ClientUi;
import grnk.hapsis.client.interaction.InteractionManager;
import grnk.hapsis.client.network.HapsisClientNetworking;
import grnk.hapsis.client.picking.InteractionPicker;
import grnk.hapsis.client.render.InteractionHighlightRenderer;
import grnk.hapsis.client.render.debug.InteractionDebugHud;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class HapsisClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("hapsis", "controls"));
		var toggleDebug = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.hapsis.toggle_debug_outlines", InputConstants.KEY_F8, category
		));
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (toggleDebug.consumeClick()) {
				boolean enabled = !InteractionHighlightRenderer.isDebugEnabled();
				InteractionHighlightRenderer.setDebugEnabled(enabled);
				if (client.player != null) {
					ClientUi.showOverlayMessage(client, Component.translatable(enabled
							? "message.hapsis.debug_outlines.enabled"
							: "message.hapsis.debug_outlines.disabled"));
				}
			}
			InteractionPicker.update(client);
			InteractionManager.tick(client);
		});

		InteractionHighlightRenderer.register();
		InteractionDebugHud.register();

		HapsisClientNetworking.init();
	}
}

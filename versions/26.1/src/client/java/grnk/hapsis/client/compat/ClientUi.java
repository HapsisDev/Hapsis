package grnk.hapsis.client.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class ClientUi {
    private ClientUi() {}

    public static boolean hasScreen(Minecraft client) {
        return client.screen != null;
    }

    public static boolean hasOverlay(Minecraft client) {
        return client.getOverlay() != null;
    }

    public static boolean isHudHidden(Minecraft client) {
        return client.options.hideGui;
    }

    public static void showOverlayMessage(Minecraft client, Component message) {
        client.gui.setOverlayMessage(message, false);
    }
}

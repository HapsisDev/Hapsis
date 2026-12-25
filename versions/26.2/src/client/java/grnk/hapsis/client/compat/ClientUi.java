package grnk.hapsis.client.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class ClientUi {
    private ClientUi() {}

    public static boolean hasScreen(Minecraft client) {
        return client.gui.screen() != null;
    }

    public static boolean hasOverlay(Minecraft client) {
        return client.gui.overlay() != null;
    }

    public static boolean isHudHidden(Minecraft client) {
        return client.gui.hud.isHidden();
    }

    public static void showOverlayMessage(Minecraft client, Component message) {
        client.gui.hud.setOverlayMessage(message, false);
    }
}

package grnk.hapsis.client.render.debug;

import grnk.hapsis.api.state.InteractionStates;
import grnk.hapsis.client.compat.ClientUi;
import grnk.hapsis.client.picking.InteractionPicker;
import grnk.hapsis.client.render.ClientRenderEvents;
import grnk.hapsis.client.render.InteractionHighlightRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TreeMap;

public final class InteractionDebugHud {
    private static final int MARGIN = 6;
    private static final int PADDING = 4;
    private static final int BACKGROUND = 0xA0000000;
    private static final int TEXT = 0xFFFFFFFF;

    private InteractionDebugHud() {}

    public static void register() {
        ClientRenderEvents.registerHud(Identifier.fromNamespaceAndPath("hapsis", "interaction_debug"),
                InteractionDebugHud::draw);
    }

    private static void draw(GuiGraphicsExtractor graphics) {
        var client = Minecraft.getInstance();
        if (!InteractionHighlightRenderer.isDebugEnabled() || ClientUi.isHudHidden(client)
                || client.level == null || client.player == null) {
            return;
        }

        var font = client.font;
        int lineHeight = font.lineHeight + 2;
        int maxWidth = graphics.guiWidth() - 2 * (MARGIN + PADDING);
        int maxLines = (graphics.guiHeight() - 2 * (MARGIN + PADDING)) / lineHeight;
        if (maxWidth <= 0 || maxLines <= 0) {
            return;
        }

        var lines = targetLines(client);
        var visible = new ArrayList<String>();
        int width = 0;
        for (int i = 0; i < Math.min(maxLines, lines.size()); i++) {
            String line = i == maxLines - 1 && lines.size() > maxLines ? "..." : lines.get(i);
            String fitted = font.plainSubstrByWidth(line, maxWidth);
            visible.add(fitted);
            width = Math.max(width, font.width(fitted));
        }

        graphics.fill(MARGIN, MARGIN, MARGIN + 2 * PADDING + width,
                MARGIN + 2 * PADDING + visible.size() * lineHeight, BACKGROUND);
        int y = MARGIN + PADDING;
        for (String line : visible) {
            graphics.text(font, line, MARGIN + PADDING, y, TEXT, false);
            y += lineHeight;
        }
    }

    private static List<String> targetLines(Minecraft client) {
        var hit = InteractionPicker.pick(client, client.hitResult).orElse(null);
        if (hit == null) {
            return List.of("Hapsis: No interaction target");
        }

        var pos = hit.blockPos();
        var block = client.level.getBlockState(pos).getBlock();
        var lines = new ArrayList<String>();
        lines.add("Block: " + BuiltInRegistries.BLOCK.getKey(block));
        lines.add("Position: " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ());
        lines.add("Part: " + hit.part().id());
        lines.add(String.format(Locale.ROOT, "Distance: %.2f blocks", hit.distance()));

        var values = InteractionStates.get(client.level, pos, hit.part().id()).snapshot();
        if (values.isEmpty()) {
            lines.add("State: empty");
        } else {
            lines.add("State:");
            new TreeMap<>(values).forEach((key, value) -> lines.add("  " + key + " = " + formatValue(value)));
        }
        return lines;
    }

    private static String formatValue(Object value) {
        if (value instanceof ItemStack stack) {
            return stack.isEmpty() ? "empty" : stack.getHoverName().getString() + " x" + stack.getCount();
        }
        return String.valueOf(value);
    }
}

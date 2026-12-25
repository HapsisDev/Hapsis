package grnk.hapsis.client.api.render;

/**
 * The fill and outline drawn when a player aims at an interactive part.
 *
 * @param fillColor ARGB fill color, with zero alpha to disable it
 * @param outlineColor ARGB outline color, with zero alpha to disable it
 * @param outlineWidth outline width, with zero to disable it
 */
public record InteractionHighlight(int fillColor, int outlineColor, float outlineWidth) {
    /**
     * An opaque white outline without a fill.
     */
    public static final InteractionHighlight DEFAULT = new InteractionHighlight(0, 0xFFFFFFFF, 2);
    /**
     * Suppresses the normal selection highlight for the part, including the vanilla outline when targeted.
     * Debug outlines remain available.
     */
    public static final InteractionHighlight NONE = new InteractionHighlight(0, 0, 0);

    public InteractionHighlight {
        if (!Float.isFinite(outlineWidth) || outlineWidth < 0) {
            throw new IllegalArgumentException("Outline width must be finite and nonnegative");
        }
    }

    public boolean hasFill() {
        return (fillColor >>> 24) != 0;
    }

    public boolean hasOutline() {
        return outlineWidth > 0 && (outlineColor >>> 24) != 0;
    }
}

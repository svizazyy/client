package dev.ather.core;

import net.minecraft.client.gui.DrawContext;

public class RenderManager {
    private final ThemeManager theme;

    public RenderManager(ThemeManager theme) {
        this.theme = theme;
    }

    public void fillRoundedPanel(DrawContext ctx, int x, int y, int w, int h, int color, int borderColor) {
        ctx.fill(x + 1, y, x + w - 1, y + h, color);
        ctx.fill(x, y + 1, x + w, y + h - 1, color);
        // Subtle 1px hairline border matching ATHER panel design
        ctx.fill(x + 1, y, x + w - 1, y + 1, borderColor);
        ctx.fill(x + 1, y + h - 1, x + w - 1, y + h, borderColor);
        ctx.fill(x, y + 1, x + 1, y + h - 1, borderColor);
        ctx.fill(x + w - 1, y + 1, x + w, y + h - 1, borderColor);
    }

    public void drawGradientBar(DrawContext ctx, int x, int y, int w, int h) {
        ctx.fillGradient(x, y, x + w, y + h, theme.accentStrong, theme.accentSecondary);
    }

    public void drawToggleSwitch(DrawContext ctx, int x, int y, boolean on) {
        int track = on ? theme.accentStrong : 0xFF232338;
        fillRoundedPanel(ctx, x, y, 28, 14, track, on ? theme.accent : 0x33FFFFFF);
        int knobX = on ? x + 16 : x + 2;
        ctx.fill(knobX, y + 2, knobX + 10, y + 12, 0xFFF8FAFC);
    }
}

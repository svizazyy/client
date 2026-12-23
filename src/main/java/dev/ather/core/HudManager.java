package dev.ather.core;

import dev.ather.module.AtherModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class HudManager {
    public static class WidgetPos {
        public float xPct;
        public float yPct;
        public float opacity = 0.92f;
        public boolean visible = true;

        public WidgetPos(float xPct, float yPct) {
            this.xPct = xPct;
            this.yPct = yPct;
        }
    }

    private final ModuleManager moduleManager;
    private final ThemeManager themeManager;
    private final ProfileManager profileManager;
    public final Map<String, WidgetPos> positions = new LinkedHashMap<>();

    public HudManager(ModuleManager moduleManager, ThemeManager themeManager, ProfileManager profileManager) {
        this.moduleManager = moduleManager;
        this.themeManager = themeManager;
        this.profileManager = profileManager;
        positions.put("hud-watermark", new WidgetPos(0.02f, 0.03f));
        positions.put("hud-arraylist", new WidgetPos(0.82f, 0.03f));
        positions.put("hud-fps", new WidgetPos(0.02f, 0.11f));
        positions.put("hud-coords", new WidgetPos(0.02f, 0.88f));
        positions.put("hud-cps", new WidgetPos(0.02f, 0.18f));
    }

    public void render(DrawContext ctx, RenderManager rm) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        TextRenderer tr = mc.textRenderer;
        int w = mc.getWindow().getScaledWidth();
        int h = mc.getWindow().getScaledHeight();

        if (moduleManager.isEnabled("hud-watermark")) {
            WidgetPos pos = positions.get("hud-watermark");
            int x = (int) (w * pos.xPct);
            int y = (int) (h * pos.yPct);
            String label = "ATHER CLIENT  ·  " + profileManager.getActiveProfileName() + "  ·  " + mc.getCurrentFps() + " FPS";
            rm.fillRoundedPanel(ctx, x, y, tr.getWidth(label) + 14, 18, 0xD80B0B15, 0x558B5CF6);
            ctx.drawTextWithShadow(tr, label, x + 7, y + 5, themeManager.textPrimary);
        }

        if (moduleManager.isEnabled("hud-coords")) {
            WidgetPos pos = positions.get("hud-coords");
            int x = (int) (w * pos.xPct);
            int y = (int) (h * pos.yPct);
            String txt = String.format("XYZ  %d / %d / %d", (int) mc.player.getX(), (int) mc.player.getY(), (int) mc.player.getZ());
            rm.fillRoundedPanel(ctx, x, y, tr.getWidth(txt) + 12, 16, 0xCC0B0B15, 0x33FFFFFF);
            ctx.drawTextWithShadow(tr, txt, x + 6, y + 4, themeManager.accentSecondary);
        }

        if (moduleManager.isEnabled("hud-arraylist")) {
            List<AtherModule> active = moduleManager.getAll().stream()
                    .filter(m -> m.enabled && m.category.id.equals("combat"))
                    .sorted(Comparator.comparingInt((AtherModule m) -> tr.getWidth(m.name)).reversed())
                    .limit(8)
                    .toList();
            int y = 8;
            for (AtherModule m : active) {
                int tw = tr.getWidth(m.name);
                int x = w - tw - 14;
                ctx.fill(x - 4, y - 1, w - 4, y + 11, 0xAA0B0B15);
                ctx.drawTextWithShadow(tr, m.name, x, y + 1, themeManager.accent);
                y += 12;
            }
        }
    }
}

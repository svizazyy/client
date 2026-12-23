package dev.ather.gui;

import dev.ather.AtherClientMod;
import dev.ather.core.HudManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.Map;

public class AtherHudEditorScreen extends Screen {
    private final AtherClientMod mod;
    private String draggingId = null;

    public AtherHudEditorScreen(AtherClientMod mod) {
        super(Text.literal("ATHER CLIENT — Edytor HUD"));
        this.mod = mod;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x8808080F);
        ctx.drawCenteredTextWithShadow(textRenderer, "Edytor HUD — przeciągnij elementy lub naciśnij ESC, aby wrócić", width / 2, 16, 0xFFF3F4FA);

        for (Map.Entry<String, HudManager.WidgetPos> e : mod.getHudManager().positions.entrySet()) {
            int x = (int) (width * e.getValue().xPct);
            int y = (int) (height * e.getValue().yPct);
            mod.getRenderManager().fillRoundedPanel(ctx, x, y, 118, 22, 0xDD11111D, 0xFF8B5CF6);
            ctx.drawTextWithShadow(textRenderer, e.getKey().replace("hud-", "").toUpperCase(), x + 8, y + 7, 0xFF38BDF8);
        }
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (Map.Entry<String, HudManager.WidgetPos> e : mod.getHudManager().positions.entrySet()) {
            int x = (int) (width * e.getValue().xPct);
            int y = (int) (height * e.getValue().yPct);
            if (mouseX >= x && mouseX <= x + 118 && mouseY >= y && mouseY <= y + 22) {
                draggingId = e.getKey();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if (draggingId != null) {
            HudManager.WidgetPos pos = mod.getHudManager().positions.get(draggingId);
            pos.xPct = Math.max(0.01f, Math.min(0.88f, (float) mouseX / width));
            pos.yPct = Math.max(0.04f, Math.min(0.92f, (float) mouseY / height));
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (draggingId != null) {
            draggingId = null;
            mod.getConfigManager().saveConfig();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}

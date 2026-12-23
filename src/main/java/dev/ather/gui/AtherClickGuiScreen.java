package dev.ather.gui;

import dev.ather.AtherClientMod;
import dev.ather.core.ModuleManager;
import dev.ather.core.ProfileManager;
import dev.ather.core.RenderManager;
import dev.ather.core.ThemeManager;
import dev.ather.module.AtherModule;
import dev.ather.module.ModuleCategory;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import java.util.List;

/**
 * Custom Right-Shift ClickGUI modeled 1:1 after the ATHER CLIENT cosmic dashboard:
 * - Obsidian left sidebar with "ATHER CLIENT / Poza Grą", search, 10 tabs with live counters & active profile footer
 * - Main viewport with cosmic nebula hero card, 4 KPI stat cards, 5 quick profile cards, and expandable module grid
 */
public class AtherClickGuiScreen extends Screen {
    private enum Tab {
        HOME("Ekran główny", null),
        COMBAT("Walka", ModuleCategory.COMBAT),
        MOVEMENT("Ruch", ModuleCategory.MOVEMENT),
        VISUALS("Wizualizacje", ModuleCategory.VISUALS),
        PLAYER("Gracz", ModuleCategory.PLAYER),
        WORLD("Świat", ModuleCategory.WORLD),
        UTILITY("Narzędzia", ModuleCategory.UTILITY),
        HUD("Edytor HUD", ModuleCategory.HUD),
        PROFILES("Profile", null),
        CONSOLE("Konsola i GUI", null);

        final String label;
        final ModuleCategory category;
        Tab(String label, ModuleCategory category) { this.label = label; this.category = category; }
    }

    private final AtherClientMod mod;
    private Tab activeTab = Tab.HOME;
    private int scrollOffset = 0;
    private TextFieldWidget searchBox;
    private final GuiAnimator openAnim = new GuiAnimator(0.88f);

    public AtherClickGuiScreen(AtherClientMod mod) {
        super(Text.literal("ATHER CLIENT — Poza Grą"));
        this.mod = mod;
    }

    @Override
    protected void init() {
        int sidebarW = Math.min(200, Math.max(150, width / 5));
        searchBox = new TextFieldWidget(textRenderer, 14, 52, sidebarW - 28, 18, Text.literal("Szukaj modułu..."));
        searchBox.setPlaceholder(Text.literal("Szukaj modułu..."));
        searchBox.setChangedListener(s -> scrollOffset = 0);
        addDrawableChild(searchBox);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        openAnim.lerpTo(1.0f, 0.25f);
        ThemeManager theme = mod.getThemeManager();
        RenderManager rm = mod.getRenderManager();
        ModuleManager mm = mod.getModuleManager();
        ProfileManager pm = mod.getProfileManager();

        // Full-screen obsidian backdrop
        ctx.fill(0, 0, width, height, theme.background);

        int sidebarW = Math.min(200, Math.max(150, width / 5));
        // Sidebar
        ctx.fill(0, 0, sidebarW, height, theme.sidebar);
        ctx.fill(sidebarW, 0, sidebarW + 1, height, theme.border);

        ctx.drawTextWithShadow(textRenderer, "ATHER CLIENT", 14, 14, theme.accentSecondary);
        ctx.drawTextWithShadow(textRenderer, "Poza Grą", 14, 27, theme.textMuted);

        // Navigation items
        int navY = 82;
        for (Tab tab : Tab.values()) {
            boolean active = tab == activeTab;
            if (active) {
                rm.fillRoundedPanel(ctx, 10, navY - 2, sidebarW - 20, 20, 0x338B5CF6, theme.accent);
            }
            ctx.drawTextWithShadow(textRenderer, tab.label, 18, navY + 4, active ? theme.textPrimary : theme.textMuted);
            if (tab.category != null) {
                String count = mm.countEnabledIn(tab.category) + "/" + mm.countTotalIn(tab.category);
                ctx.drawTextWithShadow(textRenderer, count, sidebarW - 18 - textRenderer.getWidth(count), navY + 4, theme.textMuted);
            }
            navY += 23;
        }

        // Bottom active profile card
        rm.fillRoundedPanel(ctx, 10, height - 52, sidebarW - 20, 40, theme.surface, theme.border);
        ctx.drawTextWithShadow(textRenderer, "Aktywny profil", 18, height - 44, theme.textMuted);
        ctx.drawTextWithShadow(textRenderer, pm.getActiveProfileName(), 18, height - 32, theme.textPrimary);
        ctx.drawTextWithShadow(textRenderer, mm.countEnabled() + " / " + mm.getAll().size() + " modułów", 18, height - 20, theme.accentSecondary);

        // Top bar inside main panel
        int mainX = sidebarW + 18;
        int mainW = width - mainX - 18;
        ctx.fill(sidebarW + 1, 0, width, 34, theme.sidebar);
        ctx.fill(sidebarW + 1, 34, width, 35, theme.border);
        String crumb = activeTab.label + "  /  " + pm.getActiveProfileName() + " · " + theme.getActiveThemeLabel();
        ctx.drawTextWithShadow(textRenderer, crumb, mainX, 13, theme.textMuted);

        // Quick "Walka" CTA button top right
        rm.fillRoundedPanel(ctx, width - 74, 7, 58, 20, theme.accentStrong, theme.accent);
        ctx.drawCenteredTextWithShadow(textRenderer, "Walka", width - 45, 13, 0xFFFFFFFF);

        if (activeTab == Tab.HOME) {
            renderHome(ctx, mainX, 48, mainW, rm, theme, mm, pm);
        } else if (activeTab == Tab.PROFILES) {
            renderProfiles(ctx, mainX, 48, mainW, rm, theme, pm);
        } else if (activeTab.category != null) {
            renderModuleList(ctx, mainX, 48, mainW, activeTab.category, rm, theme, mm);
        } else {
            rm.fillRoundedPanel(ctx, mainX, 48, mainW, 92, theme.surface, theme.border);
            ctx.drawTextWithShadow(textRenderer, "Motyw: " + theme.getActiveThemeLabel(), mainX + 16, 66, theme.textPrimary);
            ctx.drawTextWithShadow(textRenderer, "Naciśnij Prawy Shift, aby zamknąć/otworzyć GUI. Naciśnij H, aby otworzyć Edytor HUD.", mainX + 16, 86, theme.textMuted);
            ctx.drawTextWithShadow(textRenderer, "Kliknij poniżej, aby przełączyć motyw lub zapisać config.", mainX + 16, 108, theme.accentSecondary);
        }

        super.render(ctx, mouseX, mouseY, delta);
    }

    private void renderHome(DrawContext ctx, int x, int y, int w, RenderManager rm, ThemeManager theme, ModuleManager mm, ProfileManager pm) {
        // Hero Nebula Banner
        rm.fillRoundedPanel(ctx, x, y, w, 118, 0xFF100A22, 0x448B5CF6);
        rm.drawGradientBar(ctx, x, y, w, 2);
        ctx.drawTextWithShadow(textRenderer, "Walka Najpierw · Kosmiczny Interfejs · " + mm.getAll().size() + " Modułów", x + 18, y + 18, theme.accentSecondary);
        ctx.drawTextWithShadow(textRenderer, "ATHER CLIENT — Poza Grą", x + 18, y + 36, theme.textPrimary);
        ctx.drawTextWithShadow(textRenderer, "Priorytet Walki, system nieba, edytor HUD oraz 10 gotowych profili.", x + 18, y + 54, theme.textMuted);

        rm.fillRoundedPanel(ctx, x + 18, y + 78, 92, 24, theme.accentStrong, theme.accent);
        ctx.drawCenteredTextWithShadow(textRenderer, "Walka", x + 64, y + 86, 0xFFFFFFFF);
        rm.fillRoundedPanel(ctx, x + 118, y + 78, 104, 24, theme.surfaceHover, theme.border);
        ctx.drawCenteredTextWithShadow(textRenderer, "Edytor HUD", x + 170, y + 86, theme.textPrimary);

        // 4 KPI Cards
        int kpiY = y + 132;
        int gap = 10;
        int cardW = (w - gap * 3) / 4;
        String[][] kpis = {
                {"Aktywne moduły", mm.countEnabled() + " / " + mm.getAll().size()},
                {"Moduły Walki", mm.countEnabledIn(ModuleCategory.COMBAT) + " / " + mm.countTotalIn(ModuleCategory.COMBAT)},
                {"Wizualizacje", mm.countEnabledIn(ModuleCategory.VISUALS) + " / " + mm.countTotalIn(ModuleCategory.VISUALS)},
                {"Aktywny profil", pm.getActiveProfileName()}
        };
        for (int i = 0; i < 4; i++) {
            int cx = x + i * (cardW + gap);
            rm.fillRoundedPanel(ctx, cx, kpiY, cardW, 56, theme.surface, theme.border);
            ctx.drawTextWithShadow(textRenderer, kpis[i][0], cx + 12, kpiY + 12, theme.textMuted);
            ctx.drawTextWithShadow(textRenderer, kpis[i][1], cx + 12, kpiY + 30, i == 3 ? theme.accent : theme.textPrimary);
        }

        // Quick Profile Select Row
        int py = kpiY + 72;
        ctx.drawTextWithShadow(textRenderer, "Szybki wybór profilu", x, py, theme.textPrimary);
        py += 16;
        int pCardW = (w - gap * 4) / 5;
        List<ProfileManager.ProfileData> profiles = pm.getProfiles();
        for (int i = 0; i < Math.min(5, profiles.size()); i++) {
            ProfileManager.ProfileData p = profiles.get(i);
            int cx = x + i * (pCardW + gap);
            boolean active = p.id.equals(pm.getActiveProfileId());
            rm.fillRoundedPanel(ctx, cx, py, pCardW, 46, theme.surface, active ? theme.accent : theme.border);
            ctx.drawTextWithShadow(textRenderer, p.name, cx + 10, py + 12, theme.textPrimary);
            ctx.drawTextWithShadow(textRenderer, active ? "Aktywny" : p.tag, cx + 10, py + 28, active ? theme.accentSecondary : theme.textMuted);
        }
    }

    private void renderModuleList(DrawContext ctx, int x, int y, int w, ModuleCategory cat, RenderManager rm, ThemeManager theme, ModuleManager mm) {
        String q = searchBox != null ? searchBox.getText().trim().toLowerCase() : "";
        List<AtherModule> list = mm.getByCategory(cat).stream()
                .filter(m -> q.isEmpty() || m.name.toLowerCase().contains(q) || m.description.toLowerCase().contains(q))
                .toList();

        int rowY = y;
        int idx = 0;
        for (AtherModule m : list) {
            if (idx++ < scrollOffset) continue;
            if (rowY > height - 48) break;
            rm.fillRoundedPanel(ctx, x, rowY, w, 34, theme.surface, m.enabled ? theme.accent : theme.border);
            ctx.drawTextWithShadow(textRenderer, m.name, x + 12, rowY + 8, m.enabled ? theme.textPrimary : theme.textMuted);
            ctx.drawTextWithShadow(textRenderer, m.subcategory, x + 12, rowY + 20, theme.textMuted);
            rm.drawToggleSwitch(ctx, x + w - 40, rowY + 10, m.enabled);
            rowY += 40;
        }
    }

    private void renderProfiles(DrawContext ctx, int x, int y, int w, RenderManager rm, ThemeManager theme, ProfileManager pm) {
        int colW = (w - 12) / 2;
        int row = 0;
        int col = 0;
        for (ProfileManager.ProfileData p : pm.getProfiles()) {
            int cx = x + col * (colW + 12);
            int cy = y + row * 58;
            if (cy > height - 56) break;
            boolean active = p.id.equals(pm.getActiveProfileId());
            rm.fillRoundedPanel(ctx, cx, cy, colW, 48, theme.surface, active ? theme.accent : theme.border);
            ctx.drawTextWithShadow(textRenderer, p.name + (active ? "  · Aktywny" : ""), cx + 12, cy + 10, active ? theme.accentSecondary : theme.textPrimary);
            ctx.drawTextWithShadow(textRenderer, p.enabledIds.size() + " modułów · " + p.tag, cx + 12, cy + 26, theme.textMuted);
            col++;
            if (col == 2) { col = 0; row++; }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int sidebarW = Math.min(200, Math.max(150, width / 5));
        int navY = 82;
        for (Tab tab : Tab.values()) {
            if (mouseX >= 10 && mouseX <= sidebarW - 10 && mouseY >= navY - 2 && mouseY <= navY + 18) {
                activeTab = tab;
                scrollOffset = 0;
                return true;
            }
            navY += 23;
        }

        // Top right Walka CTA
        if (mouseX >= width - 74 && mouseX <= width - 16 && mouseY >= 7 && mouseY <= 27) {
            activeTab = Tab.COMBAT;
            scrollOffset = 0;
            return true;
        }

        int mainX = sidebarW + 18;
        int mainW = width - mainX - 18;

        if (activeTab == Tab.HOME) {
            if (mouseX >= mainX + 18 && mouseX <= mainX + 110 && mouseY >= 126 && mouseY <= 150) {
                activeTab = Tab.COMBAT;
                return true;
            }
            if (mouseX >= mainX + 118 && mouseX <= mainX + 222 && mouseY >= 126 && mouseY <= 150 && client != null) {
                client.setScreen(new AtherHudEditorScreen(mod));
                return true;
            }
            int py = 268;
            int gap = 10;
            int pCardW = (mainW - gap * 4) / 5;
            List<ProfileManager.ProfileData> profiles = mod.getProfileManager().getProfiles();
            for (int i = 0; i < Math.min(5, profiles.size()); i++) {
                int cx = mainX + i * (pCardW + gap);
                if (mouseX >= cx && mouseX <= cx + pCardW && mouseY >= py && mouseY <= py + 46) {
                    mod.getProfileManager().applyProfile(profiles.get(i).id);
                    mod.getConfigManager().saveConfig();
                    return true;
                }
            }
        } else if (activeTab.category != null) {
            String q = searchBox != null ? searchBox.getText().trim().toLowerCase() : "";
            List<AtherModule> list = mod.getModuleManager().getByCategory(activeTab.category).stream()
                    .filter(m -> q.isEmpty() || m.name.toLowerCase().contains(q) || m.description.toLowerCase().contains(q))
                    .toList();
            int rowY = 48;
            int idx = 0;
            for (AtherModule m : list) {
                if (idx++ < scrollOffset) continue;
                if (rowY > height - 48) break;
                if (mouseX >= mainX && mouseX <= mainX + mainW && mouseY >= rowY && mouseY <= rowY + 34) {
                    m.toggle();
                    mod.getConfigManager().saveConfig();
                    return true;
                }
                rowY += 40;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (verticalAmount < 0) scrollOffset += 1;
        else if (verticalAmount > 0 && scrollOffset > 0) scrollOffset -= 1;
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT && client != null) {
            client.setScreen(null);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}

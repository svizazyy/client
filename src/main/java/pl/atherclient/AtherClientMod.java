package pl.atherclient;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * ATHER CLIENT — Prawdziwy mod kliencki Fabric 1.21.4 (HUD + ClickGUI + Profile)
 * Profil startowy: Pudełko PvP | Motyw: galaxy-violet
 * Aktywne moduły HUD w panelu: 10 | Wizualne: 27
 *
 * Klawisz menu ClickGUI w grze: PRAWY SHIFT
 * Klawisz szybkiego przełączenia sprintu: V (możesz zmienić w Ustawieniach sterowania)
 */
public class AtherClientMod implements ClientModInitializer {
    public static final String MOD_ID = "atherclient";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("atherclient.json");

    public static AtherConfig config = new AtherConfig();
    public static final int ACCENT_COLOR = 0xFF8B5CF6;
    public static final int ACCENT_2_COLOR = 0xFF06B6D4;

    private static KeyBinding openGuiKey;
    private static KeyBinding toggleSprintKey;
    private static boolean lastLeftDown = false;
    private static final Deque<Long> leftClicks = new ArrayDeque<>();
    private static int peakCps = 0;

    public static class AtherConfig {
        public String activeProfile = "Pudełko PvP";
        public boolean showWatermark = true;
        public boolean showFps = true;
        public boolean showPing = true;
        public boolean showCps = true;
        public boolean showCoords = true;
        public boolean showArmor = true;
        public boolean showKeystrokes = true;
        public boolean showArrayList = true;
        public boolean toggleSprint = true;
        public boolean combatFirst = true;
    }

    @Override
    public void onInitializeClient() {
        loadConfig();
        LOGGER.info("ATHER CLIENT uruchomiony — profil startowy: {}", config.activeProfile);

        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Otwórz menu ATHER CLIENT",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "ATHER CLIENT"
        ));

        toggleSprintKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Przełącz Sprint",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                "ATHER CLIENT"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            while (openGuiKey.wasPressed()) {
                client.setScreen(new AtherClickGuiScreen());
            }

            while (toggleSprintKey.wasPressed()) {
                config.toggleSprint = !config.toggleSprint;
                saveConfig();
                client.player.sendMessage(
                        Text.literal("§dATHER CLIENT §7· Sprint: " + (config.toggleSprint ? "§bWŁ." : "§cWYŁ.")),
                        true
                );
            }

            if (config.toggleSprint && client.options.forwardKey.isPressed() && !client.player.isSneaking()) {
                client.player.setSprinting(true);
            }

            // Pomiar kliknięć na sekundę (CPS)
            long window = client.getWindow().getHandle();
            boolean leftDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
            if (leftDown && !lastLeftDown && client.currentScreen == null) {
                leftClicks.addLast(System.currentTimeMillis());
            }
            lastLeftDown = leftDown;

            long cutoff = System.currentTimeMillis() - 1000L;
            while (!leftClicks.isEmpty() && leftClicks.peekFirst() < cutoff) {
                leftClicks.pollFirst();
            }
            if (leftClicks.size() > peakCps) peakCps = leftClicks.size();
        });

        HudRenderCallback.EVENT.register(AtherClientMod::renderHud);
    }

    private static void renderHud(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;
        if (client.currentScreen instanceof AtherClickGuiScreen) return;

        int w = client.getWindow().getScaledWidth();
        int h = client.getWindow().getScaledHeight();
        int y = 8;

        // Znak wodny
        if (config.showWatermark) {
            drawPill(ctx, 8, y, "ATHER CLIENT · " + config.activeProfile, ACCENT_COLOR);
            y += 18;
        }

        // FPS + Ping
        if (config.showFps || config.showPing) {
            StringBuilder info = new StringBuilder();
            if (config.showFps) info.append("FPS ").append(client.getCurrentFps());
            if (config.showFps && config.showPing) info.append("  |  ");
            if (config.showPing) {
                int ping = 0;
                if (client.getNetworkHandler() != null && client.getNetworkHandler().getPlayerListEntry(client.player.getUuid()) != null) {
                    ping = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid()).getLatency();
                }
                info.append("Ping ").append(ping).append(" ms");
            }
            drawPill(ctx, 8, y, info.toString(), ACCENT_2_COLOR);
            y += 18;
        }

        // CPS
        if (config.showCps) {
            drawPill(ctx, 8, y, "CPS " + leftClicks.size() + " (maks " + peakCps + ")", ACCENT_2_COLOR);
        }

        // Współrzędne
        if (config.showCoords) {
            String coords = String.format("XYZ %d / %d / %d",
                    (int) client.player.getX(),
                    (int) client.player.getY(),
                    (int) client.player.getZ());
            drawPill(ctx, 8, h - 22, coords, ACCENT_COLOR);
        }

        // Lista aktywnych modułów (ArrayList)
        if (config.showArrayList) {
            List<String> active = new ArrayList<>();
            if (config.toggleSprint) active.add("Toggle Sprint");
            if (config.showCps) active.add("Licznik CPS");
            if (config.showArmor) active.add("HUD Pancerza");
            if (config.showKeystrokes) active.add("Keystrokes");
            if (config.showCoords) active.add("Współrzędne");
            if (config.showFps) active.add("HUD FPS");
            active.sort((a, b) -> Integer.compare(b.length(), a.length()));

            int ay = 8;
            for (String mod : active) {
                int tw = client.textRenderer.getWidth(mod);
                ctx.fill(w - tw - 14, ay, w - 6, ay + 13, 0xB8090916);
                ctx.fill(w - 8, ay, w - 6, ay + 13, ACCENT_COLOR);
                ctx.drawTextWithShadow(client.textRenderer, mod, w - tw - 11, ay + 3, 0xFFF1F5F9);
                ay += 14;
            }
        }

        // Pancerz (procent trwałości)
        if (config.showArmor) {
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            String[] labels = {"H", "C", "L", "B"};
            StringBuilder armorText = new StringBuilder();
            for (int i = 0; i < slots.length; i++) {
                ItemStack stack = client.player.getEquippedStack(slots[i]);
                if (!stack.isEmpty() && stack.getMaxDamage() > 0) {
                    int pct = Math.max(0, Math.round((1f - (float) stack.getDamage() / stack.getMaxDamage()) * 100f));
                    armorText.append(labels[i]).append(" ").append(pct).append("%  ");
                }
            }
            if (!armorText.isEmpty()) {
                int tw = client.textRenderer.getWidth(armorText.toString().trim());
                drawPill(ctx, w - tw - 18, h - 22, armorText.toString().trim(), ACCENT_2_COLOR);
            }
        }

        // Keystrokes
        if (config.showKeystrokes) {
            int kx = 10;
            int ky = h - 78;
            drawKey(ctx, kx + 20, ky, 18, 16, "W", client.options.forwardKey.isPressed());
            drawKey(ctx, kx, ky + 18, 18, 16, "A", client.options.leftKey.isPressed());
            drawKey(ctx, kx + 20, ky + 18, 18, 16, "S", client.options.backKey.isPressed());
            drawKey(ctx, kx + 40, ky + 18, 18, 16, "D", client.options.rightKey.isPressed());
            drawKey(ctx, kx, ky + 36, 58, 14, "LPM " + leftClicks.size(), leftDownNow(client));
        }
    }

    private static boolean leftDownNow(MinecraftClient client) {
        return GLFW.glfwGetMouseButton(client.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
    }

    private static void drawKey(DrawContext ctx, int x, int y, int w, int h, String label, boolean pressed) {
        int bg = pressed ? (ACCENT_COLOR & 0x00FFFFFF) | 0xCC000000 : 0xB0090916;
        ctx.fill(x, y, x + w, y + h, bg);
        ctx.drawBorder(x, y, w, h, pressed ? ACCENT_2_COLOR : 0x44FFFFFF);
        MinecraftClient c = MinecraftClient.getInstance();
        int tw = c.textRenderer.getWidth(label);
        ctx.drawTextWithShadow(c.textRenderer, label, x + (w - tw) / 2, y + (h - 8) / 2, 0xFFFFFFFF);
    }

    private static void drawPill(DrawContext ctx, int x, int y, String text, int accent) {
        MinecraftClient c = MinecraftClient.getInstance();
        int tw = c.textRenderer.getWidth(text);
        ctx.fill(x, y, x + tw + 10, y + 14, 0xB8090916);
        ctx.fill(x, y, x + 2, y + 14, accent);
        ctx.drawTextWithShadow(c.textRenderer, text, x + 6, y + 3, 0xFFF1F5F9);
    }

    public static void loadConfig() {
        try {
            if (Files.exists(CONFIG_PATH)) {
                config = GSON.fromJson(Files.readString(CONFIG_PATH), AtherConfig.class);
            } else {
                saveConfig();
            }
        } catch (Exception e) {
            LOGGER.warn("Nie udało się wczytać konfiguracji ATHER CLIENT", e);
        }
    }

    public static void saveConfig() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(config));
        } catch (IOException e) {
            LOGGER.warn("Nie udało się zapisać konfiguracji ATHER CLIENT", e);
        }
    }

    /** Proste kosmiczne menu ClickGUI otwierane Prawym Shiftem w Minecraft. */
    public static class AtherClickGuiScreen extends Screen {
        private static final String[] PROFILES = {
                "Pudełko PvP", "Anarchia", "Wściekłość", "FPS", "Wizualizacje Neonowe",
                "Mega Wizualizacje", "Wizualizacje Plus", "Pro", "Omega", "Niestandardowe"
        };

        public AtherClickGuiScreen() {
            super(Text.literal("ATHER CLIENT — Poza Grą"));
        }

        @Override
        public boolean shouldPause() {
            return false;
        }

        @Override
        public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
            ctx.fill(0, 0, this.width, this.height, 0x9905050B);
            int panelW = 380;
            int panelH = 260;
            int x0 = (this.width - panelW) / 2;
            int y0 = (this.height - panelH) / 2;

            ctx.fill(x0, y0, x0 + panelW, y0 + panelH, 0xEB0B0C1C);
            ctx.drawBorder(x0, y0, panelW, panelH, ACCENT_COLOR);
            ctx.drawTextWithShadow(this.textRenderer, "ATHER CLIENT — Poza Grą", x0 + 16, y0 + 14, ACCENT_2_COLOR);
            ctx.drawTextWithShadow(this.textRenderer, "Profil: " + config.activeProfile + "  (kliknij opcję aby przełączyć)", x0 + 16, y0 + 28, 0xFF94A3B8);

            String[] labels = getToggleLabels();
            boolean[] states = getToggleStates();
            for (int i = 0; i < labels.length; i++) {
                int col = i % 2;
                int row = i / 2;
                int bx = x0 + 16 + col * 176;
                int by = y0 + 50 + row * 32;
                boolean on = states[i];
                ctx.fill(bx, by, bx + 168, by + 24, on ? 0x668B5CF6 : 0x331E293B);
                ctx.drawBorder(bx, by, 168, 24, on ? ACCENT_2_COLOR : 0x33FFFFFF);
                ctx.drawTextWithShadow(this.textRenderer, labels[i], bx + 8, by + 8, 0xFFFFFFFF);
                ctx.drawTextWithShadow(this.textRenderer, on ? "WŁ." : "WYŁ.", bx + 138, by + 8, on ? 0xFF22D3EE : 0xFF64748B);
            }

            // Przycisk zmiany profilu na dole
            int py = y0 + panelH - 36;
            ctx.fill(x0 + 16, py, x0 + panelW - 16, py + 24, 0x6606B6D4);
            ctx.drawBorder(x0 + 16, py, panelW - 32, 24, ACCENT_2_COLOR);
            ctx.drawCenteredTextWithShadow(this.textRenderer, "Zmień profil → " + config.activeProfile, x0 + panelW / 2, py + 8, 0xFFFFFFFF);
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            int panelW = 380;
            int panelH = 260;
            int x0 = (this.width - panelW) / 2;
            int y0 = (this.height - panelH) / 2;

            for (int i = 0; i < 8; i++) {
                int col = i % 2;
                int row = i / 2;
                int bx = x0 + 16 + col * 176;
                int by = y0 + 50 + row * 32;
                if (mouseX >= bx && mouseX <= bx + 168 && mouseY >= by && mouseY <= by + 24) {
                    toggleByIndex(i);
                    saveConfig();
                    return true;
                }
            }

            int py = y0 + panelH - 36;
            if (mouseX >= x0 + 16 && mouseX <= x0 + panelW - 16 && mouseY >= py && mouseY <= py + 24) {
                int idx = 0;
                for (int i = 0; i < PROFILES.length; i++) {
                    if (PROFILES[i].equals(config.activeProfile)) {
                        idx = (i + 1) % PROFILES.length;
                        break;
                    }
                }
                config.activeProfile = PROFILES[idx];
                if ("FPS".equals(config.activeProfile)) {
                    config.showKeystrokes = false;
                    config.showArrayList = false;
                } else {
                    config.showKeystrokes = true;
                    config.showArrayList = true;
                }
                saveConfig();
                return true;
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }

        private String[] getToggleLabels() {
            return new String[]{
                    "Znak wodny", "Licznik FPS", "Licznik Ping", "Licznik CPS",
                    "Współrzędne", "HUD Pancerza", "Keystrokes", "Toggle Sprint"
            };
        }

        private boolean[] getToggleStates() {
            return new boolean[]{
                    config.showWatermark, config.showFps, config.showPing, config.showCps,
                    config.showCoords, config.showArmor, config.showKeystrokes, config.toggleSprint
            };
        }

        private void toggleByIndex(int i) {
            switch (i) {
                case 0 -> config.showWatermark = !config.showWatermark;
                case 1 -> config.showFps = !config.showFps;
                case 2 -> config.showPing = !config.showPing;
                case 3 -> config.showCps = !config.showCps;
                case 4 -> config.showCoords = !config.showCoords;
                case 5 -> config.showArmor = !config.showArmor;
                case 6 -> config.showKeystrokes = !config.showKeystrokes;
                case 7 -> config.toggleSprint = !config.toggleSprint;
            }
        }
    }
}

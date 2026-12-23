package dev.ather;

import dev.ather.core.ConfigManager;
import dev.ather.core.DiagnosticsManager;
import dev.ather.core.EventManager;
import dev.ather.core.HudManager;
import dev.ather.core.KeybindManager;
import dev.ather.core.ModuleManager;
import dev.ather.core.ProfileManager;
import dev.ather.core.RenderManager;
import dev.ather.core.ThemeManager;
import dev.ather.gui.AtherClickGuiScreen;
import dev.ather.gui.AtherHudEditorScreen;
import dev.ather.module.impl.CombatHooks;
import dev.ather.module.impl.MovementHooks;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class AtherClientMod implements ClientModInitializer {
    public static final String MOD_ID = "atherclient";
    public static final String CLIENT_NAME = "ATHER CLIENT";
    public static final String SLOGAN = "Poza Grą";

    private static AtherClientMod instance;

    private EventManager eventManager;
    private DiagnosticsManager diagnosticsManager;
    private ThemeManager themeManager;
    private ModuleManager moduleManager;
    private ProfileManager profileManager;
    private HudManager hudManager;
    private RenderManager renderManager;
    private KeybindManager keybindManager;
    private ConfigManager configManager;
    private CombatHooks combatHooks;
    private MovementHooks movementHooks;

    private KeyBinding openGuiKey;
    private KeyBinding openHudEditorKey;

    @Override
    public void onInitializeClient() {
        instance = this;
        this.eventManager = new EventManager();
        this.diagnosticsManager = new DiagnosticsManager();
        this.themeManager = new ThemeManager("galaxy-violet");
        this.moduleManager = new ModuleManager();
        this.profileManager = new ProfileManager(moduleManager, themeManager);
        this.hudManager = new HudManager(moduleManager, themeManager, profileManager);
        this.renderManager = new RenderManager(themeManager);
        this.keybindManager = new KeybindManager(moduleManager, diagnosticsManager);
        this.configManager = new ConfigManager(moduleManager, profileManager, hudManager, themeManager, diagnosticsManager);
        this.combatHooks = new CombatHooks(moduleManager);
        this.movementHooks = new MovementHooks(moduleManager);

        this.configManager.loadAll();

        this.openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.atherclient.opengui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.atherclient.main"
        ));

        this.openHudEditorKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.atherclient.hudeditor",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                "category.atherclient.main"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                if (client.currentScreen instanceof AtherClickGuiScreen) {
                    client.setScreen(null);
                } else {
                    client.setScreen(new AtherClickGuiScreen(this));
                }
            }
            while (openHudEditorKey.wasPressed()) {
                client.setScreen(new AtherHudEditorScreen(this));
            }
            if (client.player != null && client.world != null) {
                combatHooks.onTick(client);
                movementHooks.onTick(client);
                keybindManager.onTick(client);
            }
        });

        HudRenderCallback.EVENT.register((context, tickCounter) ->
                hudManager.render(context, renderManager)
        );

        diagnosticsManager.info("AtherClient", "Uruchomiono ATHER CLIENT 1.21.4 (aktywny profil: " + profileManager.getActiveProfileName() + ")");
    }

    public static AtherClientMod getInstance() { return instance; }
    public EventManager getEventManager() { return eventManager; }
    public DiagnosticsManager getDiagnosticsManager() { return diagnosticsManager; }
    public ThemeManager getThemeManager() { return themeManager; }
    public ModuleManager getModuleManager() { return moduleManager; }
    public ProfileManager getProfileManager() { return profileManager; }
    public HudManager getHudManager() { return hudManager; }
    public RenderManager getRenderManager() { return renderManager; }
    public KeybindManager getKeybindManager() { return keybindManager; }
    public ConfigManager getConfigManager() { return configManager; }
    public CombatHooks getCombatHooks() { return combatHooks; }
}

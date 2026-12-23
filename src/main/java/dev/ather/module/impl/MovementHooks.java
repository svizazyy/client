package dev.ather.module.impl;

import dev.ather.core.ModuleManager;
import net.minecraft.client.MinecraftClient;

public class MovementHooks {
    private final ModuleManager moduleManager;

    public MovementHooks(ModuleManager moduleManager) {
        this.moduleManager = moduleManager;
    }

    public void onTick(MinecraftClient client) {
        if (client.player == null) return;
        if (moduleManager.isEnabled("mov-sprint") || moduleManager.isEnabled("mov-toggle-sprint")) {
            if (client.options.forwardKey.isPressed() && !client.player.isSneaking() && !client.player.horizontalCollision) {
                client.player.setSprinting(true);
            }
        }
    }
}

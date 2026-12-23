package dev.ather.mixin;

import dev.ather.AtherClientMod;
import net.minecraft.client.render.LightmapTextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LightmapTextureManager.class)
public class LightmapTextureManagerMixin {
    @ModifyVariable(method = "update", at = @At("STORE"), ordinal = 6)
    private float ather$fullbrightGamma(float gamma) {
        AtherClientMod mod = AtherClientMod.getInstance();
        if (mod != null && mod.getModuleManager().isEnabled("vis-ext-fullbright")) {
            return 1.0f;
        }
        return gamma;
    }
}

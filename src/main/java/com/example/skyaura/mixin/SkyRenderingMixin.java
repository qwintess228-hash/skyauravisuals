package com.example.skyaura.mixin;

import com.example.skyaura.SkyAuraConfig;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.SkyRenderState;
import net.minecraft.client.render.SkyRendering;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRendering.class)
public class SkyRenderingMixin {

    @Inject(method = "updateRenderState", at = @At("TAIL"))
    private void skyaura$overrideSkyColor(ClientWorld world, float tickProgress,
                                          Camera camera, SkyRenderState state,
                                          CallbackInfo ci) {
        SkyAuraConfig config = SkyAuraConfig.get();

        if (config.skyEnabled) {
            state.skyColor = 0xFF000000 | config.getSkyRgb();
        }
    }
}

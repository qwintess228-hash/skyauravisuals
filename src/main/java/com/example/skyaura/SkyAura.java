package com.example.skyaura;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SkyAura implements ModInitializer {
    public static final String MOD_ID = "skyaura";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        SkyAuraConfig.load();
        KillEffects.register();
    }
}

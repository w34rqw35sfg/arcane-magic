package com.ultimatearcane.magic;

import com.ultimatearcane.magic.registry.ModItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class UltimateArcaneMagic implements ModInitializer {
    public static final String MOD_ID = "ultimate_arcane_magic";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModItems.register();
        ServerTickEvents.END_SERVER_TICK.register(ManaService::tick);
        LOGGER.info("Ultimate Arcane Magic initialized. The arcane era begins.");
    }
}

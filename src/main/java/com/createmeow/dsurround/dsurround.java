package com.createmeow.dsurround;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

@Mod(Constants.MOD_ID)
public class dsurround {

    public static final Logger LOGGER = LogUtils.getLogger();

    public dsurround(IEventBus modBus, ModContainer container) {
        LOGGER.info("DynamicSurroundings PlayerEffect - Unofficial is loading...");

        // Register sound events
        ModSounds.SOUNDS.register(modBus);

        // Register config
        container.registerConfig(ModConfig.Type.COMMON, Config.getSpec());

        if (FMLEnvironment.dist == Dist.CLIENT) {
            dsurroundClient.init(modBus);
        }
    }
}
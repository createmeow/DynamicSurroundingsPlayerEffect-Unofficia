package com.createmeow.dsurround;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import com.createmeow.dsurround.client.SoundEventHandler;
import com.createmeow.dsurround.client.DynamicSurroundingsDetector;

public class dsurroundClient {

    public static void init(IEventBus modBus) {
        modBus.addListener(dsurroundClient::onClientSetup);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        // Detect if official DynamicSurroundings is loaded
        DynamicSurroundingsDetector.check();

        // Register client tick event handler
        NeoForge.EVENT_BUS.register(new SoundEventHandler());
    }
}
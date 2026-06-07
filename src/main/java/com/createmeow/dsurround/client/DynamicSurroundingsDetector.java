package com.createmeow.dsurround.client;

import com.createmeow.dsurround.dsurround;
import net.neoforged.fml.ModList;

/**
 * Detects if the official DynamicSurroundings mod is loaded
 * and disables conflicting features automatically.
 */
public class DynamicSurroundingsDetector {

    private static boolean dsLoaded = false;

    /**
     * Check if official DynamicSurroundings is loaded and log the result.
     * Call during client setup.
     */
    public static void check() {
        dsLoaded = ModList.get().isLoaded("dsurround");

        if (dsLoaded) {
            dsurround.LOGGER.info("Official DynamicSurroundings detected! Conflicting features will be disabled.");
        } else {
            dsurround.LOGGER.info("No official DynamicSurroundings detected. All features enabled.");
        }
    }

    /**
     * Returns true if the official DynamicSurroundings mod is loaded.
     */
    public static boolean isDSLoaded() {
        return dsLoaded;
    }
}
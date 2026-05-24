package com.createmeow.dsurround;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import org.slf4j.Logger;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(dsurround.MODID)
public class dsurround {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "dsurround";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public dsurround(IEventBus modEventBus, ModContainer modContainer) {
        // 注册音效系统到模组事件总线
        ModSounds.SOUND_EVENTS.register(modEventBus);

        // 注册配置
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        LOGGER.info("Dynamic Surroundings - Player Effects module loaded");
        LOGGER.info("Mod ID: {}, Version: {}", MODID, modContainer.getModInfo().getVersion().toString());
    }
}

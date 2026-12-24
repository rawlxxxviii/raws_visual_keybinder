package com.gmail.rawlxxxviii.raws_visual_keybinder;

import com.gmail.rawlxxxviii.raws_visual_keybinder.config.ClientConfig;
import com.gmail.rawlxxxviii.raws_visual_keybinder.event.ClientEvents;
import com.gmail.rawlxxxviii.raws_visual_keybinder.util.FileUtil;
import com.gmail.rawlxxxviii.raws_visual_keybinder.util.KeyBinding;
import com.mojang.logging.LogUtils;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import org.slf4j.Logger;

public class VisualKeybinderMod implements ClientModInitializer {
    public static final String MODID = "raws_visual_keybinder";
    public static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onInitializeClient() {
        ClientConfig.load();
        KeyBinding.register();
        ClientEvents.register();

        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            FileUtil.loadPresetOnFirstStartup();
        });
    }
}

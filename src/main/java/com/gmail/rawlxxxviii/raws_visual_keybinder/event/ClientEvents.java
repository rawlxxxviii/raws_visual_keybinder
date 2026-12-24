package com.gmail.rawlxxxviii.raws_visual_keybinder.event;

import com.gmail.rawlxxxviii.raws_visual_keybinder.util.FileUtil;
import com.gmail.rawlxxxviii.raws_visual_keybinder.util.KeyBinding;
import com.gmail.rawlxxxviii.raws_visual_keybinder.screen.AlternativeKeybindScreen;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;

public class ClientEvents {
    private static boolean firstStartupChecked = false;

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(ClientEvents::onClientTick);
    }

    private static void onClientTick(Minecraft client) {
        if (client.player == null) {
            return;
        }

        if (!firstStartupChecked) {
            FileUtil.loadPresetOnFirstStartup();
            firstStartupChecked = true;
        }

        while (KeyBinding.OPEN_VISUAL_KEYBIND_SCREEN.consumeClick()) {
            client.gui.setScreen(new AlternativeKeybindScreen(client.gui.screen(), client.options));
        }

        while (KeyBinding.SWITCH_TO_PRESET_1.consumeClick()) {
            FileUtil.loadPresetOnKeybind(1);
        }

        while (KeyBinding.SWITCH_TO_PRESET_2.consumeClick()) {
            FileUtil.loadPresetOnKeybind(2);
        }

        while (KeyBinding.SWITCH_TO_PRESET_3.consumeClick()) {
            FileUtil.loadPresetOnKeybind(3);
        }

        while (KeyBinding.SWITCH_TO_PRESET_4.consumeClick()) {
            FileUtil.loadPresetOnKeybind(4);
        }

        while (KeyBinding.SWITCH_TO_PRESET_5.consumeClick()) {
            FileUtil.loadPresetOnKeybind(5);
        }
    }
}

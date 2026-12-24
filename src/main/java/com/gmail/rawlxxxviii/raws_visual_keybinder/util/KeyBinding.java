package com.gmail.rawlxxxviii.raws_visual_keybinder.util;

import com.gmail.rawlxxxviii.raws_visual_keybinder.VisualKeybinderMod;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public class KeyBinding {
    public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(VisualKeybinderMod.MODID, "raws_visual_keybinder")
    );

    public static final String KEY_OPEN_VISUAL_KEYBIND_SCREEN = "key.raws_visual_keybinder.open_visual_keybind_screen";
    public static final String KEY_SWITCH_TO_PRESET_1 = "key.raws_visual_keybinder.switch_to_preset_1";
    public static final String KEY_SWITCH_TO_PRESET_2 = "key.raws_visual_keybinder.switch_to_preset_2";
    public static final String KEY_SWITCH_TO_PRESET_3 = "key.raws_visual_keybinder.switch_to_preset_3";
    public static final String KEY_SWITCH_TO_PRESET_4 = "key.raws_visual_keybinder.switch_to_preset_4";
    public static final String KEY_SWITCH_TO_PRESET_5 = "key.raws_visual_keybinder.switch_to_preset_5";

    public static final KeyMapping OPEN_VISUAL_KEYBIND_SCREEN = new KeyMapping(
            KEY_OPEN_VISUAL_KEYBIND_SCREEN,
            InputConstants.KEY_F10,
            CATEGORY
    );

    public static final KeyMapping SWITCH_TO_PRESET_1 = new KeyMapping(
            KEY_SWITCH_TO_PRESET_1,
            InputConstants.UNKNOWN.getValue(),
            CATEGORY
    );

    public static final KeyMapping SWITCH_TO_PRESET_2 = new KeyMapping(
            KEY_SWITCH_TO_PRESET_2,
            InputConstants.UNKNOWN.getValue(),
            CATEGORY
    );

    public static final KeyMapping SWITCH_TO_PRESET_3 = new KeyMapping(
            KEY_SWITCH_TO_PRESET_3,
            InputConstants.UNKNOWN.getValue(),
            CATEGORY
    );

    public static final KeyMapping SWITCH_TO_PRESET_4 = new KeyMapping(
            KEY_SWITCH_TO_PRESET_4,
            InputConstants.UNKNOWN.getValue(),
            CATEGORY
    );

    public static final KeyMapping SWITCH_TO_PRESET_5 = new KeyMapping(
            KEY_SWITCH_TO_PRESET_5,
            InputConstants.UNKNOWN.getValue(),
            CATEGORY
    );

    public static void register() {
        KeyMappingHelper.registerKeyMapping(OPEN_VISUAL_KEYBIND_SCREEN);
        KeyMappingHelper.registerKeyMapping(SWITCH_TO_PRESET_1);
        KeyMappingHelper.registerKeyMapping(SWITCH_TO_PRESET_2);
        KeyMappingHelper.registerKeyMapping(SWITCH_TO_PRESET_3);
        KeyMappingHelper.registerKeyMapping(SWITCH_TO_PRESET_4);
        KeyMappingHelper.registerKeyMapping(SWITCH_TO_PRESET_5);
    }
}

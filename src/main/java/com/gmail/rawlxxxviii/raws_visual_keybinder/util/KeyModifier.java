package com.gmail.rawlxxxviii.raws_visual_keybinder.util;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.network.chat.Component;

public enum KeyModifier {
    CONTROL,
    SHIFT,
    ALT,
    NONE;

    public static final KeyModifier[] MODIFIER_VALUES = {SHIFT, CONTROL, ALT};

    public static KeyModifier getActiveModifier() {
        for (KeyModifier keyModifier : MODIFIER_VALUES) {
            if (keyModifier.isActive()) {
                return keyModifier;
            }
        }
        return NONE;
    }

    public static boolean isKeyCodeModifier(InputConstants.Key keyCode) {
        if (keyCode.getType() != InputConstants.Type.KEYBOARD) {
            return false;
        }
        int code = keyCode.getValue();
        return code == InputConstants.KEY_LCONTROL || code == InputConstants.KEY_RCONTROL
                || code == InputConstants.KEY_LSHIFT || code == InputConstants.KEY_RSHIFT
                || code == InputConstants.KEY_LALT || code == InputConstants.KEY_RALT;
    }

    public static KeyModifier valueFromString(String stringValue) {
        try {
            return valueOf(stringValue);
        } catch (NullPointerException | IllegalArgumentException e) {
            return NONE;
        }
    }

    public boolean isActive() {
        return switch (this) {
            case CONTROL -> InputConstants.isKeyDown(InputConstants.KEY_LCONTROL)
                    || InputConstants.isKeyDown(InputConstants.KEY_RCONTROL);
            case SHIFT -> InputConstants.isKeyDown(InputConstants.KEY_LSHIFT)
                    || InputConstants.isKeyDown(InputConstants.KEY_RSHIFT);
            case ALT -> InputConstants.isKeyDown(InputConstants.KEY_LALT)
                    || InputConstants.isKeyDown(InputConstants.KEY_RALT);
            case NONE -> true;
        };
    }

    public boolean matches(InputConstants.Key key) {
        if (key.getType() != InputConstants.Type.KEYBOARD) {
            return false;
        }
        int code = key.getValue();
        return switch (this) {
            case CONTROL -> code == InputConstants.KEY_LCONTROL || code == InputConstants.KEY_RCONTROL;
            case SHIFT -> code == InputConstants.KEY_LSHIFT || code == InputConstants.KEY_RSHIFT;
            case ALT -> code == InputConstants.KEY_LALT || code == InputConstants.KEY_RALT;
            case NONE -> false;
        };
    }

    public Component getCombinedName(InputConstants.Key key, java.util.function.Supplier<Component> defaultLogic) {
        return switch (this) {
            case CONTROL -> Component.literal("CTRL + ").append(defaultLogic.get());
            case SHIFT -> Component.literal("SHIFT + ").append(defaultLogic.get());
            case ALT -> Component.literal("ALT + ").append(defaultLogic.get());
            case NONE -> defaultLogic.get();
        };
    }
}

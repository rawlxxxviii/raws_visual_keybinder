package com.gmail.rawlxxxviii.raws_visual_keybinder.util;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

public class KeyUtil {

    public static KeyModifier getActiveKeyModifier() {
        return KeyModifier.getActiveModifier();
    }

    public static boolean hasConflict(KeyMapping[] keyMappings) {
        for (int i = 0; i < keyMappings.length; i++) {
            for (int j = 0; j < keyMappings.length; j++) {
                if (i == j) {
                    continue;
                }
                if (keyMappings[i].same(keyMappings[j])) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean hasDefaultConflict(KeyMapping[] keyMappings, KeyMapping item) {
        KeyMappingExtension itemExt = (KeyMappingExtension) item;
        for (KeyMapping keyMapping : keyMappings) {
            if (keyMapping.getName().equals(item.getName())) {
                continue;
            }
            if (isDefaultConflicting(keyMapping, itemExt.visual_keybinder$getKeyConflictContext(), item.getDefaultKey(), KeyModifier.NONE)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isDefaultConflicting(KeyMapping keyMappingA, KeyConflictContext keyConflictContextB, InputConstants.Key keyB, KeyModifier keyModifierB) {
        if (keyMappingA.isUnbound() || keyB.equals(InputConstants.UNKNOWN)) {
            return false;
        }

        KeyMappingExtension extA = (KeyMappingExtension) keyMappingA;
        KeyConflictContext contextA = extA.visual_keybinder$getKeyConflictContext();
        InputConstants.Key keyA = extA.visual_keybinder$getKey();

        if (contextA.conflicts(keyConflictContextB) || keyConflictContextB.conflicts(contextA)) {
            KeyModifier keyModifier = extA.visual_keybinder$getKeyModifier();
            if (keyModifier.matches(keyB) || keyModifierB.matches(keyA)) {
                return true;
            } else if (keyA.equals(keyB)) {
                return keyModifier == keyModifierB ||
                        (contextA.conflicts(KeyConflictContext.IN_GAME) &&
                                (keyModifier == KeyModifier.NONE || keyModifierB == KeyModifier.NONE));
            }
        }
        return keyA.equals(keyB);
    }

    public static boolean hasConflict(KeyMapping[] keyMappings, KeyMapping item) {
        for (KeyMapping keyMapping : keyMappings) {
            if (keyMapping.getName().equals(item.getName())) {
                continue;
            }
            if (keyMapping.isUnbound() || item.isUnbound()) {
                continue;
            }
            if (keyMapping.same(item)) {
                return true;
            }
        }
        return false;
    }
}

package com.gmail.rawlxxxviii.raws_visual_keybinder.util;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

public interface KeyMappingExtension {
    InputConstants.Key visual_keybinder$getKey();

    KeyModifier visual_keybinder$getKeyModifier();

    void visual_keybinder$setKeyModifier(KeyModifier keyModifier);

    void visual_keybinder$setKeyModifierAndCode(KeyModifier keyModifier, InputConstants.Key keyCode);

    KeyConflictContext visual_keybinder$getKeyConflictContext();

    void visual_keybinder$setKeyConflictContext(KeyConflictContext keyConflictContext);

    boolean visual_keybinder$hasKeyModifierConflict(KeyMapping other);
}

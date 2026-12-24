package com.gmail.rawlxxxviii.raws_visual_keybinder.mixin;

import com.gmail.rawlxxxviii.raws_visual_keybinder.util.KeyMappingExtension;
import com.gmail.rawlxxxviii.raws_visual_keybinder.util.KeyModifier;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

@Mixin(Options.class)
public abstract class OptionsMixin {

    @Shadow
    @Final
    public KeyMapping[] keyMappings;

    @Shadow
    @Final
    private File optionsFile;

    @Inject(method = "load", at = @At("RETURN"))
    private void visual_keybinder$loadKeyModifiers(CallbackInfo ci) {
        if (!this.optionsFile.exists()) {
            return;
        }
        try {
            List<String> lines = Files.readAllLines(this.optionsFile.toPath(), StandardCharsets.UTF_8);
            for (String line : lines) {
                if (!line.startsWith("key_")) {
                    continue;
                }
                int colonIndex = line.indexOf(':');
                if (colonIndex == -1) {
                    continue;
                }
                String keyName = line.substring(0, colonIndex);
                String value = line.substring(colonIndex + 1);
                int secondColon = value.lastIndexOf(':');
                if (secondColon == -1) {
                    continue;
                }
                String keyPart = value.substring(0, secondColon);
                String modPart = value.substring(secondColon + 1);
                KeyModifier modifier = KeyModifier.valueFromString(modPart);
                if (modifier != KeyModifier.NONE) {
                    for (KeyMapping mapping : this.keyMappings) {
                        if (("key_" + mapping.getName()).equals(keyName)) {
                            ((KeyMappingExtension) mapping).visual_keybinder$setKeyModifierAndCode(
                                    modifier,
                                    InputConstants.getKey(keyPart)
                            );
                            break;
                        }
                    }
                }
            }
            KeyMapping.resetMapping();
        } catch (Exception ignored) {
        }
    }

    @Inject(method = "save", at = @At("RETURN"))
    private void visual_keybinder$saveKeyModifiers(CallbackInfo ci) {
        if (!this.optionsFile.exists()) {
            return;
        }
        try {
            List<String> lines = Files.readAllLines(this.optionsFile.toPath(), StandardCharsets.UTF_8);
            boolean modified = false;
            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);
                if (!line.startsWith("key_")) {
                    continue;
                }
                for (KeyMapping mapping : this.keyMappings) {
                    String prefix = "key_" + mapping.getName() + ":";
                    if (line.startsWith(prefix)) {
                        KeyModifier modifier = ((KeyMappingExtension) mapping).visual_keybinder$getKeyModifier();
                        if (modifier != KeyModifier.NONE) {
                            lines.set(i, prefix + mapping.saveString() + ":" + modifier.name());
                            modified = true;
                        }
                        break;
                    }
                }
            }
            if (modified) {
                try (PrintWriter writer = new PrintWriter(this.optionsFile, StandardCharsets.UTF_8)) {
                    for (String line : lines) {
                        writer.println(line);
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }
}

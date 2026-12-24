package com.gmail.rawlxxxviii.raws_visual_keybinder.screen;

import com.gmail.rawlxxxviii.raws_visual_keybinder.KeybindingPreset;
import com.gmail.rawlxxxviii.raws_visual_keybinder.ui_list.KeyPresetOptionsList;
import com.gmail.rawlxxxviii.raws_visual_keybinder.util.FileUtil;
import com.gmail.rawlxxxviii.raws_visual_keybinder.util.KeyMappingExtension;
import com.gmail.rawlxxxviii.raws_visual_keybinder.util.KeyModifier;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.awt.Color;

public class PresetsScreen extends OptionsSubScreen {

    private EditBox newPresetNameEditBox;
    private Button saveNewPresetButton;
    private KeyPresetOptionsList keyPresetOptionsList;

    public PresetsScreen(Screen screen, Options options) {
        super(screen, options, Component.literal("Keybinding presets"));
    }

    @Override
    protected void init() {
        int uiWidth = 400;
        int uiLeft = width / 2 - uiWidth / 2;
        int uiTop = 40;
        int bottomPadding = 50;
        int uiHeight = height - uiTop - bottomPadding;

        addRenderableWidget(
                new Button.Builder(CommonComponents.GUI_DONE,
                        (button) -> onClose()
                )
                        .pos(width / 2 - 75, this.height - 25)
                        .size(150, 20)
                        .build()
        );

        newPresetNameEditBox = addWidget(
                new EditBox(
                        font,
                        uiLeft + 1,
                        uiTop,
                        uiWidth - 100 - 10,
                        20,
                        Component.literal("new preset name")
                )
        );

        saveNewPresetButton = addRenderableWidget(
                new Button.Builder(
                        Component.literal("Save preset"),
                        (button) -> savePreset(newPresetNameEditBox.getValue())
                )
                        .pos(newPresetNameEditBox.getX() + newPresetNameEditBox.getWidth() + 10, uiTop)
                        .size(100, 20)
                        .build()
        );

        keyPresetOptionsList = addWidget(new KeyPresetOptionsList(
                this,
                minecraft,
                options,
                uiLeft,
                uiTop + 30,
                uiWidth,
                uiHeight - 30
        ));
    }

    @Override
    protected void repositionElements() {
        this.rebuildWidgets();
    }

    @Override
    protected void rebuildWidgets() {
        this.clearWidgets();
        this.clearFocus();
        this.init();
        this.setInitialFocus();
    }

    @Override
    protected void addOptions() {
    }

    public void savePreset(String name) {
        name = FileUtil.sanitizeString(name);

        if (name.isBlank()) {
            return;
        }

        try {
            FileUtil.savePreset(options, name);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }

        rebuildWidgets();
    }

    public void deletePreset(String name) {
        try {
            FileUtil.deletePreset(name);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }

        rebuildWidgets();
    }

    public void loadPreset(String name) {
        try {
            FileUtil.loadPreset(options, name);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }

        rebuildWidgets();
    }

    public void unbindAll() {
        for (KeyMapping keymapping : this.options.keyMappings) {
            ((KeyMappingExtension) keymapping).visual_keybinder$setKeyModifierAndCode(KeyModifier.NONE, InputConstants.UNKNOWN);
        }
        options.save();
        KeyMapping.resetMapping();
        rebuildWidgets();
    }

    public void resetAll() {
        for (KeyMapping keymapping : this.options.keyMappings) {
            ((KeyMappingExtension) keymapping).visual_keybinder$setKeyModifierAndCode(KeyModifier.NONE, keymapping.getDefaultKey());
        }
        options.save();
        KeyMapping.resetMapping();
        rebuildWidgets();
    }

    @Override
    public void setFocused(@Nullable GuiEventListener listener) {
        var currentFocused = getFocused();
        if (currentFocused instanceof EditBox editBox && !currentFocused.equals(listener)) {
            editBox.setFocused(false);
        }
        super.setFocused(listener);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);

        guiGraphics.centeredText(this.font, this.title, this.width / 2, 16, 16777215);

        saveNewPresetButton.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
        newPresetNameEditBox.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);

        if (this.newPresetNameEditBox.getValue().isEmpty()) {
            guiGraphics.text(
                    font,
                    Component.literal("Preset name"),
                    newPresetNameEditBox.getX() + 4,
                    newPresetNameEditBox.getY() + 6,
                    Color.darkGray.getRGB()
            );
        }

        keyPresetOptionsList.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
    }

    public boolean isPresetActive(KeybindingPreset keybindingPreset) {
        if (options.keyMappings.length != keybindingPreset.getLines().size()) {
            return false;
        }

        for (var keymapping : options.keyMappings) {
            KeyModifier presetKeyModifier = KeyModifier.NONE;
            String mappingName = keymapping.getName();

            var presetItem = keybindingPreset.getLines().stream()
                    .filter(x -> x.startsWith(mappingName + ":"))
                    .findFirst()
                    .orElse(null);
            if (presetItem == null) {
                return false;
            }
            var split = presetItem.split(":");
            if (split.length < 2) {
                return false;
            }

            InputConstants.Key presetKey = InputConstants.getKey(split[1]);

            if (split.length == 3) {
                presetKeyModifier = KeyModifier.valueFromString(split[2]);
            }

            KeyMappingExtension ext = (KeyMappingExtension) keymapping;
            if (!presetKey.equals(ext.visual_keybinder$getKey())
                    || presetKeyModifier != ext.visual_keybinder$getKeyModifier()) {
                return false;
            }
        }
        return true;
    }

    public boolean hasNonDefaultBindings() {
        for (KeyMapping keymapping : this.options.keyMappings) {
            if (!keymapping.isDefault()) {
                return true;
            }
        }
        return false;
    }

    public boolean hasBoundBindings() {
        for (KeyMapping keymapping : this.options.keyMappings) {
            if (!keymapping.isUnbound()) {
                return true;
            }
        }
        return false;
    }
}

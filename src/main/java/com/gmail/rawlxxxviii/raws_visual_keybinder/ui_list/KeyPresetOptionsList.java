package com.gmail.rawlxxxviii.raws_visual_keybinder.ui_list;

import com.gmail.rawlxxxviii.raws_visual_keybinder.KeybindingPreset;
import com.gmail.rawlxxxviii.raws_visual_keybinder.screen.AlternativeKeybindScreen;
import com.gmail.rawlxxxviii.raws_visual_keybinder.screen.PresetsScreen;
import com.gmail.rawlxxxviii.raws_visual_keybinder.util.FileUtil;
import com.google.common.collect.ImmutableList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;

import java.awt.Color;
import java.util.List;

public class KeyPresetOptionsList extends ContainerObjectSelectionList<KeyPresetOptionsList.Entry> {

    private final PresetsScreen parentScreen;
    protected final Options options;

    private final int left;

    public KeyPresetOptionsList(PresetsScreen parentScreen, Minecraft minecraft, Options options, int left, int top, int width, int height) {
        super(minecraft, width, height, top, 26);
        this.options = options;
        this.height = height;
        this.left = left;
        this.parentScreen = parentScreen;

        buildEntries();
    }

    @Override
    public int getX() {
        return left;
    }

    private void buildEntries() {
        clearEntries();

        var presets = FileUtil.getPresets();
        if (presets == null) {
            return;
        }

        for (var preset : presets) {
            addEntry(new PresetEntry(preset, parentScreen.isPresetActive(preset)));
        }

        addEntry(new EmptyEntry());
        addEntry(new ResetAllEntry());
        addEntry(new UnbindAllEntry());
    }

    public void onBindingsUpdated() {
        buildEntries();
        setScrollAmount(scrollAmount());
    }

    @Override
    public int getRowWidth() {
        return width;
    }

    @Override
    protected int scrollBarX() {
        return this.width + this.getRowLeft() - 8;
    }

    public abstract static class Entry extends ContainerObjectSelectionList.Entry<Entry> {
    }

    public class PresetEntry extends Entry {
        private final KeybindingPreset keybindingPreset;
        private final Button saveButton;
        private final Button loadButton;
        private final Button deleteButton;
        private final boolean isPresetActive;

        PresetEntry(KeybindingPreset keybindingPreset, boolean isPresetActive) {
            this.keybindingPreset = keybindingPreset;
            this.isPresetActive = isPresetActive;

            int buttonWidth = 50;

            this.saveButton = new Button.Builder(Component.literal("Save"),
                    (button) -> parentScreen.savePreset(keybindingPreset.getName()))
                    .pos(getRight() - (buttonWidth + 5) * 3, 0)
                    .size(buttonWidth, 20)
                    .build();
            this.saveButton.active = !keybindingPreset.isReadOnly();

            this.loadButton = new Button.Builder(Component.literal("Load"),
                    (button) -> parentScreen.loadPreset(keybindingPreset.getName()))
                    .pos(getRight() - (buttonWidth + 5) * 2, 0)
                    .size(buttonWidth, 20)
                    .build();
            this.loadButton.active = !isPresetActive;

            this.deleteButton = new Button.Builder(
                    Component.literal("Delete"),
                    (button) -> parentScreen.deletePreset(keybindingPreset.getName())
            )
                    .pos(getRight() - buttonWidth - 5, 0)
                    .size(buttonWidth, 20)
                    .build();
            this.deleteButton.active = !keybindingPreset.isReadOnly();
        }

        public Button getLoadButton() {
            return loadButton;
        }

        public Button getSaveButton() {
            return saveButton;
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return ImmutableList.of(this.saveButton, this.loadButton, this.deleteButton);
        }

        @Override
        public void extractContent(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, boolean isHovered, float partialTick) {
            int y = getContentY();

            guiGraphics.text(
                    Minecraft.getInstance().font,
                    Component.literal(this.keybindingPreset.getName()),
                    getRowLeft() + 5,
                    y + 6,
                    isPresetActive ? AlternativeKeybindScreen.ACTIVE_COLOR : Color.white.getRGB()
            );

            this.saveButton.setY(y);
            this.saveButton.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);

            this.loadButton.setY(y);
            this.loadButton.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);

            this.deleteButton.setY(y);
            int deleteColor = this.deleteButton.active ? AlternativeKeybindScreen.DANGER_COLOR : Color.GRAY.getRGB();
            this.deleteButton.setMessage(Component.literal("Delete").withColor(deleteColor));
            this.deleteButton.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return List.of();
        }
    }

    public class UnbindAllEntry extends Entry {
        private final Button button;

        UnbindAllEntry() {
            int buttonWidth = 50;
            this.button = new Button.Builder(
                    Component.literal("Unbind"),
                    (button) -> parentScreen.unbindAll()
            )
                    .pos(getRight() - (buttonWidth + 5) * 3, 0)
                    .size(100, 20)
                    .build();
            this.button.active = parentScreen.hasBoundBindings();
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return ImmutableList.of(this.button);
        }

        @Override
        public void extractContent(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, boolean isHovered, float partialTick) {
            int y = getContentY();

            guiGraphics.text(
                    Minecraft.getInstance().font,
                    Component.literal("Unbind all keybindings"),
                    getRowLeft() + 5,
                    y + 6,
                    parentScreen.hasBoundBindings() ? Color.LIGHT_GRAY.getRGB() : AlternativeKeybindScreen.ACTIVE_COLOR
            );

            this.button.setY(y);
            this.button.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return List.of();
        }
    }

    public class EmptyEntry extends Entry {
        EmptyEntry() {
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return ImmutableList.of();
        }

        @Override
        public void extractContent(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, boolean isHovered, float partialTick) {
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return List.of();
        }
    }

    public class ResetAllEntry extends Entry {
        private final Button button;

        ResetAllEntry() {
            int buttonWidth = 50;
            this.button = new Button.Builder(
                    Component.literal("Reset"),
                    (button) -> parentScreen.resetAll()
            )
                    .pos(getRight() - (buttonWidth + 5) * 3, 0)
                    .size(100, 20)
                    .build();

            this.button.active = parentScreen.hasNonDefaultBindings();
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return ImmutableList.of(this.button);
        }

        @Override
        public void extractContent(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, boolean isHovered, float partialTick) {
            int y = getContentY();

            guiGraphics.text(
                    Minecraft.getInstance().font,
                    Component.literal("Reset to defaults"),
                    getRowLeft() + 5,
                    y + 6,
                    parentScreen.hasNonDefaultBindings() ? Color.LIGHT_GRAY.getRGB() : AlternativeKeybindScreen.ACTIVE_COLOR
            );

            this.button.setY(y);
            this.button.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return List.of();
        }
    }
}

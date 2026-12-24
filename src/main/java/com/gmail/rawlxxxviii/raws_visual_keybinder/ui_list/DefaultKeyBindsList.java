package com.gmail.rawlxxxviii.raws_visual_keybinder.ui_list;

import com.gmail.rawlxxxviii.raws_visual_keybinder.screen.AlternativeKeybindScreen;
import com.gmail.rawlxxxviii.raws_visual_keybinder.util.KeyMappingExtension;
import com.gmail.rawlxxxviii.raws_visual_keybinder.util.KeyModifier;
import com.gmail.rawlxxxviii.raws_visual_keybinder.util.KeyUtil;
import com.google.common.collect.ImmutableList;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;
import org.apache.commons.lang3.ArrayUtils;

import java.awt.Color;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class DefaultKeyBindsList extends ContainerObjectSelectionList<DefaultKeyBindsList.Entry> {

    private final AlternativeKeybindScreen parentScreen;
    private final Options options;

    private String filterKeyName = "";
    private String filterCategoryName = "";

    public DefaultKeyBindsList(AlternativeKeybindScreen parentScreen, Minecraft minecraft, int width, int height, int y, int itemHeight, Options options) {
        super(minecraft, width, height, y, itemHeight);
        this.parentScreen = parentScreen;
        this.options = options;

        refreshEntries();
    }

    public void setFilterKeyName(String filter) {
        this.filterKeyName = filter == null ? "" : filter.toLowerCase();
        this.setScrollAmount(0);
        refreshEntries();
    }

    public void setFilterCategoryName(String filter) {
        this.filterCategoryName = filter == null ? "" : filter.toLowerCase();
        this.setScrollAmount(0);
        refreshEntries();
    }

    public void refreshEntries() {
        this.clearEntries();
        KeyMapping[] keyMappings = ArrayUtils.clone(options.keyMappings);
        Arrays.sort(keyMappings);
        KeyMapping.Category currentCategory = null;

        this.addEntry(new TitleEntry(Component.literal("All keybindings"), Color.WHITE.getRGB()));

        for (KeyMapping keyMapping : keyMappings) {
            Component nameComponent = Component.translatable(keyMapping.getName());
            Component categoryComponent = keyMapping.getCategory().label();

            if (!filterKeyName.isEmpty() && !nameComponent.getString().toLowerCase().contains(filterKeyName)) {
                continue;
            }
            if (!filterCategoryName.isEmpty() && !categoryComponent.getString().toLowerCase().contains(filterCategoryName)) {
                continue;
            }

            if (keyMapping.getCategory() != currentCategory) {
                currentCategory = keyMapping.getCategory();
                this.addEntry(new CategoryEntry(categoryComponent));
            }

            boolean isConflicting = KeyUtil.hasConflict(options.keyMappings, keyMapping);
            boolean isDefaultConflicting = KeyUtil.hasDefaultConflict(options.keyMappings, keyMapping);

            this.addEntry(new KeyEntry(keyMapping, nameComponent, isConflicting, isDefaultConflicting));
        }

        this.addEntry(new EmptyEntry());
    }

    @Override
    protected int scrollBarX() {
        return this.getRight() - 6;
    }

    @Override
    public int getRowWidth() {
        return this.width - 12;
    }

    public abstract static class Entry extends ContainerObjectSelectionList.Entry<Entry> {
    }

    public class TitleEntry extends Entry {
        final Component name;
        private final int color;

        public TitleEntry(Component name, int color) {
            this.name = name;
            this.color = color;
        }

        @Override
        public void extractContent(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, boolean isHovered, float partialTick) {
            guiGraphics.text(minecraft.font, this.name, getContentX() + 5, getContentY() + getContentHeight() - 10, color);
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return List.of();
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return List.of();
        }
    }

    public class CategoryEntry extends Entry {
        final Component name;

        public CategoryEntry(Component name) {
            this.name = name;
        }

        @Override
        public void extractContent(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, boolean isHovered, float partialTick) {
            guiGraphics.text(minecraft.font, this.name, getContentX() + 5, getContentY() + getContentHeight() - 10, AlternativeKeybindScreen.CATEGORY_COLOR);
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return List.of();
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return List.of();
        }
    }

    public static class EmptyEntry extends Entry {
        public EmptyEntry() {
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return List.of();
        }

        @Override
        public void extractContent(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, boolean isHovered, float partialTick) {
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return List.of();
        }
    }

    public class KeyEntry extends Entry {
        private final KeyMapping key;
        private final Component name;
        private final Button changeButton;
        private final Button resetButton;
        private final boolean isConflicting;
        private final boolean isDefaultConflicting;

        KeyEntry(final KeyMapping keyMapping, final Component name, boolean isConflicting, boolean isDefaultConflicting) {
            this.key = keyMapping;
            this.name = name;
            this.isConflicting = isConflicting;
            this.isDefaultConflicting = isDefaultConflicting;
            this.changeButton = new Button.Builder(
                    name,
                    (button) -> DefaultKeyBindsList.this.parentScreen.setKeyMappingToChange(keyMapping)
            )
                    .pos(0, 0)
                    .size(100, 20)
                    .build();

            this.resetButton = new Button.Builder(
                    Component.literal("(").append(key.getDefaultKey().getDisplayName().getString()).append(")"),
                    (button) -> {
                        ((KeyMappingExtension) this.key).visual_keybinder$setKeyModifierAndCode(KeyModifier.NONE, this.key.getDefaultKey());
                        options.save();
                        KeyMapping.resetMapping();
                        DefaultKeyBindsList.this.parentScreen.onBindingsChanged();
                    }
            )
                    .pos(0, 0)
                    .size(90, 20)
                    .build();
        }

        public boolean isConflicting() {
            return isConflicting;
        }

        public Button getChangeButton() {
            return changeButton;
        }

        public Button getResetButton() {
            return resetButton;
        }

        @Override
        public void extractContent(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, boolean isHovered, float partialTick) {
            int x = getContentX();
            int y = getContentY();
            int contentHeight = getContentHeight();

            guiGraphics.text(minecraft.font, this.name, x + 5, y + contentHeight - 10, 16777215);

            this.changeButton.setX(x + (int) ((float) getWidth() * .43F));
            this.changeButton.setY(y);
            this.changeButton.setWidth(Math.max(40, Math.min(120, (int) ((float) getWidth() * .27F))));
            int changeColor = key.isUnbound() ? AlternativeKeybindScreen.UNBOUND_COLOR : isConflicting ? AlternativeKeybindScreen.CONFLICT_COLOR : 16777215;
            Component changeLabel = parentScreen.getKeyMappingToChange() == key ? Component.literal("> ... <") : this.key.getTranslatedKeyMessage();
            this.changeButton.setMessage(changeLabel.copy().withColor(changeColor));
            this.changeButton.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);

            this.resetButton.setX(this.changeButton.getX() + this.changeButton.getWidth() + 2);
            this.resetButton.setWidth(Math.max(40, Math.min(120, (int) ((float) getWidth() * .23F))));
            this.resetButton.setY(y);
            this.resetButton.active = !this.key.isDefault();
            int resetColor = key.isDefault() ? Color.gray.getRGB() : isDefaultConflicting ? AlternativeKeybindScreen.CONFLICT_COLOR : AlternativeKeybindScreen.RESET_COLOR;
            this.resetButton.setMessage(this.resetButton.getMessage().copy().withColor(resetColor));
            this.resetButton.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return ImmutableList.of(this.changeButton, this.resetButton);
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return Collections.emptyList();
        }
    }
}

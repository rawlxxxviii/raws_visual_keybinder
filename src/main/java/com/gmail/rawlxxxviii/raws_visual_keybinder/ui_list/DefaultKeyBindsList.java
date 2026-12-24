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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DefaultKeyBindsList extends ContainerObjectSelectionList<DefaultKeyBindsList.Entry> {
    private final AlternativeKeybindScreen parentScreen;
    protected final Options options;

    private String categoryFilter = "";
    private String keyMappingFilter = "";

    private final int left;

    public DefaultKeyBindsList(AlternativeKeybindScreen parentScreen, Minecraft minecraft, int width, int height, int top, int itemHeight, Options options) {
        super(minecraft, width, height, top, itemHeight);
        this.parentScreen = parentScreen;
        this.options = options;
        this.left = this.getX();
    }

    public DefaultKeyBindsList(AlternativeKeybindScreen parentScreen, Minecraft minecraft, Options options, int left, int top, int width, int height) {
        super(minecraft, width, height, top, 20);
        this.parentScreen = parentScreen;
        this.options = options;
        this.left = left;
        this.setX(left);
        buildEntries();
    }

    public void setFilterCategoryName(String value) {
        setCategoryFilter(value);
    }

    public void setFilterKeyName(String value) {
        setKeyMappingFilter(value);
    }

    public void setCategoryFilter(String value) {
        categoryFilter = value == null ? "" : value;
        buildEntries();
    }

    public void setKeyMappingFilter(String value) {
        keyMappingFilter = value == null ? "" : value;
        buildEntries();
    }

    public void refreshEntries() {
        buildEntries();
    }

    public void onBindingsUpdated() {
        buildEntries();
    }

    private boolean isFilterMatch(String value, String filter) {
        return value.toLowerCase().contains(filter.toLowerCase());
    }

    private boolean hasFilterMatch(List<String> list, String filter) {
        for (String s : list) {
            if (isFilterMatch(s, filter)) {
                return true;
            }
        }
        return false;
    }

    private void buildEntries() {
        clearEntries();

        KeyMapping[] allKeyMappings = ArrayUtils.clone(options.keyMappings);
        Arrays.sort(allKeyMappings);

        Map<KeyMapping.Category, List<KeyMapping>> categoryMappingsGroup = new HashMap<>();

        for (KeyMapping keyMapping : allKeyMappings) {
            KeyMapping.Category category = keyMapping.getCategory();
            categoryMappingsGroup.computeIfAbsent(category, k -> new ArrayList<>()).add(keyMapping);
        }

        categoryMappingsGroup.forEach((category, keyMappings) -> {
            Component categoryLabel = category.label();
            if (!categoryFilter.isEmpty() && !isFilterMatch(categoryLabel.getString(), categoryFilter)) {
                return;
            }

            if (!keyMappingFilter.isEmpty()
                    && !hasFilterMatch(
                            keyMappings.stream().map(x -> Component.translatable(x.getName()).getString()).toList(),
                            keyMappingFilter
                    )) {
                return;
            }

            this.addEntry(new CategoryEntry(categoryLabel));

            for (KeyMapping keyMapping : keyMappings) {
                if (keyMappingFilter.isEmpty()
                        || isFilterMatch(Component.translatable(keyMapping.getName()).getString(), keyMappingFilter)) {
                    this.addEntry(
                            new KeyEntry(
                                    keyMapping,
                                    Component.translatable(keyMapping.getName()),
                                    KeyUtil.hasConflict(allKeyMappings, keyMapping),
                                    KeyUtil.hasDefaultConflict(allKeyMappings, keyMapping)
                            )
                    );
                }
            }

            this.addEntry(new EmptyEntry());
        });

        if (children().isEmpty()) {
            this.addEntry(new TitleEntry(Component.literal("No results"), Color.DARK_GRAY.getRGB()));
        }

        setScrollAmount(scrollAmount());
    }

    @Override
    public int getRowWidth() {
        return width;
    }

    @Override
    protected int scrollBarX() {
        return this.getX() + this.width - 8;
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
            guiGraphics.text(minecraft.font, this.name, getContentX() + 5, getContentY() + getContentHeight() - 4, color);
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

    public class EmptyEntry extends Entry {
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
            int contentX = getContentX();
            int contentY = getContentY();
            int contentHeight = getContentHeight();

            guiGraphics.text(minecraft.font, this.name, contentX + 5, contentY + contentHeight - 10, 0xFFFFFFFF);

            this.changeButton.setX(contentX + (int) ((float) getWidth() * .43F));
            this.changeButton.setY(contentY);
            this.changeButton.setWidth(Math.max(40, Math.min(120, (int) ((float) getWidth() * .27F))));
            int changeColor = key.isUnbound() ? AlternativeKeybindScreen.UNBOUND_COLOR : isConflicting ? AlternativeKeybindScreen.CONFLICT_COLOR : 0xFFFFFFFF;
            Component changeLabel = parentScreen.getKeyMappingToChange() == key ? Component.literal("> ... <") : this.key.getTranslatedKeyMessage();
            this.changeButton.setMessage(changeLabel.copy().withColor(changeColor));
            this.changeButton.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);

            this.resetButton.setX(this.changeButton.getX() + this.changeButton.getWidth() + 2);
            this.resetButton.setWidth(Math.max(40, Math.min(120, (int) ((float) getWidth() * .23F))));
            this.resetButton.setY(contentY);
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
            return ImmutableList.of(this.changeButton, this.resetButton);
        }
    }
}

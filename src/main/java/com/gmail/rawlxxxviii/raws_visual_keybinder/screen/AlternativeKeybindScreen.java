package com.gmail.rawlxxxviii.raws_visual_keybinder.screen;

import com.gmail.rawlxxxviii.raws_visual_keybinder.FilterEditBox;
import com.gmail.rawlxxxviii.raws_visual_keybinder.KeyBoardLayout;
import com.gmail.rawlxxxviii.raws_visual_keybinder.KeyButton;
import com.gmail.rawlxxxviii.raws_visual_keybinder.KeyboardLayoutKey;
import com.gmail.rawlxxxviii.raws_visual_keybinder.config.ClientConfig;
import com.gmail.rawlxxxviii.raws_visual_keybinder.ui_list.DefaultKeyBindsList;
import com.gmail.rawlxxxviii.raws_visual_keybinder.ui_list.KeyDetailsList;
import com.gmail.rawlxxxviii.raws_visual_keybinder.util.FileUtil;
import com.gmail.rawlxxxviii.raws_visual_keybinder.util.KeyMappingExtension;
import com.gmail.rawlxxxviii.raws_visual_keybinder.util.KeyModifier;
import com.gmail.rawlxxxviii.raws_visual_keybinder.util.KeyUtil;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.apache.commons.lang3.ArrayUtils;
import org.jspecify.annotations.Nullable;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AlternativeKeybindScreen extends OptionsSubScreen {

    private static final Identifier DIRT_BACKGROUND = Identifier.withDefaultNamespace("textures/block/dirt.png");

    public static final int CATEGORY_COLOR = new Color(143, 178, 236).getRGB();
    public static final int ACTIVE_COLOR = new Color(31, 176, 255).getRGB();
    public static final int DANGER_COLOR = new Color(230, 96, 96).getRGB();
    public static final int CONFLICT_COLOR = new Color(243, 164, 39).getRGB();
    public static final int RESET_COLOR = new Color(161, 200, 123).getRGB();
    public static final int UNBOUND_COLOR = new Color(142, 149, 154).getRGB();
    public static final int LIST_TITLE_BACKGROUND_COLOR = new Color(0, 0, 0, 158).getRGB();

    public static final int KEY_BUTTON_WIDTH = 16;
    public static final int WIDE_KEY_BUTTON_WIDTH = 60;
    public static final int KEY_BUTTON_HEIGHT = 16;

    private DefaultKeyBindsList defaultKeyBindsList;
    private Button rotateLayoutButton;

    private EditBox keyMappingNameFilterEditBox;
    private EditBox keyMappingCategoryFilterEditBox;

    private final List<KeyBoardLayout> keyboardLayouts = new ArrayList<>();
    private KeyBoardLayout activeKeyboardLayout;
    private int activeKeyboardLayoutIndex = 0;
    private final List<KeyButton> keyButtons = new ArrayList<>();

    private static final int PAGE_PADDING_TOP = 30;
    private static final int FILTERS_HEIGHT = 25;
    private static final int PAGE_PADDING_BOTTOM = 35;
    private static final int PAGE_PADDING_RIGHT = 5;
    private static final int PAGE_PADDING_LEFT = 5;
    private static final int PAGE_MID_GAP_HORIZONTAL = 5;
    private static final int PAGE_MID_GAP_VERTICAL = 10;

    private int defaultListWidth = 30;
    private int defaultListHeight = 30;
    private int defaultListTop = 30;
    private int defaultListLeft = 30;

    private int layoutTop = 30;
    private int layoutLeft = 30;
    private int layoutWidth = 30;
    private int layoutHeight = 30;

    private int detailsListTop = 30;
    private int detailsListLeft = 30;
    private int detailsListWidth = 30;
    private int detailsListHeight = 30;

    private KeyDetailsList detailsList;
    private KeyMapping keyMappingToChange;

    public AlternativeKeybindScreen(Screen screen, Options options) {
        super(screen, options, Component.literal("Visual keybinder"));
        getKeyboardLayouts();
    }

    @Override
    protected void init() {
        layoutHeight = (int) ((height - PAGE_PADDING_TOP - PAGE_PADDING_BOTTOM - PAGE_MID_GAP_VERTICAL) * 0.45);
        detailsListHeight = (height - layoutHeight - PAGE_PADDING_TOP - PAGE_PADDING_BOTTOM - PAGE_MID_GAP_VERTICAL);
        defaultListHeight = detailsListHeight - FILTERS_HEIGHT;

        layoutTop = PAGE_PADDING_TOP + detailsListHeight + PAGE_MID_GAP_VERTICAL;
        defaultListTop = PAGE_PADDING_TOP + FILTERS_HEIGHT;
        detailsListTop = PAGE_PADDING_TOP;

        detailsListWidth = (int) (width * 0.45 - PAGE_PADDING_LEFT - PAGE_PADDING_RIGHT);
        defaultListWidth = width - detailsListWidth - PAGE_PADDING_LEFT - PAGE_PADDING_RIGHT - PAGE_MID_GAP_HORIZONTAL;

        layoutLeft = PAGE_PADDING_LEFT;
        layoutWidth = width - PAGE_PADDING_RIGHT - layoutLeft;
        detailsListLeft = PAGE_PADDING_LEFT;
        defaultListLeft = detailsListLeft + detailsListWidth + PAGE_MID_GAP_HORIZONTAL;

        this.defaultKeyBindsList = addWidget(new DefaultKeyBindsList(
                this,
                this.minecraft,
                defaultListWidth,
                defaultListHeight,
                defaultListTop,
                20,
                options
        ));
        this.defaultKeyBindsList.setX(defaultListLeft);
        this.defaultKeyBindsList.refreshEntries();

        this.setActiveKeyboardLayout(activeKeyboardLayoutIndex);

        addRenderableWidget(
                new Button.Builder(
                        CommonComponents.GUI_DONE,
                        (button) -> this.minecraft.gui.setScreen(this.lastScreen)
                )
                        .pos(width / 2 - 50, height - 25)
                        .size(100, 20)
                        .build()
        );

        addRenderableWidget(
                new Button.Builder(
                        Component.literal("Presets").withStyle(ChatFormatting.WHITE),
                        (button) -> Minecraft.getInstance().gui.setScreen(new PresetsScreen(this, options))
                )
                        .pos(5, height - 25)
                        .size(70, 20)
                        .build()
        );

        rotateLayoutButton = addRenderableWidget(
                new Button.Builder(
                        Component.empty(),
                        (button) -> setActiveKeyboardLayout(getActiveKeyboardLayoutIndex() + 1)
                )
                        .pos(width - 155, height - 25)
                        .size(150, 20)
                        .build()
        );

        if (detailsList != null) {
            setDetailsList(detailsList.getSelectedKey());
        }

        keyMappingNameFilterEditBox = addRenderableWidget(
                new FilterEditBox(
                        font,
                        defaultListLeft,
                        defaultListTop - FILTERS_HEIGHT,
                        (defaultListWidth / 2) - 5,
                        20,
                        Component.literal("Name filter")
                )
        );

        keyMappingCategoryFilterEditBox = addRenderableWidget(
                new FilterEditBox(
                        font,
                        defaultListLeft + (defaultListWidth / 2),
                        defaultListTop - FILTERS_HEIGHT,
                        defaultListWidth / 2,
                        20,
                        Component.literal("Category filter")
                )
        );
        keyMappingCategoryFilterEditBox.setTextColor(CATEGORY_COLOR);

        keyMappingCategoryFilterEditBox.setResponder(defaultKeyBindsList::setFilterCategoryName);
        keyMappingNameFilterEditBox.setResponder(defaultKeyBindsList::setFilterKeyName);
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

    public int getLayoutLeft() {
        return layoutLeft;
    }

    public int getLayoutTop() {
        return layoutTop;
    }

    public int getLayoutWidth() {
        return layoutWidth;
    }

    public int getLayoutHeight() {
        return layoutHeight;
    }

    public int getActiveKeyboardLayoutIndex() {
        return activeKeyboardLayoutIndex;
    }

    private void getKeyboardLayouts() {
        this.keyboardLayouts.clear();
        this.keyboardLayouts.addAll(FileUtil.getKeyboardLayoutsFromFile());
    }

    public KeyBoardLayout getActiveKeyboardLayout() {
        return activeKeyboardLayout;
    }

    public void setActiveKeyboardLayout(int index) {
        if (keyboardLayouts.isEmpty()) {
            this.activeKeyboardLayout = null;
            activeKeyboardLayoutIndex = index;
            return;
        }
        if (index >= keyboardLayouts.size()) {
            index = 0;
        } else if (index < 0) {
            index = keyboardLayouts.size() - 1;
        }
        activeKeyboardLayout = keyboardLayouts.get(index);
        activeKeyboardLayoutIndex = index;
        createLayoutButtons(this.activeKeyboardLayout);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        InputConstants.Key pressedKey = InputConstants.getKey(event);
        if (this.keyMappingToChange != null && !KeyModifier.isKeyCodeModifier(pressedKey)) {
            KeyMappingExtension ext = (KeyMappingExtension) this.keyMappingToChange;
            if (event.key() == InputConstants.KEY_ESCAPE) {
                ext.visual_keybinder$setKeyModifierAndCode(KeyModifier.NONE, InputConstants.UNKNOWN);
            } else {
                ext.visual_keybinder$setKeyModifierAndCode(KeyModifier.getActiveModifier(), pressedKey);
            }
            this.options.save();

            this.keyMappingToChange = null;
            KeyMapping.resetMapping();
            onBindingsChanged();
            return true;
        } else {
            try {
                return super.keyPressed(event);
            } catch (Exception ex) {
                return false;
            }
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (this.minecraft != null && this.minecraft.level != null) {
            this.extractTransparentBackground(guiGraphics);
        } else {
            guiGraphics.blit(
                RenderPipelines.GUI_TEXTURED,
                DIRT_BACKGROUND,
                0, 0,
                0.0F, 0.0F,
                this.width, this.height,
                32, 32,
                0xFF404040
            );
        }
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        InputConstants.Key pressedKey = InputConstants.getKey(event);
        if (this.keyMappingToChange != null && KeyModifier.isKeyCodeModifier(pressedKey)) {
            KeyMappingExtension ext = (KeyMappingExtension) this.keyMappingToChange;
            ext.visual_keybinder$setKeyModifierAndCode(KeyModifier.NONE, pressedKey);
            this.options.save();
            this.keyMappingToChange = null;
            KeyMapping.resetMapping();

            onBindingsChanged();
            return true;
        } else {
            return super.keyReleased(event);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
        if (this.keyMappingToChange != null) {
            InputConstants.Key mouseKey = InputConstants.Type.MOUSE.getOrCreate(event.button());
            KeyMappingExtension ext = (KeyMappingExtension) this.keyMappingToChange;
            ext.visual_keybinder$setKeyModifierAndCode(KeyUtil.getActiveKeyModifier(), mouseKey);
            this.options.save();
            this.keyMappingToChange = null;
            KeyMapping.resetMapping();
            onBindingsChanged();
            return true;
        } else {
            return super.mouseClicked(event, isDoubleClick);
        }
    }

    @Override
    public void setFocused(@Nullable GuiEventListener listener) {
        var currentFocused = getFocused();
        if (currentFocused instanceof EditBox editBox && !currentFocused.equals(listener)) {
            editBox.setFocused(false);
        }
        super.setFocused(listener);
    }

    public KeyMapping getKeyMappingToChange() {
        return keyMappingToChange;
    }

    public void setKeyMappingToChange(KeyMapping keyMappingToChange) {
        this.keyMappingToChange = keyMappingToChange;
    }

    public KeyDetailsList getDetailsList() {
        return detailsList;
    }

    public void onBindingsChanged() {
        if (this.detailsList != null) {
            detailsList.onBindingsUpdated();
        }
        defaultKeyBindsList.refreshEntries();
    }

    public KeyMapping[] getKeyMappings(KeyboardLayoutKey key) {
        return Arrays.stream(ArrayUtils.clone(options.keyMappings)).filter(x -> {
            KeyMappingExtension ext = (KeyMappingExtension) x;
            return ext.visual_keybinder$getKey().getValue() == key.getKey().getValue()
                || ext.visual_keybinder$getKeyModifier().matches(key.getKey());
        }).toArray(KeyMapping[]::new);
    }

    private void createLayoutButtons(KeyBoardLayout keyboardLayout) {
        keyButtons.forEach(this::removeWidget);
        keyButtons.clear();

        keyboardLayout.getKeyboardLayoutKeys().forEach(item -> {
            var btn = new KeyButton(
                    this,
                    keyboardLayout,
                    item,
                    layoutLeft + item.getX()
                            + (layoutWidth / 2 - keyboardLayout.getWidth() / 2)
                            - keyboardLayout.getMinX(),
                    layoutTop + item.getY()
                            + (layoutHeight / 2 - keyboardLayout.getHeight() / 2)
                            - keyboardLayout.getMinY(),
                    (x) -> {
                        if (detailsList != null) {
                            if (detailsList.getSelectedKey().getKey().getValue() == item.getKey().getValue()) {
                                removeWidget(detailsList);
                                detailsList = null;
                                return;
                            }
                        }

                        setDetailsList(item);
                    }
            );

            keyButtons.add(addRenderableWidget(btn));
        });
    }

    public void setDetailsList(KeyboardLayoutKey keyboardLayoutKey) {
        if (detailsList != null) {
            removeWidget(detailsList);
        }
        detailsList = addWidget(new KeyDetailsList(
                this,
                minecraft,
                options,
                keyboardLayoutKey,
                detailsListLeft,
                detailsListTop,
                detailsListWidth,
                detailsListHeight
        ));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);

        guiGraphics.fillGradient(
            0, height - 30,
            width, height,
            new Color(0, 0, 0, 120).getRGB(),
            new Color(0, 0, 0, 120).getRGB()
        );

        if (this.detailsList != null) {
            this.detailsList.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
        }

        this.defaultKeyBindsList.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);

        guiGraphics.centeredText(this.font, this.title, this.width / 2, 8, 16777215);

        if (activeKeyboardLayout == null) {
            rotateLayoutButton.setMessage(Component.literal(keyboardLayouts.isEmpty() ? "No layouts.." : "Select layout"));
        } else {
            rotateLayoutButton.setMessage(Component.literal(activeKeyboardLayout.getName().getString())
                .append(" " + (getActiveKeyboardLayoutIndex() + 1) + "/" + keyboardLayouts.size()));
        }
        rotateLayoutButton.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);

        if (this.detailsList == null) {
            renderNoSelectionInfo(guiGraphics, mouseX, mouseY, partialTick);
        }

        if (ClientConfig.displayLayoutButtonTooltips) {
            keyButtons.forEach(keyButton -> {
                if (keyButton.isHovered()) {
                    List<Component> componentList = new ArrayList<>();
                    componentList.add(keyButton.getMessage());

                    var keyMappings = keyButton.getKeymappings();

                    if (keyMappings.length == 0) {
                        componentList.add(Component.literal("No bindings").withStyle(ChatFormatting.DARK_GRAY));
                    } else {
                        componentList.add(Component.literal(""));
                        for (var keymapping : keyMappings) {
                            componentList.add(Component.literal(" - ").append(Component.translatable(keymapping.getName()))
                                .withStyle(KeyUtil.hasConflict(keyMappings, keymapping) ? ChatFormatting.GOLD : ChatFormatting.GRAY));
                        }
                    }
                    guiGraphics.setComponentTooltipForNextFrame(font, componentList, mouseX, mouseY);
                }
            });
        }
    }

    public void renderNoSelectionInfo(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.text(
            font,
            Component.literal("Select a key to view/edit bindings"),
            detailsListLeft + 10,
            defaultListTop + 30,
            Color.GRAY.getRGB()
        );
    }


    private boolean hasNonDefaultBindings() {
        for (KeyMapping keymapping : this.options.keyMappings) {
            if (!keymapping.isDefault()) {
                return true;
            }
        }
        return false;
    }

    private boolean hasBoundBindings() {
        for (KeyMapping keymapping : this.options.keyMappings) {
            if (!keymapping.isUnbound()) {
                return true;
            }
        }
        return false;
    }
}

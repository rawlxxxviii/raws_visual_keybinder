package com.gmail.rawlxxxviii.raws_visual_keybinder;

import com.gmail.rawlxxxviii.raws_visual_keybinder.screen.AlternativeKeybindScreen;
import com.gmail.rawlxxxviii.raws_visual_keybinder.util.KeyUtil;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

import java.awt.Color;

public class KeyButton extends ImageButton {

    private static final WidgetSprites KEY_BUTTON_WIDGET_SPRITES = new WidgetSprites(
            Identifier.fromNamespaceAndPath(VisualKeybinderMod.MODID, "key_button"),
            Identifier.fromNamespaceAndPath(VisualKeybinderMod.MODID, "key_button_highlighted")
    );
    private static final WidgetSprites KEY_BUTTON_WIDGET_SPRITES_WIDE = new WidgetSprites(
            Identifier.fromNamespaceAndPath(VisualKeybinderMod.MODID, "key_button_wide"),
            Identifier.fromNamespaceAndPath(VisualKeybinderMod.MODID, "key_button_wide_highlighted")
    );
    private static final Identifier GUI_TEXTURE = Identifier.fromNamespaceAndPath(VisualKeybinderMod.MODID, "textures/gui/gui.png");

    private final KeyboardLayoutKey keyboardLayoutKey;
    private final AlternativeKeybindScreen parentScreen;
    private final KeyBoardLayout keyBoardLayout;

    public KeyButton(AlternativeKeybindScreen parentScreen, KeyBoardLayout keyBoardLayout, KeyboardLayoutKey keyboardLayoutKey, int x, int y, OnPress onPress) {
        super(
                x,
                y,
                keyboardLayoutKey.isWide() ? AlternativeKeybindScreen.WIDE_KEY_BUTTON_WIDTH : AlternativeKeybindScreen.KEY_BUTTON_WIDTH,
                AlternativeKeybindScreen.KEY_BUTTON_HEIGHT,
                keyboardLayoutKey.isWide() ? KEY_BUTTON_WIDGET_SPRITES_WIDE : KEY_BUTTON_WIDGET_SPRITES,
                onPress,
                keyboardLayoutKey.getKey().getDisplayName()
        );

        this.keyBoardLayout = keyBoardLayout;
        this.parentScreen = parentScreen;
        this.keyboardLayoutKey = keyboardLayoutKey;
    }

    @Override
    public void extractContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (!this.visible) {
            return;
        }

        this.isHovered = checkIsMouseOver(mouseX, mouseY);

        float scale = getScale();

        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate(getDiffX(), getDiffY());
        guiGraphics.pose().scale(scale, scale);

        super.extractContents(guiGraphics, mouseX, mouseY, partialTick);

        renderOverlay(guiGraphics, mouseX, mouseY, partialTick);

        guiGraphics.pose().popMatrix();
    }

    private float getScale() {
        float minScale = .3f;
        float maxScale = 1.2f;

        float scaleX = Math.max(
                minScale,
                Math.min(
                        maxScale,
                        (float) parentScreen.getLayoutWidth() / (float) keyBoardLayout.getWidth()
                )
        );

        float scaleY = Math.max(
                minScale,
                Math.min(
                        maxScale,
                        (float) parentScreen.getLayoutHeight() / (float) keyBoardLayout.getHeight()
                )
        );
        return Math.min(scaleX, scaleY);
    }

    private float getDiffX() {
        float scale = getScale();
        var centerXOrigin = parentScreen.getLayoutLeft() + parentScreen.getLayoutWidth() / 2;
        var centerXAfterScale = centerXOrigin * scale;
        return centerXOrigin - centerXAfterScale;
    }

    private float getDiffY() {
        float scale = getScale();
        var centerYOrigin = parentScreen.getLayoutTop() + parentScreen.getLayoutHeight() / 2;
        var centerYAfterScale = centerYOrigin * scale;
        return centerYOrigin - centerYAfterScale;
    }

    private boolean checkIsMouseOver(double mouseX, double mouseY) {
        float scale = getScale();
        var diffX = getDiffX();
        var diffY = getDiffY();

        return mouseX >= this.getX() * scale + diffX
                && mouseY >= this.getY() * scale + diffY
                && mouseX < (this.getX() + this.width) * scale + diffX
                && mouseY < (this.getY() + this.height) * scale + diffY;
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return this.active && this.visible && checkIsMouseOver(mouseX, mouseY);
    }

    public KeyMapping[] getKeymappings() {
        return parentScreen.getKeyMappings(keyboardLayoutKey);
    }

    public boolean isEmpty() {
        return getKeymappings().length < 1;
    }

    public boolean hasConflict() {
        return KeyUtil.hasConflict(getKeymappings());
    }

    private void renderOverlay(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        var isEmpty = isEmpty();
        var hasConflict = hasConflict();

        var canvasX = keyboardLayoutKey.isWide() ? 120 : 0;

        guiGraphics.blit(
                RenderPipelines.GUI_TEXTURED,
                GUI_TEXTURE,
                getX(), getY(),
                (float) (isEmpty ? canvasX + 3 * width : hasConflict ? canvasX + width : canvasX + 2 * width),
                (float) (this.isHoveredOrFocused() ? AlternativeKeybindScreen.KEY_BUTTON_HEIGHT : 0),
                this.width, this.height,
                512, 512
        );

        if (this.parentScreen.getDetailsList() != null && this.parentScreen.getDetailsList().getSelectedKey().getKey().getValue() == keyboardLayoutKey.getKey().getValue()) {
            guiGraphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    GUI_TEXTURE,
                    getX(), getY(),
                    (float) (canvasX + 4 * width), 0.0f,
                    this.width, this.height,
                    512, 512
            );
        }

        guiGraphics.centeredText(
                Minecraft.getInstance().font,
                keyboardLayoutKey.getKey().getDisplayName(),
                getX() + this.width / 2,
                getY() + (this.height - 8) / 2,
                isEmpty ? Color.gray.getRGB() : hasConflict ? AlternativeKeybindScreen.CONFLICT_COLOR : Color.WHITE.getRGB()
        );
    }
}

package com.gmail.rawlxxxviii.raws_visual_keybinder;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class FilterEditBox extends EditBox {
    public FilterEditBox(Font font, int x, int y, int width, int height, Component hintMessage) {
        super(font, x, y, width, height, Component.empty());
        this.setHint(hintMessage.copy().withStyle(ChatFormatting.DARK_GRAY));
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            return super.mouseClicked(event, isDoubleClick);
        } else if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
            if (event.x() >= (double) getX() && event.x() < (double) (getX() + width)
                && event.y() >= (double) getY() && event.y() < (double) (getY() + height)) {
                setValue("");
                return true;
            }
        }

        return false;
    }
}

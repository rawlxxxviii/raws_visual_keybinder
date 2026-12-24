package com.gmail.rawlxxxviii.raws_visual_keybinder.mixin;

import com.gmail.rawlxxxviii.raws_visual_keybinder.screen.AlternativeKeybindScreen;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.screens.options.controls.ControlsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ControlsScreen.class)
public abstract class ControlsScreenMixin extends OptionsSubScreen {

    protected ControlsScreenMixin(Screen lastScreen, net.minecraft.client.Options options, Component title) {
        super(lastScreen, options, title);
    }

    @Inject(method = "addOptions", at = @At("TAIL"))
    private void visual_keybinder$addVisualKeybindsButton(CallbackInfo ci) {
        if (this.list != null) {
            this.list.addSmall(
                    Button.builder(
                            Component.translatable("gui.button.raws_visual_keybinder.open_screen")
                                .withStyle(ChatFormatting.YELLOW),
                            button -> this.minecraft.gui.setScreen(new AlternativeKeybindScreen(this, this.options))
                    ).build(),
                    null
            );
        }
    }
}

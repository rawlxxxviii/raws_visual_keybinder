package com.gmail.rawlxxxviii.visual_keybinder.mixin;

import com.gmail.rawlxxxviii.visual_keybinder.KeyBinding;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import org.lwjgl.glfw.GLFW;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(KeyboardHandler.class)
public class KeyboardHandlerMixin {

    @Shadow @Final private Minecraft minecraft;

    @Redirect(
        method = "keyPress",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/Options;hideGui:Z",
            opcode = Opcodes.PUTFIELD
        )
    )
    private void disableVanillaF1Toggle(Options options, boolean value) {
        // Doing nothing ignores the default toggling of mc hidegui
    }

    @Redirect(
        method = "keyPress",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/Options;renderDebug:Z",
            opcode = Opcodes.PUTFIELD
        )
    )
    private void disableVanillaF3Toggle(Options options, boolean value) {}

    @Redirect(
        method = "keyPress",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/Options;renderDebugCharts:Z",
            opcode = Opcodes.PUTFIELD
        )
    )
    private void disableVanillaF3Charts(Options options, boolean value) {}

    @Redirect(
        method = "keyPress",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/Options;renderFpsChart:Z",
            opcode = Opcodes.PUTFIELD
        )
    )
    private void disableVanillaF3FpsChart(Options options, boolean value) {}


    @ModifyConstant(
        method = "keyPress",
        constant = @Constant(intValue = GLFW.GLFW_KEY_F3)
    )
    private int replaceAllF3(int original) {
        return KeyBinding.TOGGLE_MINECRAFT_DEBUGGER.getKey().getValue();
    }

    @Redirect(
        method = "keyPress",
        at = @At(
            value = "INVOKE",
            target = "Lcom/mojang/blaze3d/platform/InputConstants;isKeyDown(JI)Z"
        )
    )
    private boolean safeIsKeyDown(long window, int key) {
        if (key < 0) {
            return false;
        }
        boolean isDown = InputConstants.isKeyDown(window, key);
        if (isDown && key == KeyBinding.TOGGLE_MINECRAFT_DEBUGGER.getKey().getValue()) {
            while (KeyBinding.TOGGLE_MINECRAFT_DEBUGGER.consumeClick()) {}
        }
        return isDown;
    }


}

package com.gmail.rawlxxxviii.raws_visual_keybinder.mixin;

import com.gmail.rawlxxxviii.raws_visual_keybinder.util.KeyConflictContext;
import com.gmail.rawlxxxviii.raws_visual_keybinder.util.KeyMappingExtension;
import com.gmail.rawlxxxviii.raws_visual_keybinder.util.KeyModifier;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(KeyMapping.class)
public abstract class KeyMappingMixin implements KeyMappingExtension {

    @Shadow
    private InputConstants.Key key;

    @Shadow
    public abstract void setKey(InputConstants.Key key);

    @Unique
    private KeyModifier visual_keybinder$keyModifier = KeyModifier.NONE;

    @Unique
    private KeyConflictContext visual_keybinder$keyConflictContext = KeyConflictContext.UNIVERSAL;

    @Override
    public InputConstants.Key visual_keybinder$getKey() {
        return this.key;
    }

    @Override
    public KeyModifier visual_keybinder$getKeyModifier() {
        return this.visual_keybinder$keyModifier;
    }

    @Override
    public void visual_keybinder$setKeyModifierAndCode(KeyModifier keyModifier, InputConstants.Key keyCode) {
        this.visual_keybinder$keyModifier = keyModifier == null ? KeyModifier.NONE : keyModifier;
        this.setKey(keyCode);
    }

    @Override
    public KeyConflictContext visual_keybinder$getKeyConflictContext() {
        return this.visual_keybinder$keyConflictContext;
    }

    @Override
    public void visual_keybinder$setKeyConflictContext(KeyConflictContext context) {
        this.visual_keybinder$keyConflictContext = context == null ? KeyConflictContext.UNIVERSAL : context;
    }

    @Override
    public boolean visual_keybinder$hasKeyModifierConflict(KeyMapping other) {
        if (!(other instanceof KeyMappingExtension otherExt)) {
            return false;
        }
        if (this.visual_keybinder$keyConflictContext.conflicts(otherExt.visual_keybinder$getKeyConflictContext())
                || otherExt.visual_keybinder$getKeyConflictContext().conflicts(this.visual_keybinder$keyConflictContext)) {
            if (this.visual_keybinder$keyModifier.matches(otherExt.visual_keybinder$getKey())
                    || otherExt.visual_keybinder$getKeyModifier().matches(this.key)) {
                return true;
            }
        }
        return false;
    }

    @Inject(method = "setDown", at = @At("HEAD"), cancellable = true)
    private void visual_keybinder$checkModifierSetDown(boolean value, CallbackInfo ci) {
        if (value && (!this.visual_keybinder$keyConflictContext.isActive()
                || (this.visual_keybinder$keyModifier != KeyModifier.NONE && !this.visual_keybinder$keyModifier.isActive()))) {
            ci.cancel();
        }
    }

    @Inject(method = "matches(Lnet/minecraft/client/input/KeyEvent;)Z", at = @At("HEAD"), cancellable = true)
    private void visual_keybinder$checkModifierMatches(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (!this.visual_keybinder$keyConflictContext.isActive()
                || (this.visual_keybinder$keyModifier != KeyModifier.NONE && !this.visual_keybinder$keyModifier.isActive())) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "matchesMouse", at = @At("HEAD"), cancellable = true)
    private void visual_keybinder$checkModifierMatchesMouse(MouseButtonEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (!this.visual_keybinder$keyConflictContext.isActive()
                || (this.visual_keybinder$keyModifier != KeyModifier.NONE && !this.visual_keybinder$keyModifier.isActive())) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "getTranslatedKeyMessage", at = @At("RETURN"), cancellable = true)
    private void visual_keybinder$appendModifierToMessage(CallbackInfoReturnable<Component> cir) {
        if (this.visual_keybinder$keyModifier != KeyModifier.NONE) {
            cir.setReturnValue(this.visual_keybinder$keyModifier.getCombinedName(this.key, cir::getReturnValue));
        }
    }

    @Inject(method = "same", at = @At("RETURN"), cancellable = true)
    private void visual_keybinder$checkSameWithModifier(KeyMapping other, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue()) {
            KeyMappingExtension otherExt = (KeyMappingExtension) other;
            if (this.visual_keybinder$keyModifier != otherExt.visual_keybinder$getKeyModifier()) {
                cir.setReturnValue(false);
            }
        }
    }
}

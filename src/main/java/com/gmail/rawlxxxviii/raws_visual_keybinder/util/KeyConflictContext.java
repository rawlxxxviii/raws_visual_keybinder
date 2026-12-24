package com.gmail.rawlxxxviii.raws_visual_keybinder.util;

import net.minecraft.client.Minecraft;

public enum KeyConflictContext {
    UNIVERSAL {
        @Override
        public boolean isActive() {
            return true;
        }

        @Override
        public boolean conflicts(KeyConflictContext other) {
            return true;
        }
    },
    GUI {
        @Override
        public boolean isActive() {
            return Minecraft.getInstance().gui.screen() != null;
        }

        @Override
        public boolean conflicts(KeyConflictContext other) {
            return this == other;
        }
    },
    IN_GAME {
        @Override
        public boolean isActive() {
            return !GUI.isActive();
        }

        @Override
        public boolean conflicts(KeyConflictContext other) {
            return this == other;
        }
    };

    public abstract boolean isActive();

    public abstract boolean conflicts(KeyConflictContext other);
}

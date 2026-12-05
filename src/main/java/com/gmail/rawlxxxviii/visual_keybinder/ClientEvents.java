package com.gmail.rawlxxxviii.visual_keybinder;

import com.gmail.rawlxxxviii.visual_keybinder.screen.AlternativeKeybindScreen;
import com.gmail.rawlxxxviii.visual_keybinder.util.FileUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.IOException;

@Mod.EventBusSubscriber(Dist.CLIENT)
public class ClientEvents {

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onClientPlayerTick(PlayerTickEvent event) {
        if ((event.phase == Phase.END) && (event.player instanceof LocalPlayer)) {

            Minecraft mc = Minecraft.getInstance();
            while (KeyBinding.OPEN_SCREEN.consumeClick()) {
                mc.setScreen(new AlternativeKeybindScreen(null, Minecraft.getInstance().options));
            }
            while (KeyBinding.SWITCH_TO_PRESET_1.consumeClick()) {
                loadPreset(0);
            }
            while (KeyBinding.SWITCH_TO_PRESET_2.consumeClick()) {
                loadPreset(1);
            }
            while (KeyBinding.SWITCH_TO_PRESET_3.consumeClick()) {
                loadPreset(2);
            }
            while (KeyBinding.SWITCH_TO_PRESET_4.consumeClick()) {
                loadPreset(3);
            }
            while (KeyBinding.SWITCH_TO_PRESET_5.consumeClick()) {
                loadPreset(4);
            }

            while (KeyBinding.TOGGLE_MINECRAFT_DEBUGGER.consumeClick()) {
                mc.options.renderDebug = !mc.options.renderDebug;
                mc.options.renderDebugCharts = mc.options.renderDebug && Screen.hasShiftDown();
                mc.options.renderFpsChart = mc.options.renderDebug && Screen.hasAltDown();
            }

            while (KeyBinding.TOGGLE_MINECRAFT_UI.consumeClick()) {
                mc.options.hideGui = !mc.options.hideGui;
            }


        }
    }


    private static void loadPreset(int index){
        if(index < 0){
            return;
        }
        var presets = FileUtil.getPresets();
        if(presets == null || presets.size() <= index ){
            displayClientMessage(Component.translatable("raws_visual_keybinder.action_result_message.failed_to_get_presets", index + 1));
            return;
        }

        var preset = presets.get(index);
        try {
            displayClientMessage(
                    Component.translatable("raws_visual_keybinder.action_result_message.preset_loaded", preset.getName())
                            .withStyle(ChatFormatting.GREEN)
            );
            FileUtil.loadPreset(Minecraft.getInstance().options, preset.getName());
        } catch (IOException e) {
            displayClientMessage(
                    Component.translatable("raws_visual_keybinder.action_result_message.loading_preset_failed", preset.getName())
                            .withStyle(ChatFormatting.DARK_RED)
            );
            throw new RuntimeException(e);
        }


    }

    private static void displayClientMessage(Component messageComponent){

        var localPlayer = Minecraft.getInstance().player;
        if(localPlayer == null){
            return;
        }
        localPlayer.displayClientMessage(messageComponent,true);

    }



}

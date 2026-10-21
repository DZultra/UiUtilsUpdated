package com.ui_utils.mixin;

import com.ui_utils.MainClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatScreen.class)
public class ChatScreenMixin {
    // handles "^toggleuiutils" in the normal chat instead of sending it to the server
    @Inject(at = @At("HEAD"), method = "handleChatInput", cancellable = true)
    private void handleChatInput(String msg, boolean addToRecent, CallbackInfo ci) {
        if (msg.equals(MainClient.TOGGLE_COMMAND)) {
            MainClient.toggleEnabled();
            Minecraft mc = Minecraft.getInstance();
            mc.gui.hud.getChat().addRecentChat(msg);
            mc.gui.setScreen(null);
            ci.cancel();
        }
    }
}

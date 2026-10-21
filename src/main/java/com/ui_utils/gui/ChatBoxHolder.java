package com.ui_utils.gui;

import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.PreeditEvent;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Implemented by every container screen (see HandledScreenMixin).
 * <p>
 * Some container screens (creative inventory, recipe book screens) handle keys and characters themselves
 * before the focused widget gets them, so their mixins use the helpers below to give the chat box priority.
 */
public interface ChatBoxHolder {
    @Nullable ChatBox uiUtils$getChatBox();

    private static @Nullable ChatBox focusedChatBox(Object screen) {
        if (screen instanceof ChatBoxHolder holder) {
            ChatBox chatBox = holder.uiUtils$getChatBox();
            if (chatBox != null && chatBox.isFocused()) {
                return chatBox;
            }
        }
        return null;
    }

    // escape is left to the screen so it still closes the gui
    static void keyPressed(Object screen, KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        ChatBox chatBox = focusedChatBox(screen);
        if (chatBox != null && !event.isEscape()) {
            chatBox.keyPressed(event);
            cir.setReturnValue(true);
        }
    }

    static void charTyped(Object screen, CharacterEvent event, CallbackInfoReturnable<Boolean> cir) {
        ChatBox chatBox = focusedChatBox(screen);
        if (chatBox != null) {
            cir.setReturnValue(chatBox.charTyped(event));
        }
    }

    static void preeditUpdated(Object screen, @Nullable PreeditEvent event, CallbackInfoReturnable<Boolean> cir) {
        ChatBox chatBox = focusedChatBox(screen);
        if (chatBox != null) {
            cir.setReturnValue(chatBox.preeditUpdated(event));
        }
    }
}

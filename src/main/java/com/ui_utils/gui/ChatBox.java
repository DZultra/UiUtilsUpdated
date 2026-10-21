package com.ui_utils.gui;

import com.ui_utils.MainClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;

// text field below the ui utils buttons for chatting / running commands while in a gui
public class ChatBox extends EditBox {
    public ChatBox(Font font) {
        super(font, 5, 245, 160, 20, Component.literal("Chat ..."));
        this.setMaxLength(256);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.isConfirmation()) {
            String text = this.getValue();
            this.setValue("");
            submit(text);
            return true;
        }
        return super.keyPressed(event);
    }

    private static void submit(String text) {
        if (text.equals(MainClient.TOGGLE_COMMAND)) {
            MainClient.toggleEnabled();
            return;
        }

        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection == null) {
            MainClient.LOGGER.warn("Minecraft connection was null while trying to send chat message from UI Utils.");
        } else if (text.startsWith("/")) {
            connection.sendCommand(text.substring(1));
        } else if (!text.isBlank()) {
            connection.sendChat(text);
        }
    }
}

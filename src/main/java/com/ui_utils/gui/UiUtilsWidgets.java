package com.ui_utils.gui;

import com.google.gson.Gson;
import com.mojang.serialization.JsonOps;
import com.ui_utils.MainClient;
import com.ui_utils.SharedVariables;
import com.ui_utils.UiPackets;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;

import javax.swing.SwingUtilities;

// the buttons, chat box and sync id / revision text shown in container guis
public final class UiUtilsWidgets {
    private static final int TEXT_COLOR = 0xFFFFFFFF;

    private UiUtilsWidgets() {
    }

    // adds all ui utils buttons and the chat box to the screen and returns the chat box
    public static ChatBox addTo(Screen screen) {
        Minecraft mc = Minecraft.getInstance();

        // closes the current gui without sending a packet to the current server
        addButton(screen, "Close without packet", 115, 5, () -> mc.gui.setScreen(null));

        // keeps the current gui open client-side and closes it server-side
        addButton(screen, "De-sync", 115, 35, () -> {
            if (mc.getConnection() != null && mc.player != null) {
                mc.getConnection().send(new ServerboundContainerClosePacket(mc.player.containerMenu.containerId));
            } else {
                MainClient.LOGGER.warn("Minecraft connection or player was null while using 'De-sync' in UI Utils.");
            }
        });

        // tells the client if it should send any gui related packets
        screen.addRenderableWidget(Button.builder(sendPacketsLabel(), button -> {
            SharedVariables.sendUIPackets = !SharedVariables.sendUIPackets;
            button.setMessage(sendPacketsLabel());
        }).width(115).pos(5, 65).build());

        // delays all gui related packets, they are sent once this setting is turned off
        screen.addRenderableWidget(Button.builder(delayPacketsLabel(), button -> {
            SharedVariables.delayUIPackets = !SharedVariables.delayUIPackets;
            button.setMessage(delayPacketsLabel());
            ClientPacketListener connection = mc.getConnection();
            if (!SharedVariables.delayUIPackets && !SharedVariables.delayedUIPackets.isEmpty() && connection != null) {
                int sent = UiPackets.sendDelayed(connection);
                if (mc.player != null) {
                    mc.player.sendSystemMessage(Component.literal("Sent " + sent + " packets."));
                }
            }
        }).width(115).pos(5, 95).build());

        // saves the current gui to be restored later with the "restore screen" key
        addButton(screen, "Save GUI", 115, 125, () -> {
            if (mc.player != null) {
                SharedVariables.storedScreen = mc.gui.screen();
                SharedVariables.storedScreenHandler = mc.player.containerMenu;
            }
        });

        // sends all delayed gui related packets and disconnects right after, can create race conditions on non-vanilla servers
        addButton(screen, "Disconnect and send packets", 160, 155, () -> {
            SharedVariables.delayUIPackets = false;
            ClientPacketListener connection = mc.getConnection();
            if (connection != null) {
                UiPackets.sendDelayed(connection);
                connection.getConnection().disconnect(Component.literal("Disconnecting (UI-UTILS)"));
            } else {
                SharedVariables.delayedUIPackets.clear();
                MainClient.LOGGER.warn("Minecraft connection was null while disconnecting with UI Utils.");
            }
        });

        addButton(screen, "Fabricate packet", 115, 185, () -> SwingUtilities.invokeLater(FabricatePacketWindow::open));

        addButton(screen, "Copy GUI Title JSON", 115, 215, () -> {
            try {
                // fixes #137
                // From fabric wiki https://docs.fabricmc.net/develop/text-and-translations#serializing-text
                String json = new Gson().toJson(ComponentSerialization.CODEC.encodeStart(JsonOps.INSTANCE, screen.getTitle()).getOrThrow());
                mc.keyboardHandler.setClipboard(json);
            } catch (IllegalStateException e) {
                MainClient.LOGGER.error("Error while copying title JSON to clipboard", e);
            }
        });

        return screen.addRenderableWidget(new ChatBox(screen.getFont()));
    }

    // displays the current gui's sync id and revision
    public static void drawContainerInfo(GuiGraphicsExtractor graphics, Font font) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        graphics.text(font, "Sync Id: " + mc.player.containerMenu.containerId, 200, 5, TEXT_COLOR, false);
        graphics.text(font, "Revision: " + mc.player.containerMenu.getStateId(), 200, 35, TEXT_COLOR, false);
    }

    private static void addButton(Screen screen, String label, int width, int y, Runnable onPress) {
        screen.addRenderableWidget(Button.builder(Component.literal(label), _ -> onPress.run()).width(width).pos(5, y).build());
    }

    private static Component sendPacketsLabel() {
        return Component.literal("Send packets: " + SharedVariables.sendUIPackets);
    }

    private static Component delayPacketsLabel() {
        return Component.literal("Delay packets: " + SharedVariables.delayUIPackets);
    }
}

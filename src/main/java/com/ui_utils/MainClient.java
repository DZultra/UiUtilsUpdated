package com.ui_utils;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MainClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("ui-utils");
    public static final String TOGGLE_COMMAND = "^toggleuiutils";

    private static KeyMapping restoreScreenKey;

    @Override
    public void onInitializeClient() {
        restoreScreenKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.ui_utils.restore_screen",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_V,
                new KeyMapping.Category(Identifier.fromNamespaceAndPath("ui_utils", "ui_utils"))
        ));

        ClientTickEvents.END_CLIENT_TICK.register(MainClient::onEndTick);

        // required for the "Fabricate packet" windows
        System.setProperty("java.awt.headless", "false");
    }

    // reopens the gui saved with the "Save GUI" button
    private static void onEndTick(Minecraft client) {
        while (restoreScreenKey.consumeClick()) {
            if (SharedVariables.storedScreen != null && SharedVariables.storedScreenHandler != null && client.player != null) {
                client.gui.setScreen(SharedVariables.storedScreen);
                client.player.containerMenu = SharedVariables.storedScreenHandler;
            }
        }
    }

    // handles the "^toggleuiutils" command
    public static void toggleEnabled() {
        SharedVariables.enabled = !SharedVariables.enabled;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.sendSystemMessage(Component.literal("UI-Utils is now " + (SharedVariables.enabled ? "enabled" : "disabled") + "."));
        }
    }
}

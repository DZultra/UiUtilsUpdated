package net.dzultra.ui_utils_updated;

import net.dzultra.ui_utils_updated.config.ConfigScreenFactory;
import net.dzultra.ui_utils_updated.config.ModConfig;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.Minecraft;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

public final class UiUtilsCommand {
    private UiUtilsCommand() {
    }

    static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, context) -> dispatcher.register(literal("uiutils")
                .then(literal("toggle").executes(command -> {
                    boolean enabled = !ModConfig.get().enabled;
                    UiUtilsUpdatedClient.setEnabled(enabled);
                    ModConfig.HANDLER.save();
                    ChatMessages.modToggled(enabled);
                    return 1;
                }))
                .then(literal("config").executes(command -> {
                    Minecraft mc = command.getSource().getClient();
                    // the chat screen closes right after the command runs, which would close the config screen too
                    mc.schedule(() -> mc.gui.setScreen(ConfigScreenFactory.create(mc.gui.screen())));
                    return 1;
                })))
        );
    }
}

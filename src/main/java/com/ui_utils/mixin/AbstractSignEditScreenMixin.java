package com.ui_utils.mixin;

import com.ui_utils.SharedVariables;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractSignEditScreen.class)
public abstract class AbstractSignEditScreenMixin extends Screen {
    private AbstractSignEditScreenMixin() {
        super(Component.empty());
    }

    // called when any sign edit screen is created
    @Inject(at = @At("TAIL"), method = "init")
    private void init(CallbackInfo ci) {
        if (!SharedVariables.enabled) {
            return;
        }

        // closes the sign gui without sending the sign update packet (see ClientConnectionMixin)
        this.addRenderableWidget(Button.builder(Component.literal("Close without packet"), _ -> {
            SharedVariables.shouldEditSign = false;
            this.minecraft.gui.setScreen(null);
        }).width(115).pos(5, 5).build());

        this.addRenderableWidget(Button.builder(Component.literal("Disconnect"), _ -> {
            if (this.minecraft.getConnection() != null) {
                this.minecraft.getConnection().getConnection().disconnect(Component.literal("Disconnecting (UI-UTILS)"));
            }
        }).width(115).pos(5, 35).build());
    }
}

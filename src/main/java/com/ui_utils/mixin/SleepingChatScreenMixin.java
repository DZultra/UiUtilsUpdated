package com.ui_utils.mixin;

import com.ui_utils.SharedVariables;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.InBedChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InBedChatScreen.class)
public abstract class SleepingChatScreenMixin extends Screen {
    private SleepingChatScreenMixin() {
        super(Component.empty());
    }

    @Inject(at = @At("TAIL"), method = "init")
    private void init(CallbackInfo ci) {
        if (!SharedVariables.enabled) {
            return;
        }

        // wakes the player up client-side only
        this.addRenderableWidget(Button.builder(Component.literal("Client wake up"), _ -> {
            if (this.minecraft.player != null) {
                this.minecraft.player.stopSleeping();
                this.minecraft.gui.setScreen(null);
            }
        }).width(115).pos(5, 5).build());
    }
}

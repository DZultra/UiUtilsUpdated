package com.ui_utils.mixin;

import com.ui_utils.SharedVariables;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(JoinMultiplayerScreen.class)
public abstract class MultiplayerScreenMixin extends Screen {
    private MultiplayerScreenMixin() {
        super(Component.empty());
    }

    @Inject(at = @At("TAIL"), method = "init")
    private void init(CallbackInfo ci) {
        if (!SharedVariables.enabled) {
            return;
        }

        this.addRenderableWidget(Button.builder(bypassLabel(), button -> {
            SharedVariables.bypassResourcePack = !SharedVariables.bypassResourcePack;
            button.setMessage(bypassLabel());
        }).width(160).pos(this.width - 170, this.height - 50).build());

        this.addRenderableWidget(Button.builder(forceDenyLabel(), button -> {
            SharedVariables.resourcePackForceDeny = !SharedVariables.resourcePackForceDeny;
            button.setMessage(forceDenyLabel());
        }).width(160).pos(this.width - 170, this.height - 25).build());
    }

    @Unique
    private static Component bypassLabel() {
        return Component.literal("Bypass Resource Pack: " + (SharedVariables.bypassResourcePack ? "ON" : "OFF"));
    }

    @Unique
    private static Component forceDenyLabel() {
        return Component.literal("Force Deny: " + (SharedVariables.resourcePackForceDeny ? "ON" : "OFF"));
    }
}

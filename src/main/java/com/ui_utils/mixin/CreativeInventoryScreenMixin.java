package com.ui_utils.mixin;

import com.ui_utils.gui.ChatBoxHolder;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.PreeditEvent;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// the creative inventory sends keys and characters to its search box (or drops them) instead of the focused widget
@Mixin(CreativeModeInventoryScreen.class)
public class CreativeInventoryScreenMixin {
    @Inject(at = @At("HEAD"), method = "keyPressed", cancellable = true)
    private void keyPressed(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        ChatBoxHolder.keyPressed(this, event, cir);
    }

    @Inject(at = @At("HEAD"), method = "charTyped", cancellable = true)
    private void charTyped(CharacterEvent event, CallbackInfoReturnable<Boolean> cir) {
        ChatBoxHolder.charTyped(this, event, cir);
    }

    @Inject(at = @At("HEAD"), method = "preeditUpdated", cancellable = true)
    private void preeditUpdated(@Nullable PreeditEvent event, CallbackInfoReturnable<Boolean> cir) {
        ChatBoxHolder.preeditUpdated(this, event, cir);
    }
}

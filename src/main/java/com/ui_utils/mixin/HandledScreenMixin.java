package com.ui_utils.mixin;

import com.ui_utils.SharedVariables;
import com.ui_utils.gui.ChatBox;
import com.ui_utils.gui.ChatBoxHolder;
import com.ui_utils.gui.UiUtilsWidgets;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class HandledScreenMixin extends Screen implements ChatBoxHolder {
    private HandledScreenMixin() {
        super(Component.empty());
    }

    @Unique
    private @Nullable ChatBox chatBox;

    @Override
    public @Nullable ChatBox uiUtils$getChatBox() {
        return this.chatBox;
    }

    @Inject(at = @At("TAIL"), method = "init")
    private void init(CallbackInfo ci) {
        this.chatBox = SharedVariables.enabled ? UiUtilsWidgets.addTo(this) : null;
    }

    // while the chat box is focused, keys go to it instead of the inventory key / hotbar / drop handling
    @Inject(at = @At("HEAD"), method = "keyPressed", cancellable = true)
    private void keyPressed(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        ChatBoxHolder.keyPressed(this, event, cir);
    }

    // clicking anywhere else unfocuses the chat box (vanilla only moves focus when another widget is clicked)
    @Inject(at = @At("HEAD"), method = "mouseClicked")
    private void mouseClicked(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        if (this.chatBox != null && this.chatBox.isFocused() && !this.chatBox.isMouseOver(event.x(), event.y())) {
            this.setFocused(null);
        }
    }

    @Inject(at = @At("TAIL"), method = "extractRenderState")
    private void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a, CallbackInfo ci) {
        if (SharedVariables.enabled) {
            UiUtilsWidgets.drawContainerInfo(graphics, this.font);
        }
    }
}

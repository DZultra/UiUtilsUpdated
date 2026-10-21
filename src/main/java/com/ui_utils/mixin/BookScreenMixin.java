package com.ui_utils.mixin;

import com.ui_utils.SharedVariables;
import com.ui_utils.gui.UiUtilsWidgets;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.LecternMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// book screens are not container screens, BookViewScreen also covers LecternScreen
@Mixin({BookViewScreen.class, BookEditScreen.class})
public abstract class BookScreenMixin extends Screen {
    private BookScreenMixin() {
        super(Component.empty());
    }

    @Inject(at = @At("TAIL"), method = "init")
    private void init(CallbackInfo ci) {
        if (SharedVariables.enabled) {
            UiUtilsWidgets.addTo(this);
        }
    }

    // a lectern is the only book gui backed by a container, so only show its sync id / revision
    @Inject(at = @At("TAIL"), method = "extractRenderState")
    private void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a, CallbackInfo ci) {
        if (SharedVariables.enabled && this.minecraft.player != null && this.minecraft.player.containerMenu instanceof LecternMenu) {
            UiUtilsWidgets.drawContainerInfo(graphics, this.font);
        }
    }
}

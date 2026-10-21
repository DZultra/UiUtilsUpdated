package com.ui_utils.mixin;

import com.ui_utils.gui.ChatBoxHolder;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// screens with a recipe book (survival inventory, crafting table, furnaces) let the recipe book handle keys first,
// which e.g. focuses its search box when the chat key is pressed
@Mixin(AbstractRecipeBookScreen.class)
public class RecipeBookScreenMixin {
    @Inject(at = @At("HEAD"), method = "keyPressed", cancellable = true)
    private void keyPressed(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        ChatBoxHolder.keyPressed(this, event, cir);
    }

    @Inject(at = @At("HEAD"), method = "charTyped", cancellable = true)
    private void charTyped(CharacterEvent event, CallbackInfoReturnable<Boolean> cir) {
        ChatBoxHolder.charTyped(this, event, cir);
    }
}

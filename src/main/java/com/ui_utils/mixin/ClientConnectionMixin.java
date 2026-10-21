package com.ui_utils.mixin;

import com.ui_utils.SharedVariables;
import com.ui_utils.UiPackets;
import io.netty.channel.ChannelFutureListener;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundSignUpdatePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Connection.class)
public class ClientConnectionMixin {
    // called when sending any packet
    @Inject(at = @At("HEAD"), method = "sendPacket", cancellable = true)
    private void sendPacket(Packet<?> packet, ChannelFutureListener listener, boolean flush, CallbackInfo ci) {
        if (UiPackets.isUiPacket(packet)) {
            if (!SharedVariables.sendUIPackets) {
                // drop gui related packets
                ci.cancel();
            } else if (SharedVariables.delayUIPackets) {
                // store gui related packets to be sent later
                SharedVariables.delayedUIPackets.add(packet);
                ci.cancel();
            }
        } else if (packet instanceof ServerboundSignUpdatePacket && !SharedVariables.shouldEditSign) {
            // cancels the sign update packet once and re-enables sign editing
            SharedVariables.shouldEditSign = true;
            ci.cancel();
        }
    }
}

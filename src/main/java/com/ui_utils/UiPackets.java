package com.ui_utils;

import com.ui_utils.mixin.accessor.ClientConnectionAccessor;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundContainerButtonClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;

public final class UiPackets {
    private UiPackets() {
    }

    // packets affected by the "Send packets" and "Delay packets" toggles
    public static boolean isUiPacket(Packet<?> packet) {
        return packet instanceof ServerboundContainerClickPacket || packet instanceof ServerboundContainerButtonClickPacket;
    }

    // sends all delayed gui packets and returns how many were sent
    public static int sendDelayed(ClientPacketListener connection) {
        int count = SharedVariables.delayedUIPackets.size();
        for (Packet<?> packet : SharedVariables.delayedUIPackets) {
            connection.send(packet);
        }
        SharedVariables.delayedUIPackets.clear();
        return count;
    }

    // writes a packet straight to the netty channel, bypassing the "Send packets" and "Delay packets" toggles
    public static void sendDirectly(ClientPacketListener connection, Packet<?> packet) {
        ((ClientConnectionAccessor) connection.getConnection()).getChannel().writeAndFlush(packet);
    }
}

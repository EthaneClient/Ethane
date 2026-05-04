package dev.dv4dclient.utility.packet.blocked.impl;

import dev.dv4dclient.utility.interfaces.IMinecraft;
import dev.dv4dclient.utility.packet.DirectionalNetworkBlockage;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.ServerPlayNetworkHandler;

public final class OutboundNetworkBlockage extends DirectionalNetworkBlockage<ServerPlayNetworkHandler> implements IMinecraft {
    public static OutboundNetworkBlockage get() {
        return instance;
    }

    private static final OutboundNetworkBlockage instance;

    static {
        instance = new OutboundNetworkBlockage();
    }

    public static void sendPacketDirect(Packet<?> packet) {
        mc.getNetworkHandler().getConnection().send(packet, null, true);
    }

    @Override
    protected void flushPacket(ClientConnection connection, Packet<?> packet) {
        connection.send(packet, null);
    }
}

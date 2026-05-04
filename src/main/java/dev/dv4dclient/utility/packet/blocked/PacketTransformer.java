package dev.dv4dclient.utility.packet.blocked;

import net.minecraft.network.packet.Packet;

public interface PacketTransformer {
    Packet<?> transform(Packet<?> packet);
}

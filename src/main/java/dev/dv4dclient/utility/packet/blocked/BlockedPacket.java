package dev.dv4dclient.utility.packet.blocked;

import net.minecraft.network.packet.Packet;

public record BlockedPacket(Packet<?> packet, long id) {

}

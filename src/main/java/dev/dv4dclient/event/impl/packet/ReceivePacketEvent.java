package dev.dv4dclient.event.impl.packet;

import dev.dv4dclient.event.EventCancellable;
import lombok.Getter;
import net.minecraft.network.packet.Packet;

@Getter
public final class ReceivePacketEvent extends EventCancellable {
    private final Packet<?> packet;

    public ReceivePacketEvent(final Packet<?> packet) {
        this.packet = packet;
    }

}

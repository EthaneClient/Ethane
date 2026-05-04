package dev.dv4dclient.utility.packet.holder;

import dev.dv4dclient.utility.packet.DirectionalNetworkBlockage;
import dev.dv4dclient.utility.packet.blocked.NetworkBlock;
import dev.dv4dclient.utility.packet.blocked.PacketTransformer;
import dev.dv4dclient.utility.packet.blocked.PacketValidator;

public final class NetworkHolder {
    private final DirectionalNetworkBlockage<?> networkBlockage;
    private final boolean priority;

    public NetworkHolder(DirectionalNetworkBlockage<?> networkBlockage, boolean priority) {
        this.networkBlockage = networkBlockage;
        this.priority = priority;
    }

    public NetworkHolder(DirectionalNetworkBlockage<?> networkBlockage) {
        this(networkBlockage, false);
    }

    private NetworkBlock networkBlock;

    public void block(PacketTransformer packetTransformer, PacketValidator packetValidator) {
        if (this.networkBlock == null) {
            this.networkBlock = this.networkBlockage.newBlockage(packetTransformer, packetValidator, this.priority);
        }
    }

    public void block(PacketTransformer packetTransformer) {
        this.block(packetTransformer, null);
    }

    public void block() {
        this.block(null);
    }

    public void setPacketTransformer(PacketTransformer packetTransformer) {
        if (this.networkBlock != null) {
            this.networkBlock.setPacketTransformer(packetTransformer);
        }
    }

    public void release() {
        if (this.networkBlock != null) {
            this.networkBlockage.releaseBlockage(this.networkBlock);
            this.networkBlock = null;
        }
    }

    public void flush() {
        this.release();
        this.block();
    }

    public boolean isBlocking() {
        return this.networkBlock != null;
    }
}

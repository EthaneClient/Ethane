package dev.dv4dclient.utility.packet.blocked;

import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

@Getter
public final class NetworkBlock {
    private @Nullable @Setter PacketTransformer packetTransformer;
    private final @Nullable PacketValidator packetValidator;
    private final boolean priority;
    private final long id;

    public NetworkBlock(@Nullable PacketTransformer packetTransformer, @Nullable PacketValidator packetValidator, boolean priority, long id) {
        this.packetTransformer = packetTransformer;
        this.packetValidator = packetValidator;
        this.priority = priority;
        this.id = id;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        NetworkBlock block = (NetworkBlock) o;
        return id == block.id;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    private final long creationTime = System.currentTimeMillis();
}

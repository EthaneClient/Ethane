package dev.dv4dclient.mixin.network;

import dev.dv4dclient.event.EventCaller;
import dev.dv4dclient.event.impl.packet.ReceivePacketEvent;
import dev.dv4dclient.event.impl.packet.SendPacketEvent;
import dev.dv4dclient.utility.packet.blocked.impl.OutboundNetworkBlockage;
import io.netty.channel.ChannelFutureListener;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkSide;
import net.minecraft.network.OffThreadException;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BundleS2CPacket;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientConnection.class)
public abstract class ClientConnectionMixin {
    @Shadow
    private static <T extends PacketListener> void handlePacket(Packet<T> packet, PacketListener listener) {
    }

    @Inject(
            method = "<init>",
            at = @At("TAIL")
    )
    private void init(NetworkSide side, CallbackInfo ci) {
        OutboundNetworkBlockage.get().reset();
    }

    @Inject(
            method = "send(Lnet/minecraft/network/packet/Packet;Lio/netty/channel/ChannelFutureListener;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void hookSendPacket(Packet<?> packet, @Nullable ChannelFutureListener channelFutureListener, CallbackInfo ci) {
        final SendPacketEvent event = new SendPacketEvent(packet);
        EventCaller.call(event);
        if (event.isCancelled()) {
            ci.cancel();
        }
    }

    @Inject(method = "handlePacket", at = @At("HEAD"), cancellable = true, require = 1)
    private static void hookReceivePacket(Packet<?> packet, PacketListener listener, CallbackInfo ci) {
        if (packet instanceof BundleS2CPacket bundleS2CPacket) {
            ci.cancel();

            for (Packet<?> packetInBundle : bundleS2CPacket.getPackets()) {
                try {
                    handlePacket(packetInBundle, listener);
                } catch (OffThreadException ignored) {}
            }
            return;
        }

        final ReceivePacketEvent event = new ReceivePacketEvent(packet);
        EventCaller.call(event);

        if (event.isCancelled()) {
            ci.cancel();
        }
    }
}

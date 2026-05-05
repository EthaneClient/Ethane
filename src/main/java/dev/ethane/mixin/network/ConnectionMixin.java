package dev.ethane.mixin.network;

import dev.ethane.event.EventDispatcher;
import dev.ethane.event.defined.network.ReceivePacketEvent;
import dev.ethane.event.defined.network.SendPacketEvent;
import net.minecraft.class_2535;
import net.minecraft.class_2547;
import net.minecraft.class_2596;
import net.minecraft.class_2987;
import net.minecraft.class_8042;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_2535.class})
public abstract class ConnectionMixin {
   @Shadow
   private static <T extends class_2547> void method_10759(class_2596<T> packet, class_2547 packetListener) {
   }

   @Inject(
      method = {"method_10743"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void hookSendPacket(class_2596<?> packet, CallbackInfo ci) {
      SendPacketEvent event = new SendPacketEvent(packet);
      EventDispatcher.dispatch(event);
      if (event.isCancelled()) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"method_10759"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 1
   )
   private static void hookReceivePacket(class_2596<?> packet, class_2547 listener, CallbackInfo ci) {
      if (!(packet instanceof class_8042 clientboundBundlePacket)) {
         ReceivePacketEvent event = new ReceivePacketEvent(packet);
         EventDispatcher.dispatch(event);
         if (event.isCancelled()) {
            ci.cancel();
         }
      } else {
         ci.cancel();

         for (class_2596<?> packetInBundle : clientboundBundlePacket.method_48324()) {
            try {
               method_10759(packetInBundle, listener);
            } catch (class_2987 var7) {
            }
         }
      }
   }
}

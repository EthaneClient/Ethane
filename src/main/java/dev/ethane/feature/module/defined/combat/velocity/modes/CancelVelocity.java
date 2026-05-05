package dev.ethane.feature.module.defined.combat.velocity.modes;

import dev.ethane.event.defined.network.ReceivePacketEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.defined.combat.velocity.VelocityModule;
import dev.ethane.feature.module.property.impl.mode.ModuleMode;
import net.minecraft.class_2743;

public class CancelVelocity extends ModuleMode<VelocityModule> {
   public CancelVelocity(VelocityModule module) {
      super(module);
   }

   @Subscribe
   private void onPacket(ReceivePacketEvent event) {
      if (event.getPacket() instanceof class_2743 packet && packet.method_11818() == this.mc.field_1724.method_5628()) {
         event.setCancelled();
      }
   }

   @Override
   public Enum<?> getValue() {
      return VelocityModule.Mode.CANCEL;
   }
}

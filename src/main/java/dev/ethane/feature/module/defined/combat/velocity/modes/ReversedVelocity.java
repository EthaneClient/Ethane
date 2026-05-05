package dev.ethane.feature.module.defined.combat.velocity.modes;

import dev.ethane.event.defined.network.ReceivePacketEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.defined.combat.velocity.VelocityModule;
import dev.ethane.feature.module.property.impl.mode.ModuleMode;
import net.minecraft.class_243;
import net.minecraft.class_2743;

public class ReversedVelocity extends ModuleMode<VelocityModule> {
   public ReversedVelocity(VelocityModule module) {
      super(module);
   }

   @Subscribe
   private void onPacket(ReceivePacketEvent event) {
      if (event.getPacket() instanceof class_2743 packet && packet.method_11818() == this.mc.field_1724.method_5628()) {
         class_243 motion = packet.method_73085();
         this.mc.field_1724.method_5750(new class_243(motion.field_1352 * -1.0, motion.field_1351, motion.field_1350 * -1.0));
         event.setCancelled();
      }
   }

   @Override
   public Enum<?> getValue() {
      return VelocityModule.Mode.REVERSED;
   }
}

package dev.ethane.feature.module.defined.combat.velocity.modes;

import dev.ethane.event.defined.network.ReceivePacketEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.defined.combat.velocity.VelocityModule;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.NumberProperty;
import dev.ethane.feature.module.property.impl.mode.ModuleMode;
import net.minecraft.class_243;
import net.minecraft.class_2743;

public class CustomVelocity extends ModuleMode<VelocityModule> {
   private final Property<Double> xz = new NumberProperty("X/Z multiplier", this, 1.0, -2.0, 2.0, 0.01);
   private final Property<Double> y = new NumberProperty("Y multiplier", this, 1.0, -2.0, 2.0, 0.01);

   public CustomVelocity(VelocityModule module) {
      super(module);
   }

   @Subscribe
   private void onPacket(ReceivePacketEvent event) {
      if (event.getPacket() instanceof class_2743 packet && packet.method_11818() == this.mc.field_1724.method_5628()) {
         class_243 motion = packet.method_73085();
         this.mc
            .field_1724
            .method_5750(new class_243(motion.field_1352 * this.xz.getValue(), motion.field_1351 * this.y.getValue(), motion.field_1350 * this.xz.getValue()));
         event.setCancelled();
      }
   }

   @Override
   public Enum<?> getValue() {
      return VelocityModule.Mode.CUSTOM;
   }
}

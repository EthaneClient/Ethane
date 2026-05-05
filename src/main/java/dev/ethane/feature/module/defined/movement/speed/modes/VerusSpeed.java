package dev.ethane.feature.module.defined.movement.speed.modes;

import java.util.concurrent.ThreadLocalRandom;
import dev.ethane.event.defined.player.PlayerMovementTickEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.defined.movement.speed.SpeedModule;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.NumberProperty;
import dev.ethane.feature.module.property.impl.mode.ModuleMode;
import dev.ethane.utils.math.MovementUtil;

public class VerusSpeed extends ModuleMode<SpeedModule> {
   private final Property<Double> damageMultiplier = new NumberProperty("Damage multiplier", this, 1.5, 1.0, 4.0, 0.01);

   public VerusSpeed(SpeedModule module) {
      super(module);
   }

   @Subscribe
   private void onTick(PlayerMovementTickEvent event) {
      if (MovementUtil.isMoving()) {
         MovementUtil.strafe(this.mc.field_1724.field_6235 > 0 ? 0.36 * this.damageMultiplier.getValue() : 0.36);
         if (this.mc.field_1724.method_24828()) {
            this.mc.field_1724.method_6043();
            MovementUtil.strafe(ThreadLocalRandom.current().nextDouble(0.36, 0.6));
         }
      }
   }

   @Override
   public Enum<?> getValue() {
      return SpeedModule.Mode.VERUS;
   }
}

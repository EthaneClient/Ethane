package dev.ethane.feature.module.defined.movement.speed.modes;

import dev.ethane.event.defined.player.PlayerMovementTickEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.defined.movement.speed.SpeedModule;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.NumberProperty;
import dev.ethane.feature.module.property.impl.mode.ModuleMode;
import dev.ethane.utils.math.MovementUtil;

public class MotionSpeed extends ModuleMode<SpeedModule> {
   private final Property<Double> speedProperty = new NumberProperty("Speed", this, 0.25, 0.1, 1.5, 0.01);

   public MotionSpeed(SpeedModule module) {
      super(module);
   }

   @Subscribe
   private void onTick(PlayerMovementTickEvent event) {
      if (MovementUtil.isMoving()) {
         if (this.mc.field_1724.method_24828()) {
            this.mc.field_1724.method_6043();
         }

         MovementUtil.strafe(this.speedProperty.getValue());
      }
   }

   @Override
   public Enum<?> getValue() {
      return SpeedModule.Mode.MOTION;
   }
}

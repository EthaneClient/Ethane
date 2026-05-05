package dev.ethane.feature.module.defined.movement.flight.modes;

import dev.ethane.event.defined.player.PlayerMovementTickEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.defined.movement.flight.FlightModule;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.NumberProperty;
import dev.ethane.feature.module.property.impl.mode.ModuleMode;
import dev.ethane.utils.math.MovementUtil;

public class MotionFlight extends ModuleMode<FlightModule> {
   private final Property<Double> speedProperty = new NumberProperty("Speed", this, 0.25, 0.1, 1.5, 0.01);

   public MotionFlight(FlightModule module) {
      super(module);
   }

   @Subscribe
   private void onMotion(PlayerMovementTickEvent event) {
      this.mc
         .field_1724
         .method_18800(
            this.mc.field_1724.method_18798().field_1352,
            this.mc.field_1690.field_1903.method_1434()
               ? this.speedProperty.getValue() / 2.0
               : (this.mc.field_1690.field_1832.method_1434() ? -this.speedProperty.getValue() / 2.0 : 0.0),
            this.mc.field_1724.method_18798().field_1350
         );
      MovementUtil.strafe(this.speedProperty.getValue());
   }

   @Override
   public Enum<?> getValue() {
      return FlightModule.Mode.MOTION;
   }
}

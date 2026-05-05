package dev.ethane.feature.module.defined.movement;

import dev.ethane.event.defined.player.PlayerMovementTickEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.BooleanProperty;
import dev.ethane.utils.math.MovementUtil;

public class FastStopModule extends Module {
   private final Property<Boolean> groundOnly = new BooleanProperty("Ground only", false);

   public FastStopModule() {
      super("Fast Stop", "Stops you instantly.", ModuleCategory.MOVEMENT);
      this.addProperties(new Property[]{this.groundOnly});
   }

   @Subscribe
   private void onTick(PlayerMovementTickEvent event) {
      if (!MovementUtil.isMoving() && (!this.groundOnly.getValue() || this.mc.field_1724.method_24828())) {
         this.mc.field_1724.method_18800(0.0, this.mc.field_1724.method_18798().field_1351, 0.0);
      }
   }
}

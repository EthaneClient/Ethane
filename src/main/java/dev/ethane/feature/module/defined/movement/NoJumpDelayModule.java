package dev.ethane.feature.module.defined.movement;

import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.NumberProperty;

public class NoJumpDelayModule extends Module {
   private final Property<Double> delay = new NumberProperty("Delay", 0.0, 0.0, 10.0, 1.0);

   public NoJumpDelayModule() {
      super("No Jump Delay", "Removes the delay between jumps.", ModuleCategory.MOVEMENT);
      this.addProperties(new Property[]{this.delay});
   }

   public int getDelay() {
      return this.delay.getValue().intValue();
   }
}

package dev.ethane.feature.module.defined.movement;

import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.BooleanProperty;

public class KeepSprintModule extends Module {
   private final Property<Boolean> keepSprint = new BooleanProperty("Keep Sprint", true);
   private final Property<Boolean> keepMotion = new BooleanProperty("Keep Motion", true);

   public KeepSprintModule() {
      super("Keep Sprint", "Prevents you from stopping sprinting after attacking.", ModuleCategory.MOVEMENT);
      this.addProperties(new Property[]{this.keepSprint, this.keepMotion});
   }

   public boolean shouldKeepSprint() {
      return this.isEnabled() && this.keepSprint.getValue();
   }

   public boolean shouldKeepMotion() {
      return this.isEnabled() && this.keepMotion.getValue();
   }
}

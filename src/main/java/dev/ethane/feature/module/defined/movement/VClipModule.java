package dev.ethane.feature.module.defined.movement;

import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.BooleanProperty;
import dev.ethane.feature.module.property.impl.NumberProperty;

public class VClipModule extends Module {
   private final Property<Double> height = new NumberProperty("Height", 10.0, 1.0, 80.0, 0.1);
   private final Property<Boolean> clipUp = new BooleanProperty("Clip Up", false);

   public VClipModule() {
      super("V-Clip", "Teleports you vertically.", ModuleCategory.MOVEMENT);
      this.addProperties(new Property[]{this.height, this.clipUp});
   }

   @Override
   protected void onEnable() {
      if (this.mc.field_1724 != null) {
         double h = this.clipUp.getValue() ? this.height.getValue() : -this.height.getValue();
         this.mc.field_1724.method_5859(this.mc.field_1724.method_23317(), this.mc.field_1724.method_23318() + h, this.mc.field_1724.method_23321());
      }
      this.setEnabled(false);
      super.onEnable();
   }
}

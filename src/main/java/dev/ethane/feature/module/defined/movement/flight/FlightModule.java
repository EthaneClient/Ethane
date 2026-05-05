package dev.ethane.feature.module.defined.movement.flight;

import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.defined.movement.flight.modes.MotionFlight;
import dev.ethane.feature.module.defined.movement.flight.modes.PolarFlight;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.mode.ModeProperty;
import dev.ethane.feature.module.property.impl.mode.ModuleMode;
import dev.ethane.utils.misc.StringUtil;

public class FlightModule extends Module {
   private final ModeProperty<FlightModule.Mode> modeProperty = new ModeProperty<>("Mode", this, FlightModule.Mode.MOTION);

   public FlightModule() {
      super("Flight", "zoomies", ModuleCategory.MOVEMENT);
      this.addProperties(new Property[]{this.modeProperty});
      this.addModes(this.modeProperty, new ModuleMode[]{new MotionFlight(this), new PolarFlight(this)});
   }

   @Override
   public String getSuffix() {
      return StringUtil.normalizeEnumName(this.modeProperty.getValue().toString());
   }

   public static enum Mode {
      MOTION,
      POLAR;
   }
}

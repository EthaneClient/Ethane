package dev.ethane.feature.module.defined.movement.speed;

import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.defined.movement.speed.modes.LegitSpeed;
import dev.ethane.feature.module.defined.movement.speed.modes.MatrixSpeed;
import dev.ethane.feature.module.defined.movement.speed.modes.MotionSpeed;
import dev.ethane.feature.module.defined.movement.speed.modes.PolarSpeed;
import dev.ethane.feature.module.defined.movement.speed.modes.VerusSpeed;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.mode.ModeProperty;
import dev.ethane.feature.module.property.impl.mode.ModuleMode;
import dev.ethane.utils.misc.StringUtil;

public class SpeedModule extends Module {
   private final ModeProperty<SpeedModule.Mode> modeProperty = new ModeProperty<>("Mode", this, SpeedModule.Mode.LEGIT);

   public SpeedModule() {
      super("Speed", "zoomies", ModuleCategory.MOVEMENT);
      this.addProperties(new Property[]{this.modeProperty});
      this.addModes(
         this.modeProperty, new ModuleMode[]{new MotionSpeed(this), new VerusSpeed(this), new LegitSpeed(this), new MatrixSpeed(this), new PolarSpeed(this)}
      );
   }

   @Override
   public String getSuffix() {
      return StringUtil.normalizeEnumName(this.modeProperty.getValue().toString());
   }

   public static enum Mode {
      MOTION,
      VERUS,
      LEGIT,
      MATRIX,
      POLAR;
   }
}

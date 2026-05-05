package dev.ethane.feature.module.defined.movement.noSlow;

import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.defined.movement.noSlow.modes.GrimNoSlow;
import dev.ethane.feature.module.defined.movement.noSlow.modes.VanillaNoSlow;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.mode.ModeProperty;
import dev.ethane.feature.module.property.impl.mode.ModuleMode;
import dev.ethane.utils.misc.StringUtil;

public class NoSlowModule extends Module {
   private final ModeProperty<NoSlowModule.Mode> modeProperty = new ModeProperty<>("Mode", this, NoSlowModule.Mode.VANILLA);

   public NoSlowModule() {
      super("No Slow", "Prevents you from being slowed down while eating", ModuleCategory.MOVEMENT);
      this.addProperties(new Property[]{this.modeProperty});
      this.addModes(this.modeProperty, new ModuleMode[]{new VanillaNoSlow(this), new GrimNoSlow(this)});
   }

   @Override
   public String getSuffix() {
      return StringUtil.normalizeEnumName(this.modeProperty.getValue().toString());
   }

   public static enum Mode {
      VANILLA,
      GRIM;
   }
}

package dev.ethane.feature.module.defined.player.nofall;

import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.defined.player.nofall.modes.CubeCraftNoFall;
import dev.ethane.feature.module.defined.player.nofall.modes.SpoofNoFall;
import dev.ethane.feature.module.defined.player.nofall.modes.VulcanNoFall;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.mode.ModeProperty;
import dev.ethane.feature.module.property.impl.mode.ModuleMode;
import dev.ethane.utils.misc.StringUtil;

public class NoFallModule extends Module {
   private final ModeProperty<NoFallModule.Mode> modeProperty = new ModeProperty<>("Mode", this, NoFallModule.Mode.CUBE$CRAFT);

   public NoFallModule() {
      super("No Fall", "Prevents you from taking fall damage.", ModuleCategory.PLAYER);
      this.addProperties(new Property[]{this.modeProperty});
      this.addModes(this.modeProperty, new ModuleMode[]{new SpoofNoFall(this), new CubeCraftNoFall(this), new VulcanNoFall(this)});
   }

   @Override
   public String getSuffix() {
      return StringUtil.normalizeEnumName(this.modeProperty.getValue().toString());
   }

   public static enum Mode {
      SPOOF,
      CUBE$CRAFT,
      VULCAN;
   }
}

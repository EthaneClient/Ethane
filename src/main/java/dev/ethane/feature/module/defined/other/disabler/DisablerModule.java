package dev.ethane.feature.module.defined.other.disabler;

import java.util.ArrayList;
import java.util.List;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.defined.other.disabler.modes.CubeCraftDisabler;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.mode.ModeProperty;
import dev.ethane.feature.module.property.impl.mode.ModuleMode;
import dev.ethane.utils.misc.StringUtil;
import net.fabricmc.loader.api.FabricLoader;

public class DisablerModule extends Module {
   private final ModeProperty<DisablerModule.Mode> modeProperty;
   private final CubeCraftDisabler cubeCraftDisabler;

   public DisablerModule() {
      super("Disabler", "Disables certain anti-cheat checks.", ModuleCategory.OTHER);
      boolean hasViaFabricPlus = FabricLoader.getInstance().isModLoaded("viafabricplus");
      DisablerModule.Mode[] modes;
      if (hasViaFabricPlus) {
         // ViaFabricPlus-backed modes are intentionally disabled in this workspace build;
         // the dependency is not included by default.
         modes = new DisablerModule.Mode[]{DisablerModule.Mode.CUBE$CRAFT};
      } else {
         modes = new DisablerModule.Mode[]{DisablerModule.Mode.CUBE$CRAFT};
      }

      this.modeProperty = new ModeProperty<>("Mode", this, DisablerModule.Mode.CUBE$CRAFT, modes);
      this.addProperties(new Property[]{this.modeProperty});
      this.cubeCraftDisabler = new CubeCraftDisabler(this);
      List<ModuleMode<DisablerModule>> moduleModes = new ArrayList<>();
      moduleModes.add(this.cubeCraftDisabler);
      this.addModes(this.modeProperty, moduleModes.toArray(new ModuleMode[0]));
   }

   @Override
   public String getSuffix() {
      return this.modeProperty.getValue() == DisablerModule.Mode.CUBE$CRAFT
         ? "CubeCraft (" + this.cubeCraftDisabler.typeProperty.getValue() + ")"
         : StringUtil.normalizeEnumName(this.modeProperty.getValue().toString());
   }

   public static enum Mode {
      CUBE$CRAFT,
      MINI$BLOX;
   }
}

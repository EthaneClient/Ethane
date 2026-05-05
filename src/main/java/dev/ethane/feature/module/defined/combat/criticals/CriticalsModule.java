package dev.ethane.feature.module.defined.combat.criticals;

import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.defined.combat.criticals.modes.PacketCriticals;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.mode.ModeProperty;
import dev.ethane.feature.module.property.impl.mode.ModuleMode;
import dev.ethane.utils.misc.StringUtil;

public class CriticalsModule extends Module {
   private final ModeProperty<CriticalsModule.Mode> modeProperty = new ModeProperty<>("Mode", this, CriticalsModule.Mode.PACKET);

   public CriticalsModule() {
      super("Criticals", "Deals critical's to the enemies using packets.", ModuleCategory.COMBAT);
      this.addProperties(new Property[]{this.modeProperty});
      this.addModes(this.modeProperty, new ModuleMode[]{new PacketCriticals(this)});
   }

   @Override
   public String getSuffix() {
      return StringUtil.normalizeEnumName(this.modeProperty.getValue().toString());
   }

   public static enum Mode {
      PACKET;
   }
}

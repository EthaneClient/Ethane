package dev.ethane.feature.module.defined.combat.velocity;

import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.defined.combat.velocity.modes.CancelVelocity;
import dev.ethane.feature.module.defined.combat.velocity.modes.CustomVelocity;
import dev.ethane.feature.module.defined.combat.velocity.modes.JumpResetVelocity;
import dev.ethane.feature.module.defined.combat.velocity.modes.ReversedVelocity;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.mode.ModeProperty;
import dev.ethane.feature.module.property.impl.mode.ModuleMode;
import dev.ethane.utils.misc.StringUtil;

public class VelocityModule extends Module {
   private final ModeProperty<VelocityModule.Mode> modeProperty = new ModeProperty<>("Mode", this, VelocityModule.Mode.CANCEL);

   public VelocityModule() {
      super("Velocity", "Modifies your knockback", ModuleCategory.COMBAT);
      this.addProperties(new Property[]{this.modeProperty});
      this.addModes(
         this.modeProperty, new ModuleMode[]{new CancelVelocity(this), new ReversedVelocity(this), new CustomVelocity(this), new JumpResetVelocity(this)}
      );
   }

   @Override
   public String getSuffix() {
      return this.modeProperty.getValue().toString();
   }

   public static enum Mode {
      CANCEL,
      REVERSED,
      CUSTOM,
      JUMP_$RESET;

      @Override
      public String toString() {
         return StringUtil.normalizeEnumName(this.name());
      }
   }
}

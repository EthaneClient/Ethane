package dev.ethane.feature.module.defined.combat;

import dev.ethane.event.defined.combat.AttackEvent;
import dev.ethane.event.defined.press.MoveInputEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.EnumProperty;
import dev.ethane.feature.module.property.impl.NumberProperty;
import lombok.Generated;

public class SuperKnockbackModule extends Module {
   private final EnumProperty<SuperKnockbackModule.Mode> mode = new EnumProperty<>("Mode", SuperKnockbackModule.Mode.WTAP);
   private final NumberProperty wait = new NumberProperty("Wait", 1.0, 0.0, 10.0, 1.0);
   private final NumberProperty hold = new NumberProperty("Hold", 2.0, 1.0, 10.0, 1.0);
   private int waitingTicks = -1;
   private int holdingTicks = -1;

   public SuperKnockbackModule() {
      super("Super Knockback", "Increases knockback by manipulating your movement inputs.", ModuleCategory.COMBAT);
      this.addProperties(new Property[]{this.mode, this.wait, this.hold});
   }

   @Subscribe
   private void onAttack(AttackEvent event) {
      if (this.holdingTicks <= 0 && this.waitingTicks <= 0) {
         this.waitingTicks = this.wait.getValue().intValue();
      }
   }

   @Subscribe
   private void onMoveInput(MoveInputEvent event) {
      if (this.waitingTicks > 0) {
         this.waitingTicks--;
         if (this.waitingTicks <= 0) {
            this.holdingTicks = this.hold.getValue().intValue();
         }
      }

      if (this.holdingTicks > 0) {
         switch ((SuperKnockbackModule.Mode)this.mode.getValue()) {
            case WTAP:
               event.setForward(0.0F);
               break;
            case STAP:
               event.setForward(-1.0F);
         }

         this.holdingTicks--;
      }
   }

   private static enum Mode {
      WTAP("W-Tap"),
      STAP("S-Tap");

      private final String name;

      @Override
      public String toString() {
         return this.name;
      }

      @Generated
      private Mode(final String name) {
         this.name = name;
      }
   }
}

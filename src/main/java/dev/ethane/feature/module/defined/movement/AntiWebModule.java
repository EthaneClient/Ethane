package dev.ethane.feature.module.defined.movement;

import dev.ethane.event.defined.game.PreGameTickEvent;
import dev.ethane.event.defined.press.MoveInputEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.mode.ModeProperty;
import net.minecraft.class_2560;

public class AntiWebModule extends Module {
   private final ModeProperty<Mode> mode = new ModeProperty<>("Mode", this, Mode.INTAVE);
   private boolean wasInWeb = false;
   private int counter = 0;

   public AntiWebModule() {
      super("AntiWeb", "Allows faster movement through cobwebs.", ModuleCategory.MOVEMENT);
      this.addProperties(new Property[]{this.mode});
   }

   private boolean isInWeb() {
      return mc.field_1687.method_8320(mc.field_1724.method_24515()).method_26204() instanceof class_2560;
   }

   @Subscribe
   private void onTick(PreGameTickEvent event) {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null) {
         if (isInWeb()) {
            // Set onGround via field directly
            this.mc.field_1724.field_5952 = false;
            
            switch (this.mode.getValue()) {
               case INTAVE:
                  if (!this.mc.field_1724.field_5992) { // verticalCollision
                     this.mc.field_1724.field_6241 = 0.8F; // flyingSpeed
                  } else if (!this.mc.field_1724.field_3913.method_20622() && this.mc.field_1690.field_1903.method_1434() && this.mc.field_1724.field_5992) {
                     // hasForwardMovement() check instead of field_1878 == 0
                     this.mc.field_1724.field_6241 = 0.74F;
                  } else {
                     this.mc.field_1724.field_6241 = 0.2F;
                     this.mc.field_1724.field_5952 = true;
                  }
                  break;
               case IGNORE:
                  this.mc.field_1724.field_6241 = 0.8F;
                  break;
            }
            this.wasInWeb = true;
         } else if (this.mc.field_1724.field_6241 > 0.03F && this.wasInWeb) {
            this.wasInWeb = false;
            this.mc.field_1724.field_6241 = 0.02F;
         }
      }
   }

   @Subscribe
   private void onMoveInput(MoveInputEvent event) {
      if (this.mc.field_1724 != null && this.mode.getValue() == Mode.INTAVE) {
         if (this.mc.field_1724.field_5992) {
            if (isInWeb() && !this.mc.field_1724.field_3913.method_20622() && this.mc.field_1690.field_1903.method_1434()) {
               event.setForward(this.counter % 5 == 0 ? 0.0F : 1.0F);
               this.counter++;
            }
         } else if (isInWeb()) {
            if (this.mc.field_1724.method_5624()) { // isSprinting
               event.setForward(0.0F);
            }
            event.setSneak(true);
            event.setForward(Math.max(-0.3F, Math.min(0.3F, event.getForward())));
            event.setSideways(Math.max(-0.3F, Math.min(0.3F, event.getForward() == 0.0F ? event.getSideways() : 0.0F)));
         }
      }
   }

   @Override
   protected void onEnable() {
      this.wasInWeb = false;
      this.counter = 0;
      if (this.mc.field_1724 != null) {
         this.mc.field_1724.field_6241 = 0.02F;
      }
      super.onEnable();
   }

   public enum Mode {
      INTAVE, IGNORE;
   }
}

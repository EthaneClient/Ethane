package dev.ethane.feature.module.defined.movement;

import dev.ethane.event.defined.game.PreGameTickEvent;
import dev.ethane.event.defined.press.MoveInputEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.mode.ModeProperty;
import net.minecraft.class_3532;

public class AntiWebModule extends Module {
   private final ModeProperty<Mode> mode = new ModeProperty<>("Mode", this, Mode.INTAVE);
   private boolean wasInWeb = false;
   private int counter = 0;

   public AntiWebModule() {
      super("AntiWeb", "Allows faster movement through cobwebs.", ModuleCategory.MOVEMENT);
      this.addProperties(new Property[]{this.mode});
   }

   @Subscribe
   private void onTick(PreGameTickEvent event) {
      if (this.mc.field_1724 != null) {
         if (this.mc.field_1724.field_5987) {
            this.mc.field_1724.method_24828(false); // onGround = false
            
            switch (this.mode.getValue()) {
               case INTAVE:
                  if (!this.mc.field_1724.field_36331) { // verticalCollision
                     this.mc.field_1724.field_6241 = 0.8F; // jumpMovementFactor
                  } else if (this.mc.field_1724.field_3913.field_1878 == 0.0F && this.mc.field_1690.field_1903.method_1434() && this.mc.field_1724.field_36331) {
                     this.mc.field_1724.field_6241 = 0.74F;
                  } else {
                     this.mc.field_1724.field_6241 = 0.2F;
                     this.mc.field_1724.method_24828(true);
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
         if (this.mc.field_1724.field_36331) {
            if (this.mc.field_1724.field_5987 && this.mc.field_1724.field_3913.field_1878 == 0.0F && this.mc.field_1690.field_1903.method_1434()) {
               event.setForward(this.counter % 5 == 0 ? 0.0F : 1.0F);
               this.counter++;
            }
         } else if (this.mc.field_1724.field_5987) {
            if (this.mc.field_1724.method_5624()) { // isSprinting
               event.setForward(0.0F);
            }
            event.setSneak(true);
            event.setForward(class_3532.method_15350(event.getForward(), -0.3F, 0.3F));
            event.setSideways(class_3532.method_15350(event.getForward() == 0.0F ? event.getSideways() : 0.0F, -0.3F, 0.3F));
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

   public static enum Mode {
      INTAVE, IGNORE;
   }
}

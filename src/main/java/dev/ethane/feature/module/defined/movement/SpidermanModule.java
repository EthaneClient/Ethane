package dev.ethane.feature.module.defined.movement;

import dev.ethane.event.defined.game.PreGameTickEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.NumberProperty;
import net.minecraft.class_1268;
import net.minecraft.class_1747;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_3965;

public class SpidermanModule extends Module {
   private final Property<Double> jumpMotion = new NumberProperty("Jump Motion", 0.42, 0.1, 1.0, 0.01);
   private final Property<Double> climbDelay = new NumberProperty("Climb Delay", 4.0, 2.0, 10.0, 1.0);
   
   private boolean wasOnGround = false;
   private int ticksSincePlace = 0;

   public SpidermanModule() {
      super("Spiderman", "with great power comes great responsibility.", ModuleCategory.MOVEMENT);
      this.addProperties(new Property[]{this.jumpMotion, this.climbDelay});
   }

   @Subscribe
   private void onTick(PreGameTickEvent event) {
      if (this.mc.field_1724 == null) return;

      this.ticksSincePlace++;
      boolean onGround = this.mc.field_1724.method_24828();
      boolean collided = this.mc.field_1724.field_5976; // horizontalCollision
      boolean justLanded = onGround && !this.wasOnGround;

      if (collided && justLanded && this.ticksSincePlace >= this.climbDelay.getValue().intValue()) {
         int slot = this.findBlockSlot();
         if (slot != -1) {
            int prevSlot = this.mc.field_1724.method_31548().method_67532(); // inventory.selectedSlot
            this.mc.field_1724.method_31548().method_61496(slot);

            class_2338 pos = this.mc.field_1724.method_24515().method_10095();
            class_3965 hitResult = new class_3965(new class_243(pos.method_10263() + 0.5, pos.method_10264() + 1.0, pos.method_10260() + 0.5), class_2350.field_11036, pos, false);
            
            this.mc.field_1761.method_2896(this.mc.field_1724, class_1268.field_5808, hitResult);
            this.mc.field_1724.method_6104(class_1268.field_5808);

            this.mc.field_1724.method_31548().method_61496(prevSlot);
            this.mc.field_1724.method_18800(this.mc.field_1724.method_18798().field_1352, this.jumpMotion.getValue(), this.mc.field_1724.method_18798().field_1350);

            this.ticksSincePlace = -(int) (Math.random() * 2);
         }
      }

      this.wasOnGround = onGround;
   }

   private int findBlockSlot() {
      for (int i = 0; i < 9; i++) {
         if (this.mc.field_1724.method_31548().method_5438(i).method_7909() instanceof class_1747) {
            return i;
         }
      }
      return -1;
   }

   @Override
   protected void onEnable() {
      this.wasOnGround = false;
      this.ticksSincePlace = 0;
      super.onEnable();
   }
}

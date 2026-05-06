package dev.ethane.feature.module.defined.player;

import dev.ethane.event.defined.network.SendPacketEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.BooleanProperty;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_2846; // PlayerDiggingS2CPacket
import net.minecraft.class_1799;

public class AutoToolModule extends Module {
   private final Property<Boolean> onlyWhenSneaking = new BooleanProperty("Only When Sneaking", false);
   private int lastSlot = -1;

   public AutoToolModule() {
      super("Auto Tool", "Automatically switches to the best tool for the block.", ModuleCategory.PLAYER);
      this.addProperties(new Property[]{this.onlyWhenSneaking});
   }

   @Subscribe
   private void onPacketSend(SendPacketEvent event) {
      if (this.mc.field_1724 == null || this.mc.field_1687 == null) return;
      if (this.onlyWhenSneaking.getValue() && !this.mc.field_1724.method_5715()) return;

      if (event.getPacket() instanceof class_2846) {
         class_2846 p = (class_2846) event.getPacket();
         if (p.method_12363() == class_2846.class_2847.field_12968) { // START_DESTROY_BLOCK
            class_2338 pos = p.method_12362();
            class_2680 state = this.mc.field_1687.method_8320(pos);
            int bestSlot = this.findBestSlot(state);
            if (bestSlot != -1 && bestSlot != this.mc.field_1724.method_31548().field_7545) {
               this.lastSlot = this.mc.field_1724.method_31548().field_7545;
               this.mc.field_1724.method_31548().field_7545 = bestSlot;
            }
         } else if (p.method_12363() == class_2846.class_2847.field_12973 || p.method_12363() == class_2846.class_2847.field_12971) { // STOP or ABORT
            if (this.lastSlot != -1) {
               this.mc.field_1724.method_31548().field_7545 = this.lastSlot;
               this.lastSlot = -1;
            }
         }
      }
   }

   private int findBestSlot(class_2680 state) {
      int bestSlot = -1;
      float bestSpeed = 1.0F;
      for (int i = 0; i < 9; i++) {
         class_1799 stack = this.mc.field_1724.method_31548().method_5438(i);
         float speed = stack.method_7924(state); // getMiningSpeedMultiplier
         if (speed > bestSpeed) {
            bestSpeed = speed;
            bestSlot = i;
         }
      }
      return bestSlot;
   }
}

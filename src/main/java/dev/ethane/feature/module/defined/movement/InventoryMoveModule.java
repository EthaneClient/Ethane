package dev.ethane.feature.module.defined.movement;

import dev.ethane.event.defined.press.MoveInputEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.mixin.accessor.KeyBindingAccessor;
import net.minecraft.class_3675;
import net.minecraft.class_408;

public class InventoryMoveModule extends Module {
   public InventoryMoveModule() {
      super("InventoryMove", "hold on let me dig in my pocket rq", ModuleCategory.MOVEMENT);
   }

   @Subscribe
   private void onInput(MoveInputEvent event) {
      if (this.mc.field_1724 != null && this.mc.field_1755 != null && !(this.mc.field_1755 instanceof class_408)) {
         net.minecraft.class_1041 window = this.mc.method_22683();
         
         boolean forward = class_3675.method_15987(window, ((KeyBindingAccessor)this.mc.field_1690.field_1894).getBoundKey().method_1444());
         boolean back = class_3675.method_15987(window, ((KeyBindingAccessor)this.mc.field_1690.field_1881).getBoundKey().method_1444());
         boolean left = class_3675.method_15987(window, ((KeyBindingAccessor)this.mc.field_1690.field_1913).getBoundKey().method_1444());
         boolean right = class_3675.method_15987(window, ((KeyBindingAccessor)this.mc.field_1690.field_1849).getBoundKey().method_1444());
         boolean jump = class_3675.method_15987(window, ((KeyBindingAccessor)this.mc.field_1690.field_1903).getBoundKey().method_1444());
         boolean sneak = class_3675.method_15987(window, ((KeyBindingAccessor)this.mc.field_1690.field_1832).getBoundKey().method_1444());

         float forwardMovement = 0.0f;
         if (forward) forwardMovement++;
         if (back) forwardMovement--;
         
         float sidewaysMovement = 0.0f;
         if (left) sidewaysMovement++;
         if (right) sidewaysMovement--;

         event.setForward(forwardMovement);
         event.setSideways(sidewaysMovement);
         event.setJump(jump);
         event.setSneak(sneak);
      }
   }
}

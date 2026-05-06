package dev.ethane.feature.module.defined.movement;

import dev.ethane.event.defined.press.MoveInputEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;

public class SneakModule extends Module {
   public SneakModule() {
      super("Sneak", "Prevents you from slowing down while sneaking.", ModuleCategory.MOVEMENT);
   }

   @Subscribe
   private void onMoveInput(MoveInputEvent event) {
      if (this.mc.field_1724 != null && this.mc.field_1724.method_5715()) { // isSneaking
         event.setForward(event.getForward() / 0.3F);
         event.setSideways(event.getSideways() / 0.3F);
      }
   }
}

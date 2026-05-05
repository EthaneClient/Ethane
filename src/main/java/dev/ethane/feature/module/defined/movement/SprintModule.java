package dev.ethane.feature.module.defined.movement;

import dev.ethane.event.defined.press.MoveInputEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;

public class SprintModule extends Module {
   public SprintModule() {
      super("Sprint", "Automatically sprints.", ModuleCategory.MOVEMENT);
   }

   @Subscribe
   private void onInput(MoveInputEvent event) {
      event.setSprint(true);
   }
}

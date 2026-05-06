package dev.ethane.feature.module.defined.player;

import dev.ethane.event.defined.game.PreGameTickEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.BooleanProperty;

public class DisablerModule extends Module {
   private final Property<Boolean> sprint = new BooleanProperty("Omnisprint", false);

   public DisablerModule() {
      super("Disabler", "ew, anticheat, disgusting.", ModuleCategory.PLAYER);
      this.addProperties(new Property[]{this.sprint});
   }

   @Subscribe
   private void onTick(PreGameTickEvent event) {
      if (this.mc.field_1724 != null && this.sprint.getValue()) {
         this.mc.field_1724.method_5728(false); // setSprinting
      }
   }
}

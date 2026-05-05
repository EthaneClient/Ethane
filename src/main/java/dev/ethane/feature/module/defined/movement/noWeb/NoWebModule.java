package dev.ethane.feature.module.defined.movement.noWeb;

import dev.ethane.event.defined.game.WebBlockCollisionEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.BooleanProperty;
import dev.ethane.utils.math.MovementUtil;

public class NoWebModule extends Module {
   private final Property<Boolean> grim = new BooleanProperty("Grim", false);

   public NoWebModule() {
      super("No Web", "Disables web collision so you don't get slowed down.", ModuleCategory.MOVEMENT);
      this.addProperties(new Property[]{this.grim});
   }

   @Subscribe
   private void onCollision(WebBlockCollisionEvent e) {
      if (this.grim.getValue()) {
         MovementUtil.strafe(0.6);
      } else {
         e.setCancelled();
      }
   }
}

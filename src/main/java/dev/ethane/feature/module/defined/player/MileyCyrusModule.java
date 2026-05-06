package dev.ethane.feature.module.defined.player;

import dev.ethane.event.defined.game.PreGameTickEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;

public class MileyCyrusModule extends Module {
   public MileyCyrusModule() {
      super("Miley Cyrus", "Automatically twerks.", ModuleCategory.PLAYER);
   }

   @Subscribe
   private void onTick(PreGameTickEvent event) {
      if (this.mc.field_1724 != null) {
         this.mc.field_1690.field_1832.method_23481(this.mc.field_1724.field_6012 % 2 == 0); // keyBindSneak.setPressed
      }
   }

   @Override
   protected void onDisable() {
      if (this.mc.field_1690 != null) {
         this.mc.field_1690.field_1832.method_23481(false);
      }
      super.onDisable();
   }
}

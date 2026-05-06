package dev.ethane.feature.module.defined.player;

import dev.ethane.event.defined.game.PreGameTickEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;

public class NoClipModule extends Module {
   public NoClipModule() {
      super("No Clip", "im just a spooky ghost i swr", ModuleCategory.PLAYER);
   }

   @Subscribe
   private void onTick(PreGameTickEvent event) {
      if (this.mc.field_1724 != null) {
         this.mc.field_1724.field_6014 = true; // noClip
      }
   }

   @Override
   protected void onDisable() {
      if (this.mc.field_1724 != null) {
         this.mc.field_1724.field_6014 = false;
      }
      super.onDisable();
   }
}

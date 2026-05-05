package dev.ethane.feature.module.defined.movement.noSlow.modes;

import dev.ethane.event.defined.player.PlayerSlowDownEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.defined.movement.noSlow.NoSlowModule;
import dev.ethane.feature.module.property.impl.mode.ModuleMode;

public class GrimNoSlow extends ModuleMode<NoSlowModule> {
   public GrimNoSlow(NoSlowModule module) {
      super(module);
   }

   @Subscribe
   private void onSlowDown(PlayerSlowDownEvent event) {
      if (this.mc.field_1724.field_6012 % 2 == 0) {
         event.setCancelled();
      }
   }

   @Override
   public Enum<?> getValue() {
      return NoSlowModule.Mode.GRIM;
   }
}

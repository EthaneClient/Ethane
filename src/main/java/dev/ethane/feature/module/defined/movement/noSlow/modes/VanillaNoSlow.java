package dev.ethane.feature.module.defined.movement.noSlow.modes;

import dev.ethane.event.defined.player.PlayerSlowDownEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.defined.movement.noSlow.NoSlowModule;
import dev.ethane.feature.module.property.impl.mode.ModuleMode;

public class VanillaNoSlow extends ModuleMode<NoSlowModule> {
   public VanillaNoSlow(NoSlowModule module) {
      super(module);
   }

   @Subscribe
   private void onSlowDown(PlayerSlowDownEvent event) {
      event.setCancelled();
   }

   @Override
   public Enum<?> getValue() {
      return NoSlowModule.Mode.VANILLA;
   }
}

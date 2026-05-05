package dev.ethane.feature.module.defined.player.nofall.modes;

import dev.ethane.event.defined.player.PlayerMovementTickEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.defined.player.nofall.NoFallModule;
import dev.ethane.feature.module.property.impl.mode.ModuleMode;

public class SpoofNoFall extends ModuleMode<NoFallModule> {
   public SpoofNoFall(NoFallModule module) {
      super(module);
   }

   @Subscribe
   private void onTick(PlayerMovementTickEvent event) {
      event.setGround(true);
   }

   @Override
   public Enum<?> getValue() {
      return NoFallModule.Mode.SPOOF;
   }
}

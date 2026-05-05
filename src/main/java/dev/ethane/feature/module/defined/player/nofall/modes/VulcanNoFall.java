package dev.ethane.feature.module.defined.player.nofall.modes;

import dev.ethane.event.defined.player.PlayerMovementTickEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.defined.player.nofall.NoFallModule;
import dev.ethane.feature.module.property.impl.mode.ModuleMode;

public class VulcanNoFall extends ModuleMode<NoFallModule> {
   public VulcanNoFall(NoFallModule module) {
      super(module);
   }

   @Subscribe
   private void onTick(PlayerMovementTickEvent event) {
      if (this.mc.field_1724.field_6017 >= 3.0) {
         event.setGround(true);
         this.mc.field_1724.method_18800(this.mc.field_1724.method_18798().field_1352, -0.09800000190735147, this.mc.field_1724.method_18798().field_1350);
         this.mc.field_1724.field_6017 = 0.0;
      }
   }

   @Override
   public Enum<?> getValue() {
      return NoFallModule.Mode.VULCAN;
   }
}

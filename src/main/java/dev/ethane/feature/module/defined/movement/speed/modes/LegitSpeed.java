package dev.ethane.feature.module.defined.movement.speed.modes;

import dev.ethane.event.defined.press.MoveInputEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.defined.movement.speed.SpeedModule;
import dev.ethane.feature.module.property.impl.mode.ModuleMode;
import dev.ethane.utils.math.MovementUtil;

public class LegitSpeed extends ModuleMode<SpeedModule> {
   public LegitSpeed(SpeedModule module) {
      super(module);
   }

   @Subscribe
   private void onInput(MoveInputEvent event) {
      if (MovementUtil.isMoving()) {
         event.setJump(true);
      }
   }

   @Override
   public Enum<?> getValue() {
      return SpeedModule.Mode.LEGIT;
   }
}

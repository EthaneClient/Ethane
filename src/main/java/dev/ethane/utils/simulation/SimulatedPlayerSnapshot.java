package dev.ethane.utils.simulation;

import net.minecraft.class_243;

public record SimulatedPlayerSnapshot(class_243 pos, double fallDistance, class_243 velocity, boolean onGround, boolean clipLedged) {
   public SimulatedPlayerSnapshot(SimulatedPlayer s) {
      this(s.pos, s.fallDistance, s.deltaMovement, s.onGround, s.isClipLedged());
   }
}

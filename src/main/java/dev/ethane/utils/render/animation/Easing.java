package dev.ethane.utils.render.animation;

import java.util.function.Function;
import lombok.Generated;

public enum Easing {
   SMOOTH(x -> -2.0 * Math.pow(x, 3.0) + 3.0 * Math.pow(x, 2.0)),
   DECELERATE(x -> 1.0 - (x - 1.0) * (x - 1.0)),
   IN_OUT_SINE(x -> -(Math.cos(Math.PI * x) - 1.0) / 2.0),
   OUT_SINE(x -> Math.sin(x * (Math.PI / 2))),
   OUT_ELASTIC(x -> x == 0.0 ? 0.0 : (x == 1.0 ? 1.0 : Math.pow(2.0, -10.0 * x) * Math.sin((x * 10.0 - 0.75) * (Math.PI * 2.0 / 3.0)) * 0.5 + 1.0)),
   OUT_BACK(x -> 1.0 + 2.70158 * Math.pow(x - 1.0, 3.0) + 1.70158 * Math.pow(x - 1.0, 2.0)),
   OUT_QUART(x -> 1.0 - Math.pow(1.0 - x, 4.0)),
   OUT_EXPO(x -> x == 1.0 ? 1.0 : 1.0 - Math.pow(2.0, -10.0 * x)),
   IN_BACK(x -> 2.70158 * x * x * x - 1.70158 * x * x),
   IN_SINE(x -> Math.sqrt(1.0 - Math.pow(x - 1.0, 2.0))),
   LINEAR(x -> x),
   ELASTIC_BOUNCE(t -> {
      double freq = 2.6;
      double decay = 4.0;
      return 1.0 - Math.cos(freq * t * 2.0 * Math.PI) / Math.exp(decay * t);
   });

   private final Function<Double, Double> function;

   @Generated
   public Function<Double, Double> getFunction() {
      return this.function;
   }

   @Generated
   private Easing(final Function<Double, Double> function) {
      this.function = function;
   }
}

package dev.ethane.feature.module.defined.combat;

import dev.ethane.event.defined.game.PreGameTickEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.helper.impl.player.timer.TimerHelper;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.NumberProperty;
import net.minecraft.class_1309;

import java.util.Comparator;
import java.util.stream.StreamSupport;

public class TickBaseModule extends Module {
   private final Property<Double> targetRange = new NumberProperty("Target Range", 4.0, 1.0, 8.0, 0.1);
   private final Property<Double> maxTicks = new NumberProperty("Max Ticks", 7.0, 2.0, 20.0, 1.0);
   
   private float currentTimer = 1.0F;
   private int remainingBalance = 0;
   private boolean balancing = false;

   public TickBaseModule() {
      super("Tick Base", "cs hake 2005", ModuleCategory.COMBAT);
      this.addProperties(new Property[]{this.targetRange, this.maxTicks});
   }

   @Subscribe
   private void onTick(PreGameTickEvent event) {
      if (this.mc.field_1724 == null || this.mc.field_1687 == null) return;

      if (this.currentTimer != 1.0F) {
         if (this.balancing) {
            this.remainingBalance--;
            if (this.remainingBalance <= 1) this.reset();
            return;
         }

         TimerHelper.getInstance().set(this.currentTimer);
         this.balancing = true;
         return;
      }

      class_1309 target = this.findTarget();
      if (target == null) return;

      double distance = this.mc.field_1724.method_5739(target);
      if (distance > this.targetRange.getValue() && distance <= this.targetRange.getValue() + 3.0) {
         this.remainingBalance = this.maxTicks.getValue().intValue();
         this.currentTimer = 1.0F / this.remainingBalance;
         TimerHelper.getInstance().set(this.currentTimer);
      }
   }

   private void reset() {
      TimerHelper.getInstance().set(1.0F);
      this.currentTimer = 1.0F;
      this.remainingBalance = 0;
      this.balancing = false;
   }

   private class_1309 findTarget() {
      return StreamSupport.stream(this.mc.field_1687.method_18112().spliterator(), false)
         .filter(e -> e instanceof class_1309 && e != this.mc.field_1724)
         .map(e -> (class_1309) e)
         .filter(e -> !e.method_29504() && e.method_6032() > 0)
         .min(Comparator.comparingDouble(e -> (double)this.mc.field_1724.method_5739(e)))
         .orElse(null);
   }

   @Override
   protected void onDisable() {
      this.reset();
      super.onDisable();
   }
}

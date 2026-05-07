package dev.ethane.feature.module.defined.combat;

import dev.ethane.event.defined.game.PreGameTickEvent;
import dev.ethane.event.defined.network.SendPacketEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.NumberProperty;
import net.minecraft.class_2596;

import java.util.ArrayList;
import java.util.List;

public class FakeLagModule extends Module {
   private final Property<Double> minTicks = new NumberProperty("Min Pulse Ticks", 1.0, 1.0, 20.0, 1.0);
   private final Property<Double> maxTicks = new NumberProperty("Max Pulse Ticks", 4.0, 1.0, 20.0, 1.0);
   
   private final List<class_2596<?>> heldPackets = new ArrayList<>();
   private int pulseTicks = -1;

   public FakeLagModule() {
      super("Fake Lag", "BRO IM JUST LAGGING BROO", ModuleCategory.COMBAT);
      this.addProperties(new Property[]{this.minTicks, this.maxTicks});
   }

   @Subscribe
   private void onTick(PreGameTickEvent event) {
      if (this.mc.field_1724 == null) return;

      if (this.pulseTicks == -1) {
         double min = this.minTicks.getValue();
         double max = this.maxTicks.getValue();
         this.pulseTicks = (int) (min + Math.random() * (max - min));
      } else if (this.pulseTicks == 0) {
         this.release();
         this.pulseTicks = -1;
      } else {
         this.pulseTicks--;
      }
   }

   @Subscribe
   private void onPacketSend(SendPacketEvent event) {
      if (this.pulseTicks > 0) {
         synchronized (this.heldPackets) {
            this.heldPackets.add(event.getPacket());
         }
         event.setCancelled(true);
      }
   }

   private void release() {
      if (this.heldPackets.isEmpty()) return;
      synchronized (this.heldPackets) {
         for (class_2596<?> p : this.heldPackets) {
            this.mc.method_1562().method_48296().method_10743(p);
         }
         this.heldPackets.clear();
      }
   }

   @Override
   protected void onDisable() {
      this.release();
      this.pulseTicks = -1;
      super.onDisable();
   }
}

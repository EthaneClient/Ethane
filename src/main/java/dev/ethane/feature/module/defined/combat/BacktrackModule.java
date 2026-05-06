package dev.ethane.feature.module.defined.combat;

import dev.ethane.event.defined.game.PreGameTickEvent;
import dev.ethane.event.defined.network.ReceivePacketEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.BooleanProperty;
import dev.ethane.feature.module.property.impl.NumberProperty;
import dev.ethane.utils.player.IBacktrackEntity;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_2596;
import net.minecraft.class_2664; // EntityVelocityUpdateS2CPacket
import net.minecraft.class_2670; // ExplosionS2CPacket
import net.minecraft.class_2724; // EntityPositionS2CPacket
import net.minecraft.class_2684; // EntityS2CPacket
import net.minecraft.class_2734; // KeepAliveS2CPacket
import net.minecraft.class_2761; // WorldTimeUpdateS2CPacket
import net.minecraft.class_238;
import net.minecraft.class_243;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class BacktrackModule extends Module {
   private final Property<Double> range = new NumberProperty("Range", 6.0, 3.0, 10.0, 0.1);
   private final Property<Double> delay = new NumberProperty("Max Delay", 1000.0, 0.0, 5000.0, 100.0);
   private final Property<Boolean> delayVelocity = new BooleanProperty("Delay Velocity", true);
   
   private final List<class_2596<?>> heldPackets = new ArrayList<>();
   private class_1309 target = null;
   private long blockStartTime = -1;
   private boolean blocking = false;

   public BacktrackModule() {
      super("Backtrack", "Hits entities where they were.", ModuleCategory.COMBAT);
      this.addProperties(new Property[]{this.range, this.delay, this.delayVelocity});
   }

   @Subscribe
   private void onTick(PreGameTickEvent event) {
      if (this.mc.field_1724 == null || this.mc.field_1687 == null) return;

      this.target = this.findTarget();
      if (this.target == null) {
         this.release();
         return;
      }

      IBacktrackEntity iface = (IBacktrackEntity) this.target;
      class_243 realPos = new class_243(iface.getRealPosX(), iface.getRealPosY(), iface.getRealPosZ());
      class_243 srvPos = this.target.method_19538();

      double distToReal = this.mc.field_1724.method_33571().method_1022(realPos);
      double distToSrv = this.mc.field_1724.method_33571().method_1022(srvPos);

      boolean withinTime = this.blockStartTime < 0 || (System.currentTimeMillis() - this.blockStartTime) < this.delay.getValue();
      
      if (distToSrv < distToReal && distToSrv < this.range.getValue() && withinTime) {
         if (!this.blocking) this.blockStartTime = System.currentTimeMillis();
         this.blocking = true;
      } else {
         this.release();
      }
   }

   @Subscribe
   private void onPacketReceive(ReceivePacketEvent event) {
      if (this.mc.field_1724 == null || this.mc.field_1687 == null) return;

      class_2596<?> p = event.getPacket();

      if (p instanceof class_2684) {
         class_2684 pkt = (class_2684) p;
         class_1297 e = pkt.method_11470(this.mc.field_1687);
         if (e instanceof class_1309) {
            IBacktrackEntity iface = (IBacktrackEntity) e;
            iface.setRealPosX(iface.getRealPosX() + pkt.method_11471() / 4096.0);
            iface.setRealPosY(iface.getRealPosY() + pkt.method_11472() / 4096.0);
            iface.setRealPosZ(iface.getRealPosZ() + pkt.method_11469() / 4096.0);
         }
      }

      if (p instanceof class_2724) {
         class_2724 pkt = (class_2724) p;
         class_1297 e = this.mc.field_1687.method_8469(pkt.method_11777());
         if (e instanceof class_1309) {
            IBacktrackEntity iface = (IBacktrackEntity) e;
            iface.setRealPosX(pkt.method_11778());
            iface.setRealPosY(pkt.method_11779());
            iface.setRealPosZ(pkt.method_11780());
         }
      }

      if (this.blocking && this.shouldDelay(p)) {
         synchronized (this.heldPackets) {
            this.heldPackets.add(p);
         }
         event.setCancelled(true);
      }
   }

   private boolean shouldDelay(class_2596<?> p) {
      if (p instanceof class_2761) return true;
      if (p instanceof class_2734) return true;
      if (p instanceof class_2664) return this.delayVelocity.getValue();
      if (p instanceof class_2670) return this.delayVelocity.getValue();
      if (p instanceof class_2684 || p instanceof class_2724) return true;
      return false;
   }

   private void release() {
      if (this.heldPackets.isEmpty()) return;
      synchronized (this.heldPackets) {
         for (class_2596<?> p : this.heldPackets) {
            ((class_2596<net.minecraft.class_4374>) p).method_11054(this.mc.method_1562());
         }
         this.heldPackets.clear();
      }
      this.blocking = false;
      this.blockStartTime = -1;
   }

   private class_1309 findTarget() {
      return this.mc.field_1687.method_18112().stream()
         .filter(e -> e instanceof class_1309 && e != this.mc.field_1724)
         .map(e -> (class_1309) e)
         .filter(e -> !e.method_29504() && e.method_6032() > 0)
         .min(Comparator.comparingDouble(e -> (double)this.mc.field_1724.method_5739(e)))
         .orElse(null);
   }

   @Override
   protected void onEnable() {
      this.blocking = false;
      this.blockStartTime = -1;
      this.heldPackets.clear();
      super.onEnable();
   }
}

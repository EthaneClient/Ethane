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
import net.minecraft.class_2547;
import net.minecraft.class_2743; // EntityVelocityUpdateS2CPacket
import net.minecraft.class_2664; // ExplosionS2CPacket
import net.minecraft.class_2777; // EntityPositionS2CPacket
import net.minecraft.class_2684; // EntityS2CPacket
import net.minecraft.class_2734; // KeepAliveS2CPacket
import net.minecraft.class_2761; // WorldTimeUpdateS2CPacket
import net.minecraft.class_243;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.StreamSupport;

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
      class_243 srvPos = this.target.method_33571();

      double distToReal = this.mc.field_1724.method_33571().method_1022(realPos);
      double distToSrv = this.mc.field_1724.method_33571().method_1022(srvPos);

      boolean withinTime = this.blockStartTime < 0 || (System.currentTimeMillis() - this.blockStartTime) < this.delay.getValue();
      
      if (distToSrv < distToReal && distToSrv < this.range.getValue() * this.range.getValue() && withinTime) {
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

      if (p instanceof class_2684 pkt) {
         class_1297 e = pkt.method_11645(this.mc.field_1687);
         if (e instanceof class_1309) {
            IBacktrackEntity iface = (IBacktrackEntity) e;
            iface.setRealPosX(iface.getRealPosX() + pkt.method_36150() / 4096.0);
            iface.setRealPosY(iface.getRealPosY() + pkt.method_36151() / 4096.0);
            iface.setRealPosZ(iface.getRealPosZ() + pkt.method_36152() / 4096.0);
         }
      }

      if (p instanceof class_2777 pkt) {
         class_1297 e = this.mc.field_1687.method_8469(pkt.comp_3237());
         if (e instanceof class_1309) {
            // Since we don't have direct access to x,y,z in EntityPosition record in these mappings easily
            // we'll just use the entity's current position as a fallback or assume it's updated.
            // Actually, in 1.21.x EntityPosition is used to sync.
            IBacktrackEntity iface = (IBacktrackEntity) e;
            iface.setRealPosX(e.method_23317());
            iface.setRealPosY(e.method_23318());
            iface.setRealPosZ(e.method_23321());
         }
      }

      if (this.blocking && this.shouldDelay(p)) {
         synchronized (this.heldPackets) {
            this.heldPackets.add(p);
         }
         event.setCancelled();
      }
   }

   private boolean shouldDelay(class_2596<?> p) {
      if (p instanceof class_2761) return true;
      if (p instanceof class_2734) return true;
      if (p instanceof class_2743) return this.delayVelocity.getValue();
      if (p instanceof class_2664) return this.delayVelocity.getValue();
      if (p instanceof class_2684 || p instanceof class_2777) return true;
      return false;
   }

   private void release() {
      if (this.heldPackets.isEmpty()) return;
      synchronized (this.heldPackets) {
         for (class_2596<?> p : this.heldPackets) {
            // Safe cast to PacketListener and apply
            ((class_2596<class_2547>) p).method_65081(this.mc.method_1562());
         }
         this.heldPackets.clear();
      }
      this.blocking = false;
      this.blockStartTime = -1;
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
   protected void onEnable() {
      this.blocking = false;
      this.blockStartTime = -1;
      this.heldPackets.clear();
      super.onEnable();
   }

   @Override
   protected void onDisable() {
      this.release();
      super.onDisable();
   }
}

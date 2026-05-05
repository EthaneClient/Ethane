package dev.ethane.feature.module.defined.other.disabler.modes;

import java.util.concurrent.ConcurrentLinkedQueue;
import dev.ethane.event.defined.game.GameSwitchWorldEvent;
import dev.ethane.event.defined.network.SendPacketEvent;
import dev.ethane.event.defined.player.PlayerMovementTickEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.helper.impl.notification.Notification;
import dev.ethane.feature.helper.impl.notification.NotificationHelper;
import dev.ethane.feature.module.defined.other.disabler.DisablerModule;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.BooleanProperty;
import dev.ethane.feature.module.property.impl.EnumProperty;
import dev.ethane.feature.module.property.impl.mode.ModuleMode;
import dev.ethane.mixin.accessor.ServerboundPlayerMovePacketAccessor;
import dev.ethane.utils.math.MovementUtil;
import dev.ethane.utils.misc.ChatUtil;
import net.minecraft.class_10185;
import net.minecraft.class_2596;
import net.minecraft.class_2828;
import net.minecraft.class_2851;
import net.minecraft.class_6374;
import net.minecraft.class_2828.class_5911;

public class CubeCraftDisabler extends ModuleMode<DisablerModule> {
   public Property<CubeCraftDisabler.Type> typeProperty = new EnumProperty<>("Type", this, CubeCraftDisabler.Type.A);
   private final Property<Boolean> spoofProperty = new BooleanProperty("Spoof ground", this, true);
   private int aTick;
   private int delayInterval;
   private boolean notified;
   private boolean notified2;
   private long startTime;
   private final ConcurrentLinkedQueue<class_2596<?>> queuedPackets = new ConcurrentLinkedQueue<>();

   public CubeCraftDisabler(DisablerModule module) {
      super(module);
   }

   @Override
   public void onEnable() {
      this.aTick = 0;
      this.startTime = 0L;
      this.delayInterval = 5000;
      super.onEnable();
   }

   @Subscribe
   private void onWorldSwitch(GameSwitchWorldEvent e) {
      this.aTick = 0;
      this.notified = this.notified2 = false;
      this.queuedPackets.clear();
   }

   @Subscribe
   private void onMotionTick(PlayerMovementTickEvent e) {
      if (this.startTime == 0L) {
         this.startTime = System.currentTimeMillis();
      }

      if (System.currentTimeMillis() - this.startTime >= this.delayInterval) {
         ChatUtil.sendMessage("released " + this.queuedPackets.size());

         while (!this.queuedPackets.isEmpty()) {
            class_2596<?> packet = this.queuedPackets.poll();
            if (packet != null) {
               this.mc.method_1562().method_48296().method_10752(packet, null);
            }
         }

         this.queuedPackets.clear();
         this.startTime = 0L;
      }
   }

   @Subscribe
   private void onSendPacket(SendPacketEvent event) {
      if (this.mc.field_1724 != null) {
         if (event.getPacket() instanceof class_2828 packet && this.spoofProperty.getValue()) {
            ((ServerboundPlayerMovePacketAccessor)packet).setY(packet.method_12268(0.0) - packet.method_12268(0.0) % 0.015625);
            ((ServerboundPlayerMovePacketAccessor)packet).setGround(true);
         }

         switch ((CubeCraftDisabler.Type)this.typeProperty.getValue()) {
            case A:
               if (this.mc.field_1724.field_6012 <= 20) {
                  if (!this.notified) {
                     NotificationHelper.getInstance().queue(new Notification("Disabler", "Please wait, disabling.", 5000L));
                     this.notified = true;
                  }

                  return;
               }

               if (this.aTick == 1) {
                  this.aTick++;
               }

               if (this.aTick >= 3) {
                  if (event.getPacket() instanceof class_2851) {
                     event.setCancelled();
                     this.mc.method_1562().method_48296().method_10752(new class_2851(new class_10185(false, false, false, false, false, false, false)), null);
                  }

                  if ((this.aTick >= 328 || this.aTick <= 5) && event.getPacket() instanceof class_2828) {
                     event.setCancelled();
                  } else if (this.aTick % 55 == 0 && event.getPacket() instanceof class_2828) {
                     event.setCancelled();
                     this.mc.method_1562().method_48296().method_10752(new class_5911(true, this.mc.field_1724.field_5976), null);
                     if (!this.notified2) {
                        NotificationHelper.getInstance().queue(new Notification("Disabler", "Finished!", 3000L));
                        this.notified2 = true;
                     }
                  }
               }

               if (event.getPacket() instanceof class_2828
                  && Math.sqrt(this.mc.field_1724.method_5649(this.mc.field_1724.field_6038, this.mc.field_1724.field_5971, this.mc.field_1724.field_5989))
                     <= 8.0 - MovementUtil.speed() - 0.15
                  && this.mc.field_1724.field_6012 % 2 != 0) {
                  event.setCancelled();
               }

               if (event.getPacket() instanceof class_6374 pongPacket) {
                  int id = pongPacket.method_36960();
                  if (id >= 0 || this.aTick < 3 && this.aTick != 0) {
                     if (id != 0) {
                        event.setCancelled();
                        if (this.aTick >= 330 || this.aTick == 2) {
                           this.mc.method_1562().method_48296().method_10752(new class_6374(id + 3), null);
                           this.aTick = 3;
                        }
                     }
                  } else {
                     this.aTick++;
                     this.mc.method_1562().method_48296().method_10752(new class_6374(id + 1), null);
                  }
               }
               break;
            case B:
               if (event.getPacket() instanceof class_6374 packet) {
                  if (this.startTime > 0L && packet.method_36960() > 0 && this.mc.field_1724.field_6012 % 2 == 0) {
                     return;
                  }

                  if (this.mc.field_1724.field_6012 >= 20 && this.mc.field_1724.field_6012 % 100 == 0) {
                     this.mc.method_1562().method_48296().method_10752(new class_6374(packet.method_36960() + 1), null);
                     ChatUtil.sendMessage("sent forward");
                  }
               }

               if (event.getPacket() instanceof class_2828
                  && Math.sqrt(this.mc.field_1724.method_5649(this.mc.field_1724.field_6038, this.mc.field_1724.field_5971, this.mc.field_1724.field_5989))
                     <= 8.0 - MovementUtil.speed() - 0.15
                  && this.mc.field_1724.field_6012 % 2 != 0
                  && this.mc.field_1724.field_6017 > 1.0) {
                  ChatUtil.sendMessage(String.valueOf(8.0 - MovementUtil.speed() - 0.15));
                  event.setCancelled();
               }
         }
      }
   }

   @Override
   public Enum<?> getValue() {
      return DisablerModule.Mode.CUBE$CRAFT;
   }

   public static enum Type {
      A,
      B;
   }
}

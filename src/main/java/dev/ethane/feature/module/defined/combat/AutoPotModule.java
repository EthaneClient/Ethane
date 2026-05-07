package dev.ethane.feature.module.defined.combat;

import dev.ethane.event.defined.game.PreGameTickEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.helper.impl.player.rotation.RotationHelper;
import dev.ethane.feature.helper.impl.player.rotation.model.impl.LinearRotationModel;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.NumberProperty;
import net.minecraft.class_1268;
import net.minecraft.class_1799;
import net.minecraft.class_241;
import net.minecraft.class_2868; // UpdateSelectedSlotC2SPacket
import net.minecraft.class_1828; // SplashPotionItem

public class AutoPotModule extends Module {
   private final Property<Double> throwDelay = new NumberProperty("Throw Delay", 15.0, 0.0, 20.0, 1.0);
   private final Property<Double> healthThreshold = new NumberProperty("Health Threshold", 10.0, 1.0, 20.0, 0.5);
   private int tickDelayCounter = 0;
   private int stage = 0;
   private int prevSlot = -1;
   private float originalPitch = 0.0F;

   public AutoPotModule() {
      super("AutoPot", "Tis but a scratch!", ModuleCategory.COMBAT);
      this.addProperties(new Property[]{this.throwDelay, this.healthThreshold});
   }

   @Subscribe
   private void onTick(PreGameTickEvent event) {
      if (this.mc.field_1724 == null || this.mc.field_1687 == null) return;

      if (this.mc.field_1755 != null) {
         this.tickDelayCounter = 0;
         return;
      }

      if (this.tickDelayCounter > 0) {
         this.tickDelayCounter--;
         return;
      }

      switch(this.stage) {
         case 0:
            int targetSlot = this.findPotion();
            if (targetSlot != -1) {
               this.originalPitch = this.mc.field_1724.method_36455(); // getPitch
               this.prevSlot = this.mc.field_1724.method_31548().method_67532(); // inventory.selectedSlot
               this.mc.field_1724.method_31548().method_61496(targetSlot);
               this.mc.method_1562().method_48296().method_10743(new class_2868(targetSlot));
               this.stage = 1;
            }
            break;
         case 1:
            RotationHelper.getHandler().rotate(new class_241(this.mc.field_1724.method_36454(), 90.0F), new LinearRotationModel());
            if (Math.abs(this.mc.field_1724.method_36455() - 90.0F) < 1.0F) {
               this.stage = 2;
            }
            break;
         case 2:
            this.mc.field_1761.method_2919(this.mc.field_1724, class_1268.field_5808); // interactItem
            this.stage = 3;
            break;
         case 3:
            RotationHelper.getHandler().rotate(new class_241(this.mc.field_1724.method_36454(), this.originalPitch), new LinearRotationModel());
            if (Math.abs(this.mc.field_1724.method_36455() - this.originalPitch) < 1.0F) {
               this.mc.field_1724.method_31548().method_61496(this.prevSlot);
               this.mc.method_1562().method_48296().method_10743(new class_2868(this.prevSlot));
               this.resetState();
               this.tickDelayCounter = this.throwDelay.getValue().intValue();
            }
            break;
      }
   }

   private int findPotion() {
      for(int i = 0; i < 9; ++i) {
         class_1799 stack = this.mc.field_1724.method_31548().method_5438(i);
         if (!stack.method_7960() && stack.method_7909() instanceof class_1828) { // SplashPotionItem
            if ((double)this.mc.field_1724.method_6032() < this.healthThreshold.getValue()) {
               return i;
            }
         }
      }

      return -1;
   }

   private void resetState() {
      this.stage = 0;
      this.prevSlot = -1;
      this.originalPitch = 0.0F;
   }

   @Override
   protected void onEnable() {
      this.resetState();
      this.tickDelayCounter = 0;
      super.onEnable();
   }
}

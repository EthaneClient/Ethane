package dev.ethane.feature.module.defined.combat;

import dev.ethane.event.defined.game.PreGameTickEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.BooleanProperty;
import dev.ethane.feature.module.property.impl.NumberProperty;
import net.minecraft.class_1268;
import net.minecraft.class_1799;
import net.minecraft.class_2868;
import net.minecraft.class_7923; // Registries


public class AutoSoupModule extends Module {
   private final Property<Double> health = new NumberProperty("Health", 13.0, 1.0, 20.0, 1.0);
   private final Property<Boolean> dropBowl = new BooleanProperty("Drop Bowl", true);
   private int previousSlot = -1;
   private boolean clicked = false;

   public AutoSoupModule() {
      super("AutoSoup", "Ravioli ravioli give me the formuroli", ModuleCategory.COMBAT);
      this.addProperties(new Property[]{this.health, this.dropBowl});
   }

   @Subscribe
   private void onTick(PreGameTickEvent event) {
      if (this.mc.field_1724 == null || this.mc.field_1687 == null) return;

      if (this.mc.field_1755 == null) {
         if (this.clicked) {
            if (this.dropBowl.getValue()) {
               String itemId = class_7923.field_41178.method_10221(this.mc.field_1724.method_6047().method_7909()).toString();
               if (itemId.equals("minecraft:bowl")) {
                  this.mc.field_1724.method_7290(true);
               }
            }

            if (this.previousSlot != -1) {
               this.mc.field_1724.method_31548().method_61496(this.previousSlot);
               this.mc.method_1562().method_48296().method_10743(new class_2868(this.previousSlot));
               this.previousSlot = -1;
            }

            this.clicked = false;
         }

         int slot = this.getSoup();
         if (slot != -1 && (double)this.mc.field_1724.method_6032() <= this.health.getValue() && !this.clicked) {
            if (this.mc.field_1724.method_31548().method_67532() == slot) {
               this.mc.field_1761.method_2919(this.mc.field_1724, class_1268.field_5808);
               this.clicked = true;
            } else {
               if (this.previousSlot == -1) {
                  this.previousSlot = this.mc.field_1724.method_31548().method_67532();
               }

               this.mc.field_1724.method_31548().method_61496(slot);
               this.mc.method_1562().method_48296().method_10743(new class_2868(slot));
            }
         }
      }
   }

   private int getSoup() {
      for(int i = 0; i < 9; ++i) {
         class_1799 stack = this.mc.field_1724.method_31548().method_5438(i);
         if (!stack.method_7960()) {
            String itemId = class_7923.field_41178.method_10221(stack.method_7909()).toString();
            if (itemId.equals("minecraft:mushroom_stew") || itemId.equals("minecraft:suspicious_stew") || itemId.equals("minecraft:rabbit_stew")) {
               return i;
            }
         }
      }

      return -1;
   }

   @Override
   protected void onEnable() {
      this.previousSlot = -1;
      this.clicked = false;
      super.onEnable();
   }
}

package dev.ethane.feature.module.defined.player;

import dev.ethane.event.defined.game.PreGameTickEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.NumberProperty;
import dev.ethane.feature.module.property.impl.mode.ModeProperty;
import net.minecraft.class_2338;
import net.minecraft.class_2828;

public class AntiVoidModule extends Module {
   private final ModeProperty<Mode> mode = new ModeProperty<>("Mode", this, Mode.PACKET);
   private final Property<Double> distance = new NumberProperty("Distance", 5.0, 1.0, 20.0, 1.0);

   public AntiVoidModule() {
      super("AntiVoid", "I want to live!", ModuleCategory.PLAYER);
      this.addProperties(new Property[]{this.mode, this.distance});
   }

   @Subscribe
   private void onTick(PreGameTickEvent event) {
      if (this.mc.field_1724 == null || this.mc.field_1687 == null) return;

      if (this.mc.field_1724.field_6017 > this.distance.getValue() && !this.isBlockUnder()) {
         switch (this.mode.getValue()) {
            case PACKET:
               this.mc.method_1562().method_48296().method_10743(new class_2828.class_2829(this.mc.field_1724.method_23317(), this.mc.field_1724.method_23318(), this.mc.field_1724.method_23321(), true));
               break;
            case POSITION:
               this.mc.field_1724.method_5859(this.mc.field_1724.method_23317(), this.mc.field_1724.method_23318() + this.mc.field_1724.field_6017, this.mc.field_1724.method_23321());
               this.mc.field_1724.field_6017 = 0;
               break;
         }
      }
   }

   private boolean isBlockUnder() {
      for (int i = 1; i <= this.distance.getValue() + 2; i++) {
         class_2338 pos = this.mc.field_1724.method_24515().method_10069(0, -i, 0);
         if (!this.mc.field_1687.method_8320(pos).method_26215()) { // isAir
            return true;
         }
      }
      return false;
   }

   public static enum Mode {
      PACKET, POSITION;
   }
}

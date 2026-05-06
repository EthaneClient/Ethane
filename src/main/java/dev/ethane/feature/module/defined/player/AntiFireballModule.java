package dev.ethane.feature.module.defined.player;

import dev.ethane.event.defined.game.PreGameTickEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.NumberProperty;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1668;

public class AntiFireballModule extends Module {
   private final Property<Double> range = new NumberProperty("Range", 5.0, 1.0, 10.0, 0.5);

   public AntiFireballModule() {
      super("Anti Fireball", "Automatically hits back fireballs.", ModuleCategory.PLAYER);
      this.addProperties(new Property[]{this.range});
   }

   @Subscribe
   private void onTick(PreGameTickEvent event) {
      if (this.mc.field_1724 == null || this.mc.field_1687 == null) return;

      for (class_1297 entity : this.mc.field_1687.method_18112()) { // getEntities
         if (entity instanceof class_1668) { // ExplosiveProjectileEntity
            if (this.mc.field_1724.method_5739(entity) <= this.range.getValue()) {
               this.mc.field_1761.method_2918(this.mc.field_1724, entity); // attackEntity
               this.mc.field_1724.method_6104(class_1268.field_5808); // swingHand
            }
         }
      }
   }
}

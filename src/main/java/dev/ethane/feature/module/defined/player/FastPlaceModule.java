package dev.ethane.feature.module.defined.player;

import dev.ethane.event.defined.game.PreGameTickEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.NumberProperty;
import net.minecraft.class_1747;
import dev.ethane.mixin.accessor.MinecraftClientAccessor;

public class FastPlaceModule extends Module {
   private final Property<Double> delay = new NumberProperty("Delay", 0.0, 0.0, 4.0, 1.0);

   public FastPlaceModule() {
      super("Fast Place", "Removes the delay between placing blocks.", ModuleCategory.PLAYER);
      this.addProperties(new Property[]{this.delay});
   }

   @Subscribe
   private void onTick(PreGameTickEvent event) {
      if (this.mc.field_1724 != null) {
         if (this.mc.field_1724.method_31548().method_7391().method_7909() instanceof class_1747) { // getActiveItem().getItem()
            if (((MinecraftClientAccessor) this.mc).getItemUseCooldown() > this.delay.getValue().intValue()) { // itemUseCooldown
               ((MinecraftClientAccessor) this.mc).setItemUseCooldown(this.delay.getValue().intValue());
            }
         }
      }
   }
}

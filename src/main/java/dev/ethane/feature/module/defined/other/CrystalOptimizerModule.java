package dev.ethane.feature.module.defined.other;

import dev.ethane.event.defined.network.SendPacketEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.utils.misc.crystal.InteractHandler;
import net.minecraft.class_2824;
import net.minecraft.class_310;

public class CrystalOptimizerModule extends Module {
   private InteractHandler cachedHandler;

   public CrystalOptimizerModule() {
      super("Crystal Optimizer", "Optimizes the handling of using end crystals.", ModuleCategory.OTHER);
   }

   @Subscribe
   private void onPacket(SendPacketEvent event) {
      if (event.getPacket() instanceof class_2824 interactPacket) {
         if (this.cachedHandler == null) {
            this.cachedHandler = new InteractHandler(class_310.method_1551());
         }

         interactPacket.method_34209(this.cachedHandler);
      }
   }
}

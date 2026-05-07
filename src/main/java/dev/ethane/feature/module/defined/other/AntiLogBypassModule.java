package dev.ethane.feature.module.defined.other;

import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.mixin.accessor.ClientConnectionAccessor;

public class AntiLogBypassModule extends Module {
   public AntiLogBypassModule() {
      super("Anti Log Bypass", "Prevents the server from timing you out quickly during lag.", ModuleCategory.OTHER);
   }

   @Override
   protected void onEnable() {
      if (this.mc.method_1562() != null && this.mc.method_1562().method_48296() != null) {
          ((ClientConnectionAccessor) this.mc.method_1562().method_48296()).getChannel().config().setConnectTimeoutMillis(0);
      }
   }
}

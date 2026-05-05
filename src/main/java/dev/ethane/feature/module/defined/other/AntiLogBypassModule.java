package dev.ethane.feature.module.defined.other;

import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;

public class AntiLogBypassModule extends Module {
   public AntiLogBypassModule() {
      super("Anti Log Bypass", "A", ModuleCategory.OTHER);
   }

   @Override
   protected void onEnable() {
      this.mc.method_1562().method_48296().field_11651.config().setConnectTimeoutMillis(0);
   }
}

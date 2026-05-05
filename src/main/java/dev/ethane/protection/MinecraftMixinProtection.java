package dev.ethane.protection;

import dev.ethane.Ethane;

public class MinecraftMixinProtection {
   public static void init() {
      Ethane.setInstance();
      Ethane.getInstance().runInitializations();
   }

   public static void shutdown() {
      Ethane.getInstance().shutdown();
   }
}

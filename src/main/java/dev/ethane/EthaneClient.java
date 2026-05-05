package dev.ethane;

import net.fabricmc.api.ClientModInitializer;

public final class EthaneClient implements ClientModInitializer {
   @Override
   public void onInitializeClient() {
      // Ensure a non-null singleton early. Actual heavy initialization is delayed until resources are ready.
      if (Ethane.getInstance() == null) {
         Ethane.setInstance();
      }
   }
}

package dev.ethane.mixin.client;

import dev.ethane.event.EventDispatcher;
import dev.ethane.event.defined.game.GameSwitchWorldEvent;
import dev.ethane.event.defined.game.PreGameTickEvent;
import dev.ethane.Ethane;
import dev.ethane.ui.EthaneTitleScreen;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_2960;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_310.class})
public abstract class MinecraftMixin {
   @Unique
   private static boolean ethaneInitialized = false;

   @Unique
   private static boolean ethaneInitFailed = false;

   @Inject(
      method = {"method_1574"},
      at = {@At("HEAD")}
   )
   private void tickHead(CallbackInfo ci) {
      if (!ethaneInitialized && !ethaneInitFailed) {
         // Avoid initializing before mod resources are actually visible to the resource manager.
         // If we initialize too early, font loading fails and this method re-runs every tick, eventually OOMing.
         if (!resourcesReady()) {
            return;
         }

         try {
            if (Ethane.getInstance() == null) {
               Ethane.setInstance();
            }
            Ethane.getInstance().runInitializations();
            ethaneInitialized = true;
         } catch (Throwable t) {
            t.printStackTrace();
            ethaneInitFailed = true;
         }
      }

      EventDispatcher.dispatch(new PreGameTickEvent());

      // Custom title screen overlay (visual-only feature).
      // We avoid hardcoding the TitleScreen class id by matching on runtime class name.
      try {
         class_310 client = class_310.method_1551();
         if (client != null && client.field_1755 != null) {
            if (!(client.field_1755 instanceof EthaneTitleScreen)) {
               String n = client.field_1755.getClass().getName();
               if (n != null && n.contains("TitleScreen")) {
                  client.method_1507(new EthaneTitleScreen(client.field_1755));
               }
            }
         }
      } catch (Throwable ignored) {
      }
   }

   @Inject(
      method = {"method_1481"},
      at = {@At("HEAD")}
   )
   private void setLevel(class_638 clientLevel, CallbackInfo ci) {
      EventDispatcher.dispatch(new GameSwitchWorldEvent());
   }

   @Unique
   private static boolean resourcesReady() {
      // We prefer waiting for our resources, but we also need a reliable readiness signal.
      // Some loaders/log setups may make mod resources appear later than vanilla ones.
      try {
         var client = class_310.method_1551();
         if (client == null) {
            return false;
         }
         var manager = client.method_1478();
         if (manager == null) {
            return false;
         }

         // If either namespace exists, we can proceed (we ship both to be safe).
         if (manager.method_14486(class_2960.method_60655("dv4d-client", "fonts/product_sans_bold.json")).isPresent()
            || manager.method_14486(class_2960.method_60655("ethane", "fonts/product_sans_bold.json")).isPresent()) {
            return true;
         }

         // Fallback: if vanilla resources are visible, we assume reload completed enough to safely init once.
         return manager.method_14486(class_2960.method_60654("minecraft:lang/en_us.json")).isPresent();
      } catch (Throwable t) {
         // Resource manager can be in a transient state early during startup/reload.
         // Returning false here prevents a permanent init-disable via ethaneInitFailed.
         return false;
      }
   }
}

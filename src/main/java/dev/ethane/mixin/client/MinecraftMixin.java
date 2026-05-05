package dev.ethane.mixin.client;

import dev.ethane.event.EventDispatcher;
import dev.ethane.event.defined.game.GameSwitchWorldEvent;
import dev.ethane.event.defined.game.PreGameTickEvent;
import dev.ethane.Ethane;
import net.minecraft.class_310;
import net.minecraft.class_638;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_310.class})
public abstract class MinecraftMixin {
   @Unique
   private static boolean ethaneInitialized = false;

   @Inject(
      method = {"method_1574"},
      at = {@At("HEAD")}
   )
   private void tickHead(CallbackInfo ci) {
      if (!ethaneInitialized) {
         try {
            Ethane.setInstance();
            Ethane.getInstance().runInitializations();
            ethaneInitialized = true;
         } catch (Throwable ignored) {
         }
      }

      EventDispatcher.dispatch(new PreGameTickEvent());
   }

   @Inject(
      method = {"method_1481"},
      at = {@At("HEAD")}
   )
   private void setLevel(class_638 clientLevel, CallbackInfo ci) {
      EventDispatcher.dispatch(new GameSwitchWorldEvent());
   }
}

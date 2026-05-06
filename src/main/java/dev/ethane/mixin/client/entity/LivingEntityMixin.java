package dev.ethane.mixin.client.entity;

import dev.ethane.Ethane;
import dev.ethane.event.EventDispatcher;
import dev.ethane.event.defined.player.PlayerJumpEvent;
import dev.ethane.feature.helper.impl.player.rotation.RotationHelper;
import dev.ethane.feature.module.defined.movement.MovementFixModule;
import dev.ethane.feature.module.defined.movement.NoJumpDelayModule;
import net.minecraft.class_1309;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_1309.class})
public abstract class LivingEntityMixin {
   @Shadow
   private int field_6234;
   @Redirect(
      method = {"method_6043"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_1309;method_36454()F"
      )
   )
   private float redirectYaw(class_1309 instance) {
      if (instance instanceof class_746) {
         return Ethane.getInstance().getModuleRepository().getModule(MovementFixModule.class).isEnabled()
            ? instance.method_36454()
            : RotationHelper.getClientHandler().getYawOr(instance.method_36454());
      } else {
         return instance.method_36454();
      }
   }

   @Inject(
      method = {"method_6043"},
      at = {@At("HEAD")}
   )
   private void jumpFromGround(CallbackInfo callbackInfo) {
      EventDispatcher.dispatch(new PlayerJumpEvent());
      if ((Object)this instanceof class_746) {
         NoJumpDelayModule noJumpDelay = Ethane.getInstance().getModuleRepository().getModule(NoJumpDelayModule.class);
         if (noJumpDelay.isEnabled()) {
            this.field_6234 = noJumpDelay.getDelay();
         }
      }
   }
}

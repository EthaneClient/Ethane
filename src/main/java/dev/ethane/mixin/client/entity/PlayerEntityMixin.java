package dev.ethane.mixin.client.entity;

import dev.ethane.Ethane;
import dev.ethane.feature.module.defined.movement.KeepSprintModule;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(class_1657.class)
public abstract class PlayerEntityMixin {
   @Redirect(
      method = "method_7324",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_1657;method_5762(Lnet/minecraft/class_243;)V"
      )
   )
   private void redirectAttackVelocity(class_1657 instance, class_243 velocity) {
      if (instance == class_310.method_1551().field_1724) {
         KeepSprintModule keepSprint = Ethane.getInstance().getModuleRepository().getModule(KeepSprintModule.class);
         if (keepSprint.shouldKeepMotion()) {
            return;
         }
      }
      instance.method_5762(velocity);
   }

   @Redirect(
      method = "method_7324",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_1657;method_5728(Z)V"
      )
   )
   private void redirectAttackSprinting(class_1657 instance, boolean sprinting) {
      if (instance == class_310.method_1551().field_1724) {
         KeepSprintModule keepSprint = Ethane.getInstance().getModuleRepository().getModule(KeepSprintModule.class);
         if (keepSprint.shouldKeepSprint()) {
            return;
         }
      }
      instance.method_5728(sprinting);
   }
}

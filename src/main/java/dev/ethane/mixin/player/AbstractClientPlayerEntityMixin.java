package dev.ethane.mixin.player;

import dev.ethane.Ethane;
import dev.ethane.feature.module.defined.render.NoFOVModule;
import net.minecraft.class_742;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_742.class)
public class AbstractClientPlayerEntityMixin {

    @Inject(method = "method_3118", at = @At("HEAD"), cancellable = true)
    private void onGetFovMultiplier(CallbackInfoReturnable<Float> cir) {
        if (Ethane.getInstance().getModuleRepository().getModule(NoFOVModule.class).isEnabled()) {
            cir.setReturnValue(1.0f);
        }
    }
}

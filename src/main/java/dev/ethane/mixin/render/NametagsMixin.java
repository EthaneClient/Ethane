package dev.ethane.mixin.render;

import dev.ethane.Ethane;
import net.minecraft.class_1297;
import net.minecraft.class_897;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_897.class)
public class NametagsMixin {

    @Inject(method = "hasLabel", at = @At("HEAD"), cancellable = true)
    private void onHasLabel(class_1297 entity, CallbackInfoReturnable<Boolean> cir) {
        // Intentionally no-op: `NametagsModule` is excluded from this build
        // to keep the client starting without compile errors.
    }
}

package dev.dv4dclient.mixin.misc;

import net.minecraft.client.util.NarratorManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NarratorManager.class)
public final class NarratorManagerMixin {
    @Inject(method = "isActive", at = @At("HEAD"), cancellable = true)
    private void isActive(final CallbackInfoReturnable<Boolean> callback) {
        callback.setReturnValue(false);
    }

    @Inject(method = {"narrate(Lnet/minecraft/text/Text;)V", "narrate(Lnet/minecraft/text/Text;)V", "narrate(Lnet/minecraft/text/Text;)V", "narrateChatMessage"}, at = @At("HEAD"), cancellable = true)
    private void narrate(final CallbackInfo callback) {
        callback.cancel();
    }
}

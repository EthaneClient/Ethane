package dev.dv4dclient.mixin.keyboard;

import dev.dv4dclient.event.EventCaller;
import dev.dv4dclient.event.impl.press.KeyPressEvent;
import lombok.NoArgsConstructor;
import net.minecraft.client.Keyboard;
import net.minecraft.client.input.KeyInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@NoArgsConstructor
@Mixin(Keyboard.class)
public final class KeyboardMixin {
    @Inject(method = "onKey", at = @At("HEAD"))
    public void onKey(long window, int action, KeyInput input, CallbackInfo ci) {
        if (action == 1) {
            if (input.key() == -1) {
                return;
            }

            EventCaller.call(new KeyPressEvent(input.key()));
        }
    }
}

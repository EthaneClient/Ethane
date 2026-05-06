package dev.ethane.mixin.render;

import dev.ethane.Ethane;
import dev.ethane.feature.module.defined.render.ChatFixerModule;
import net.minecraft.class_338;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_338.class)
public class ChatFixerMixin {

    @Inject(method = "method_1808", at = @At("HEAD"), cancellable = true)
    private void onClear(boolean clearHistory, CallbackInfo ci) {
        ChatFixerModule module = Ethane.getInstance().getModuleRepository().getModule(ChatFixerModule.class);
        if (module != null && module.isEnabled() && module.noClear.getValue()) {
            ci.cancel();
        }
    }

    @ModifyConstant(method = "method_1812", constant = @Constant(intValue = 100))
    private int modifyMaxHistory(int original) {
        ChatFixerModule module = Ethane.getInstance().getModuleRepository().getModule(ChatFixerModule.class);
        if (module != null && module.isEnabled()) {
            if (module.limitedChat.getValue()) {
                return module.chatHistoryLength.getValue().intValue();
            } else {
                return Integer.MAX_VALUE;
            }
        }
        return original;
    }
}

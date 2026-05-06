package dev.ethane.mixin.render;

import dev.ethane.Ethane;
import dev.ethane.feature.module.defined.render.ScoreboardModule;
import net.minecraft.class_329;
import net.minecraft.class_332;
import net.minecraft.class_266;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_329.class)
public class InGameHudMixin {

    @Inject(method = "renderScoreboardSidebar", at = @At("HEAD"), cancellable = true)
    private void onRenderScoreboardSidebar(class_332 graphics, class_266 objective, CallbackInfo ci) {
        ScoreboardModule module = Ethane.getInstance().getModuleRepository().getModule(ScoreboardModule.class);
        if (module != null && module.isEnabled() && module.hide.getValue()) {
            ci.cancel();
        }
    }
}

package dev.ethane.mixin.render;

import dev.ethane.Ethane;
import dev.ethane.feature.module.defined.render.NoRenderModule;
import net.minecraft.class_1297;
import net.minecraft.class_1291;
import net.minecraft.class_1293;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1297.class)
public class NoRenderMixin {

    @Inject(method = "isInvisible", at = @At("HEAD"), cancellable = true)
    private void onIsInvisible(CallbackInfoReturnable<Boolean> cir) {
        NoRenderModule module = Ethane.getInstance().getModuleRepository().getModule(NoRenderModule.class);
        if (module != null && module.isEnabled() && module.invisibles.getValue()) {
            cir.setReturnValue(false);
        }
    }
}

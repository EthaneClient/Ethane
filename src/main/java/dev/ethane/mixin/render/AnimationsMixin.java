package dev.ethane.mixin.render;

import dev.ethane.Ethane;
import dev.ethane.feature.module.defined.render.AnimationsModule;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_759;
import net.minecraft.class_1799;
import net.minecraft.class_1268;
import net.minecraft.class_1309;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_759.class)
public class AnimationsMixin {

    @Inject(method = "method_3233", at = @At("HEAD"))
    private void onRenderItem(class_1309 entity, float tickDelta, float pitch, class_1268 hand, float swingProgress, class_1799 item, float equipProgress, class_4587 matrices, class_4597 vertexConsumers, int light, CallbackInfo ci) {
        AnimationsModule module = Ethane.getInstance().getModuleRepository().getModule(AnimationsModule.class);
        if (module != null && module.isEnabled()) {
            matrices.method_22904(module.xOffset.getValue(), module.yOffset.getValue(), module.zOffset.getValue());
            matrices.method_22905(module.xScale.getValue().floatValue(), module.yScale.getValue().floatValue(), module.zScale.getValue().floatValue());
        }
    }
}

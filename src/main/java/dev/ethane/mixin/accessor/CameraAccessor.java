package dev.ethane.mixin.accessor;

import net.minecraft.class_4184;
import net.minecraft.class_243;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(class_4184.class)
public interface CameraAccessor {
    @Accessor("field_18712")
    class_243 getPos();
}

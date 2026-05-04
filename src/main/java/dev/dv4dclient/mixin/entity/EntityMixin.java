package dev.dv4dclient.mixin.entity;

import dev.dv4dclient.accessors.freelook.CameraOverriddenEntity;
import dev.dv4dclient.client.Client;
import dev.dv4dclient.client.module.impl.visual.FreeLookModule;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class EntityMixin implements CameraOverriddenEntity {
    private @Unique float cameraPitch, cameraYaw;

    @Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
    private void changeLookDirection(double cursorDeltaX, double cursorDeltaY, CallbackInfo ci) {
        // noinspection ConstantValue
        if (Client.getInstance().getModuleRepository().getModule(FreeLookModule.class).isEnabled() && (Object) this instanceof ClientPlayerEntity) {
            final double pitchDelta = (cursorDeltaY * 0.15), yawDelta = (cursorDeltaX * 0.15);

            this.cameraPitch = MathHelper.clamp(this.cameraPitch + (float) pitchDelta, -90.0f, 90.0f);
            this.cameraYaw += (float) yawDelta;

            ci.cancel();
        }
    }

    @Override
    public float freelook$getCameraPitch() {
        return cameraPitch;
    }

    @Override
    public float freelook$getCameraYaw() {
        return cameraYaw;
    }

    @Override
    public void freelook$setCameraPitch(float pitch) {
        this.cameraPitch = pitch;
    }

    @Override
    public void freelook$setCameraYaw(float yaw) {
        this.cameraYaw = yaw;
    }
}

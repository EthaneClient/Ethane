package dev.dv4dclient.mixin.misc;

import dev.dv4dclient.accessors.freelook.CameraOverriddenEntity;
import dev.dv4dclient.client.Client;
import dev.dv4dclient.client.module.impl.visual.AnimationsModule;
import dev.dv4dclient.client.module.impl.visual.FreeLookModule;
import dev.dv4dclient.utility.interfaces.IMinecraft;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.world.BlockView;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin implements IMinecraft {
    @Shadow
    public abstract Entity getFocusedEntity();

    @Shadow
    private float cameraY;

    @Shadow
    private float lastCameraY;

    @Shadow
    protected abstract void setRotation(float yaw, float pitch);

    @Unique
    private EntityPose prevPose;

    @Inject(method = "updateEyeHeight", at = @At(value = "FIELD", target = "Lnet/minecraft/client/render/Camera;lastCameraY:F", opcode = Opcodes.PUTFIELD), cancellable = true)
    private void updateEyeHeight(final CallbackInfo ci) {
        final AnimationsModule animationsModule = Client.getInstance().getModuleRepository().getModule(AnimationsModule.class);
        final Entity focusedEntity = this.getFocusedEntity();
        final EntityPose pose = focusedEntity.getPose();

        if (animationsModule.getOldSneaking().getValue() && this.prevPose != null && (pose == EntityPose.CROUCHING || pose == EntityPose.STANDING && this.prevPose == EntityPose.CROUCHING)) {
            this.cameraY = focusedEntity.getStandingEyeHeight();
            if (pose == EntityPose.CROUCHING) {
                this.cameraY += 0.27F;
            }
            this.lastCameraY = this.cameraY;
            ci.cancel();
        }

        this.prevPose = pose;
    }

    @Unique boolean first = true;

    @Inject(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/Camera;setRotation(FF)V", ordinal = 1, shift = At.Shift.AFTER))
    private void lockRotation(BlockView area, Entity focusedEntity, boolean thirdPerson, boolean inverseView, float tickProgress, CallbackInfo ci) {
        final FreeLookModule freeLookModule = Client.getInstance().getModuleRepository().getModule(FreeLookModule.class);

        if (freeLookModule.isEnabled() && focusedEntity instanceof ClientPlayerEntity) {
            final CameraOverriddenEntity cameraOverriddenEntity = (CameraOverriddenEntity) focusedEntity;

            if (first && mc.player != null) {
                cameraOverriddenEntity.freelook$setCameraPitch(mc.player.getPitch());
                cameraOverriddenEntity.freelook$setCameraYaw(mc.player.getYaw());
                first = false;
            }

            this.setRotation(cameraOverriddenEntity.freelook$getCameraYaw(), cameraOverriddenEntity.freelook$getCameraPitch());
        } else if (!freeLookModule.isEnabled() && focusedEntity instanceof ClientPlayerEntity) {
            first = true;
        }
    }
}

package dev.dv4dclient.mixin;

import dev.dv4dclient.client.Client;
import dev.dv4dclient.client.module.impl.visual.AnimationsModule;
import dev.dv4dclient.event.EventCaller;
import dev.dv4dclient.event.impl.game.MouseHandleInputEvent;
import dev.dv4dclient.event.impl.game.PostHandleInputEvent;
import dev.dv4dclient.event.impl.game.PreGameTickEvent;
import dev.dv4dclient.accessors.ClientPlayerEntityAccess;
import dev.dv4dclient.utility.helper.defined.MouseButton;
import dev.dv4dclient.utility.helper.defined.MouseHelper;
import dev.dv4dclient.utility.imgui.ImGuiImpl;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import lombok.NoArgsConstructor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.HitResult;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@NoArgsConstructor
@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
    @Shadow
    @Nullable
    public ClientPlayerEntity player;

    @Shadow
    protected abstract boolean doAttack();

    @Shadow
    @Nullable
    public HitResult crosshairTarget;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void init(final CallbackInfo ci) {
        Client.getInstance().runInitializations();
    }

    @Inject(method = "close", at = @At("HEAD"))
    public void close(CallbackInfo ci) {
        ImGuiImpl.dispose();
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void tick(final CallbackInfo info) {
        EventCaller.call(new PreGameTickEvent());
    }

    @Inject(method = "handleInputEvents", at = @At("TAIL"))
    private void handleInputEventsTail(final CallbackInfo ci) {
        MouseHelper.getInstance().tick();

        EventCaller.call(new PostHandleInputEvent());
    }

    @Inject(
            method = "handleInputEvents",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;isUsingItem()Z", ordinal = 0)
    )
    private void handleInputEventsMouse(final CallbackInfo info) {
        EventCaller.call(new MouseHandleInputEvent());
    }

    @Redirect(
            method = "doAttack",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;swingHand(Lnet/minecraft/util/Hand;)V")
    )
    private void redirectAttackSwings(ClientPlayerEntity instance, Hand hand) {
        final MouseButton leftButton = MouseHelper.getLeftButton();
        if (leftButton.isShowSwings()) {
            instance.swingHand(hand);
        } else {
            assert player != null;
            player.networkHandler.sendPacket(new HandSwingC2SPacket(hand));
        }
    }

    @Redirect(
            method = "doItemUse",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;swingHand(Lnet/minecraft/util/Hand;)V")
    )
    private void redirectUseSwings(ClientPlayerEntity instance, Hand hand) {
        final MouseButton rightButton = MouseHelper.getRightButton();
        if (rightButton.isShowSwings()) {
            instance.swingHand(hand);
        } else {
            assert player != null;
            player.networkHandler.sendPacket(new HandSwingC2SPacket(hand));
        }
    }

    @Redirect(
            method = "handleInputEvents",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/option/KeyBinding;isPressed()Z")
    )
    private boolean redirectIsPressed(KeyBinding instance) {
        final MouseButton mouseButton = MouseHelper.getButtonFromBinding(instance);
        if (mouseButton != null) {
            return mouseButton.isPressed();
        }
        return instance.isPressed();
    }

    @Redirect(
            method = "handleInputEvents",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/option/KeyBinding;wasPressed()Z"),
            slice = @Slice(
                    from = @At(value = "FIELD", target = "Lnet/minecraft/client/option/GameOptions;useKey:Lnet/minecraft/client/option/KeyBinding;", ordinal = 1),
                    to = @At("TAIL")
            )
    )
    private boolean redirectWasPressed(KeyBinding instance) {
        final MouseButton mouseButton = MouseHelper.getButtonFromBinding(instance);
        if (mouseButton != null) {
            return mouseButton.wasPressed();
        }
        return instance.wasPressed();
    }

    @Redirect(
            method = "handleInputEvents",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/option/KeyBinding;wasPressed()Z", ordinal = 11)
    )
    private boolean redirectUsingAttack(KeyBinding instance, @Local LocalBooleanRef bl3) {
        if (MouseHelper.getLeftButton().wasPressed()) {
            final boolean currentValue = bl3.get();
            final boolean newValue = currentValue | doAttack();
            bl3.set(newValue);
            return true;
        }
        return false;
    }

    @Inject(
            method = "handleInputEvents",
            at = @At(value = "FIELD", target = "Lnet/minecraft/client/option/GameOptions;useKey:Lnet/minecraft/client/option/KeyBinding;", ordinal = 1)
    )
    private void onItemUseMouseHandle(CallbackInfo ci) {
        final AnimationsModule animationsModule = Client.getInstance().getModuleRepository().getModule(AnimationsModule.class);
        final MouseButton leftButton = MouseHelper.getLeftButton();
        if (animationsModule.isEnabled() && leftButton.isPressed() && leftButton.isShowSwings()) {
            if ((this.crosshairTarget != null && this.crosshairTarget.getType() == HitResult.Type.BLOCK) || leftButton.wasPressed()) {
                assert this.player != null;
                ((ClientPlayerEntityAccess) this.player).client$swingHandClientSide(Hand.MAIN_HAND);
            }
        }

        //noinspection StatementWithEmptyBody
        while (leftButton.wasPressed()) ;
    }

}
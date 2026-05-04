package dev.dv4dclient.mixin.render;

import dev.dv4dclient.client.Client;
import dev.dv4dclient.client.module.impl.visual.AnimationsModule;
import dev.dv4dclient.utility.misc.BlockUtil;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.ShieldItem;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {
    @Shadow
    private ItemStack mainHand;

    @Shadow
    private float equipProgressMainHand;

    @Shadow
    @Final
    private MinecraftClient client;

    @Shadow
    protected abstract void applySwingOffset(MatrixStack matrices, Arm arm, float swingProgress);

    @Inject(method = "renderFirstPersonItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V", ordinal = 1))
    private void spinningAnimation(AbstractClientPlayerEntity player, float tickProgress, float pitch, Hand hand, float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int light, CallbackInfo ci) {
        final AnimationsModule animationsModule = Client.getInstance().getModuleRepository().getModule(AnimationsModule.class);
        animationsModule.applySpinningAnimation(hand, item, matrices);
    }

    @ModifyArg(
            method = "updateHeldItems",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/MathHelper;clamp(FFF)F", ordinal = 2),
            index = 0
    )
    private float modifyMainHandEquipProgress(float value, @Local(ordinal = 0) ItemStack itemStack) {
        final AnimationsModule animationsModule = Client.getInstance().getModuleRepository().getModule(AnimationsModule.class);
        final boolean oldCooldownAnimation = animationsModule.isEnabled() && animationsModule.getOldEquipAnimation().getValue();
        if (oldCooldownAnimation && this.mainHand == itemStack) {
            return 1.0F - this.equipProgressMainHand;
        }
        return value;
    }

    @Redirect(
            method = "renderFirstPersonItem",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;getItem()Lnet/minecraft/item/Item;")
    )
    private Item cancelBlockTransformation(ItemStack instance, @Local(argsOnly = true) MatrixStack matrices) {
        final AnimationsModule animationsModule = Client.getInstance().getModuleRepository().getModule(AnimationsModule.class);
        if (animationsModule.isEnabled() && animationsModule.getSwordBlocking().getValue() && instance.isIn(ItemTags.SWORDS)) {
            return Items.SHIELD;
        }
        return instance.getItem();
    }

    @Inject(
            method = "swingArm",
            at = @At(value = "HEAD"),
            cancellable = true)
    private void cancelSwingArm(float swingProgress, float equipProgress, MatrixStack matrices, int armX, Arm arm, CallbackInfo ci) {
        assert client.player != null;
        if (BlockUtil.isForceBlockUseState(client.player)) {
            matrices.translate(0.56F, -0.52F + 0 * -0.6F, -0.72F);
            ci.cancel();
        }
    }

    @Inject(
            method = "renderFirstPersonItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/item/HeldItemRenderer;applyEquipOffset(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/util/Arm;F)V",
                    ordinal = 2,
                    shift = At.Shift.AFTER
            )
    )
    private void applyEatingAndDrinkingOffset(AbstractClientPlayerEntity player, float tickProgress, float pitch, Hand hand, float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int light, CallbackInfo ci) {
        final AnimationsModule animationsModule = Client.getInstance().getModuleRepository().getModule(AnimationsModule.class);
        if (animationsModule.isEnabled() && player.handSwinging) {
            applySwingOffset(matrices, player.getActiveHand() == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite(), swingProgress);
        }
    }


    @Inject(
            method = "renderFirstPersonItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/item/HeldItemRenderer;applyEquipOffset(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/util/Arm;F)V",
                    ordinal = 4,
                    shift = At.Shift.AFTER
            )
    )
    private void applyBowOffset(AbstractClientPlayerEntity player, float tickProgress, float pitch, Hand hand, float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int light, CallbackInfo ci) {
        final AnimationsModule animationsModule = Client.getInstance().getModuleRepository().getModule(AnimationsModule.class);
        if (animationsModule.isEnabled()) {
            applySwingOffset(matrices, player.getActiveHand() == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite(), swingProgress);
        }
    }

    @Inject(
            method = "renderFirstPersonItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V",
                    ordinal = 1
            )
    )
    private void applySwordBlockingTransformation(AbstractClientPlayerEntity player, float tickProgress, float pitch, Hand hand, float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int light, CallbackInfo ci) {
        final AnimationsModule animationsModule = Client.getInstance().getModuleRepository().getModule(AnimationsModule.class);

        if (animationsModule.isEnabled() && animationsModule.getSwordBlocking().getValue() && (BlockUtil.isForceBlockUseState(player) || BlockUtil.isBlockUseState(player))) {
            animationsModule.applyTransformations(matrices, swingProgress);
        }
    }


    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"), cancellable = true)
    private void hideShield(AbstractClientPlayerEntity player, float tickProgress, float pitch, Hand hand, float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int light, CallbackInfo ci) {
        final AnimationsModule animationsModule = Client.getInstance().getModuleRepository().getModule(AnimationsModule.class);
        if (hand == Hand.OFF_HAND
                && item.getItem() instanceof ShieldItem
                && animationsModule.isEnabled()
                && animationsModule.getAlwaysHideShield().getValue()) {
            ci.cancel();
        }
    }
}

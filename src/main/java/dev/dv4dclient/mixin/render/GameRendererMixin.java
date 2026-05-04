package dev.dv4dclient.mixin.render;

import dev.dv4dclient.client.Client;
import dev.dv4dclient.client.module.impl.combat.PiercingModule;
import dev.dv4dclient.utility.helper.defined.render.WorldToScreenHelper;
import dev.dv4dclient.utility.imgui.ImGuiImpl;
import dev.dv4dclient.utility.interfaces.IMinecraft;
import dev.dv4dclient.utility.interfaces.IRenderImGui;
import dev.dv4dclient.utility.misc.RayCastUtil;
import com.google.common.base.Predicates;
import com.llamalad7.mixinextras.sugar.Local;
import imgui.ImGui;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin implements IMinecraft {
    @Shadow
    @Final
    private MinecraftClient client;

    @Unique
    private boolean passThroughBlocks;

    @Inject(method = "render", at = @At("RETURN"))
    private void render(RenderTickCounter tickCounter, boolean tick, CallbackInfo ci) {
        if (client.currentScreen instanceof final IRenderImGui renderInterface) {
            ImGuiImpl.beginImGuiRendering();
            renderInterface.render(ImGui.getIO());
            ImGuiImpl.endImGuiRendering();
        }
    }

    @Redirect(method = "findCrosshairTarget", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/hit/HitResult;getType()Lnet/minecraft/util/hit/HitResult$Type;"))
    private HitResult.Type redirectBlockHitResultType(HitResult instance) {
        if (passThroughBlocks) {
            passThroughBlocks = false;
            return HitResult.Type.MISS;
        }

        return instance.getType();
    }

    @Redirect(method = "findCrosshairTarget", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/Vec3d;squaredDistanceTo(Lnet/minecraft/util/math/Vec3d;)D", ordinal = 0))
    private double redirectPassedThroughBlockDistance(Vec3d instance, Vec3d vec, @Local(ordinal = 1, argsOnly = true) double entityInteractionRange, @Local(argsOnly = true) float tickDelta) {
        if (Client.getInstance().getModuleRepository().getModule(PiercingModule.class).isEnabled()) {
            final HitResult hitResult = RayCastUtil.raycastEntity(entityInteractionRange, tickDelta, mc.player.getYaw(), mc.player.getPitch(), Predicates.alwaysTrue());
            if (hitResult != null && hitResult.getType() == HitResult.Type.ENTITY) {
                passThroughBlocks = true;
                return Double.MAX_VALUE;
            }
        }

        return instance.squaredDistanceTo(vec);
    }

    @Inject(method = "renderWorld", at = @At(value="INVOKE", target="Lcom/mojang/blaze3d/systems/RenderSystem;setProjectionMatrix(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lcom/mojang/blaze3d/systems/ProjectionType;)V", ordinal=1, shift=At.Shift.BEFORE))
    private void injectRenderWorld(CallbackInfo callbackInfo, @Local(ordinal=0) Matrix4f matrix4f, @Local(ordinal=1) Matrix4f matrix4f2) {
        final MatrixStack matrixStack = new MatrixStack();
        matrixStack.multiplyPositionMatrix(matrix4f2);

        WorldToScreenHelper.matrix.set(matrix4f);
        WorldToScreenHelper.projectionMatrix.set(matrixStack.peek().getPositionMatrix());
    }
}

package dev.dv4dclient.mixin.render;

import dev.dv4dclient.client.Client;
import dev.dv4dclient.client.module.impl.visual.AnimationsModule;
import dev.dv4dclient.event.EventCaller;
import dev.dv4dclient.event.impl.render.RenderScreenEvent;
import dev.dv4dclient.utility.interfaces.IMinecraft;
import dev.dv4dclient.utility.render.nanoVG.NanoVGRenderer;
import dev.dv4dclient.utility.render.openGL.MinecraftRenderer;
import lombok.NoArgsConstructor;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.Window;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShieldItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@NoArgsConstructor
@Mixin(InGameHud.class)
public abstract class InGameHudMixin implements IMinecraft {

    @Inject(method = "render", at = @At("TAIL"))
    private void render(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        final Window window = mc.getWindow();

        final int scaledWidth = window.getScaledWidth();
        final int scaledHeight = window.getScaledHeight();

        final double mouseX = mc.mouse.getX() * ((double) scaledWidth / window.getWidth());
        final double mouseY = mc.mouse.getY() * ((double) scaledHeight / window.getHeight());

        NanoVGRenderer.beginFrame();
        EventCaller.call(new RenderScreenEvent(context, tickCounter.getTickProgress(false), mouseX, mouseY));
        NanoVGRenderer.endFrame(true);

        MinecraftRenderer.render();
    }

    @Inject(method = "renderStatusEffectOverlay", at = @At("HEAD"), cancellable = true)
    private void renderStatusEffectOverlay(CallbackInfo ci) {
        ci.cancel();
    }

    @Redirect(method = "renderHotbar", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerEntity;getOffHandStack()Lnet/minecraft/item/ItemStack;"))
    public ItemStack renderHotbar(PlayerEntity player) {
        ItemStack realStack = player.getOffHandStack();
        final AnimationsModule animationsModule = Client.getInstance().getModuleRepository().getModule(AnimationsModule.class);
        if (animationsModule.isEnabled() &&
                animationsModule.getHideShieldOffhandSlot().getValue() &&
                realStack.getItem() instanceof ShieldItem &&
                animationsModule.getAlwaysHideShield().getValue()) {
            return ItemStack.EMPTY;
        }
        return realStack;
    }
}

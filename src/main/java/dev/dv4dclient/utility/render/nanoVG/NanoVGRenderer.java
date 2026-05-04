package dev.dv4dclient.utility.render.nanoVG;

import dev.dv4dclient.utility.interfaces.IMinecraft;
import dev.dv4dclient.utility.misc.ColorUtil;
import dev.dv4dclient.utility.render.openGL.OpenGLStates;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.util.Window;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.opengl.GL33C;

import java.util.OptionalDouble;
import java.util.OptionalInt;

import static org.lwjgl.nanovg.NanoVG.*;
import static org.lwjgl.nanovg.NanoVGGL3.*;

public final class NanoVGRenderer implements IMinecraft {
    public static final long VG = nvgCreate(NVG_ANTIALIAS | NVG_STENCIL_STROKES);

    public static final NVGPaint NVG_PAINT = NVGPaint.create();
    public static final NVGColor NVG_COLOR_1 = NVGColor.create(), NVG_COLOR_2 = NVGColor.create();

    private static boolean frameStarted;

    public static boolean beginFrame() {
        final Window window = mc.getWindow();
        final float scaleFactor = (float) window.getScaleFactor();

        if (!frameStarted) {
            OpenGLStates.setup();
            OpenGLStates.push();

            nvgBeginFrame(VG, window.getFramebufferWidth() / scaleFactor, window.getFramebufferHeight() / scaleFactor,
                    scaleFactor);
            frameStarted = true;

            return true;
        }

        return false;
    }

    public static void endFrame(final boolean createRenderPass) {
        if (frameStarted) {
            if (createRenderPass) {
                final Framebuffer framebuffer = mc.getFramebuffer();

                try (final RenderPass renderPass = RenderSystem
                        .getDevice()
                        .createCommandEncoder()
                        .createRenderPass(() -> "dv4d/nanoVG", framebuffer.getColorAttachmentView(),
                                OptionalInt.empty(),
                                framebuffer.useDepthAttachment ? framebuffer.getDepthAttachmentView() : null,
                                OptionalDouble.empty())) {
                    nvgEndFrame(VG);
                }
            } else {
                nvgEndFrame(VG);
            }

            OpenGLStates.pop();
            GL33C.glViewport(0, 0, mc.getWindow().getFramebufferWidth(), mc.getWindow().getFramebufferHeight());
            frameStarted = false;
        }
    }

    public static void applyColor(final int color, final NVGColor nvgColor) {
        final int[] rgba = ColorUtil.hexToRGBA(color);

        nvgRGBAf(rgba[0] / 255f, rgba[1] / 255f, rgba[2] / 255f, rgba[3] / 255f, nvgColor);
    }

    public static void rect(final float x, final float y, final float width, final float height, final int color) {
        applyColor(color, NVG_COLOR_1);

        nvgBeginPath(VG);
        nvgFillColor(VG, NVG_COLOR_1);
        nvgRect(VG, x, y, width, height);
        nvgFill(VG);
        nvgClosePath(VG);
    }

    public static void rect(final float x, final float y, final float width, final float height,
            final NVGPaint nvgPaint) {
        nvgBeginPath(VG);
        nvgFillPaint(VG, nvgPaint);
        nvgRect(VG, x, y, width, height);
        nvgFill(VG);
        nvgClosePath(VG);
    }

    public static void roundedRect(final float x, final float y, final float width, final float height, final float radius, final int color) {
        applyColor(color, NVG_COLOR_1);
        nvgBeginPath(VG);
        nvgRoundedRect(VG, x, y, width, height, radius);
        nvgFillColor(VG, NVG_COLOR_1);
        nvgFill(VG);
        nvgClosePath(VG);
    }

    public static void roundedRect(final float x, final float y, final float width, final float height, final float radius, final NVGPaint paint) {
        nvgBeginPath(VG);
        nvgRoundedRect(VG, x, y, width, height, radius);
        nvgFillPaint(VG, paint);
        nvgFill(VG);
        nvgClosePath(VG);
    }

    public static void gradientRect(final float x, final float y, final float width, final float height, final int color1, final int color2) {
        applyColor(color1, NVG_COLOR_1);
        applyColor(color2, NVG_COLOR_2);
        final NVGPaint paint = nvgLinearGradient(VG, x, y, x, y + height, NVG_COLOR_1, NVG_COLOR_2, NVG_PAINT);
        nvgBeginPath(VG);
        nvgRect(VG, x, y, width, height);
        nvgFillPaint(VG, paint);
        nvgFill(VG);
        nvgClosePath(VG);
    }
}

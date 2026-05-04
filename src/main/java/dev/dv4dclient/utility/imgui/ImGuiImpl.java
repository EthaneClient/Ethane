package dev.dv4dclient.utility.imgui;

import com.mojang.blaze3d.systems.RenderSystem;
import imgui.*;
import imgui.extension.implot.ImPlot;
import imgui.flag.ImGuiCol;
import imgui.flag.ImGuiConfigFlags;
import imgui.gl3.ImGuiImplGl3;
import imgui.glfw.ImGuiImplGlfw;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.GlBackend;
import net.minecraft.client.texture.GlTexture;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL30C;

public final class ImGuiImpl {

    private final static ImGuiImplGlfw imGuiImplGlfw = new ImGuiImplGlfw();
    private final static ImGuiImplGl3 imGuiImplGl3 = new ImGuiImplGl3();

    public static void create(final long handle) {
        ImGui.createContext();
        ImPlot.createContext();

        final ImGuiIO data = ImGui.getIO();
        data.setIniFilename("dv4d.ini");

        data.setConfigFlags(ImGuiConfigFlags.DockingEnable);

        imGuiImplGlfw.init(handle, true);
        imGuiImplGl3.init();

        setupTheme();
    }

    private static void setupTheme() {
        final ImGuiStyle style = ImGui.getStyle();

        style.setWindowRounding(8f);
        style.setFrameRounding(4f);
        style.setPopupRounding(4f);
        style.setGrabRounding(4f);
        style.setTabRounding(4f);
        style.setScrollbarRounding(12f);

        // Backgrounds
        style.setColor(ImGuiCol.WindowBg, 0.10f, 0.10f, 0.12f, 1.00f);
        style.setColor(ImGuiCol.ChildBg, 0.08f, 0.08f, 0.10f, 1.00f);
        style.setColor(ImGuiCol.PopupBg, 0.08f, 0.08f, 0.10f, 0.94f);

        // Accents (Purple)
        final float[] accent = {0.60f, 0.40f, 1.00f, 1.00f};
        final float[] accentHover = {0.70f, 0.50f, 1.00f, 1.00f};
        final float[] accentActive = {0.50f, 0.30f, 0.90f, 1.00f};

        style.setColor(ImGuiCol.Header, accent[0], accent[1], accent[2], accent[3]);
        style.setColor(ImGuiCol.HeaderHovered, accentHover[0], accentHover[1], accentHover[2], accentHover[3]);
        style.setColor(ImGuiCol.HeaderActive, accentActive[0], accentActive[1], accentActive[2], accentActive[3]);

        style.setColor(ImGuiCol.Button, 0.18f, 0.18f, 0.22f, 1.00f);
        style.setColor(ImGuiCol.ButtonHovered, accentHover[0], accentHover[1], accentHover[2], accentHover[3]);
        style.setColor(ImGuiCol.ButtonActive, accentActive[0], accentActive[1], accentActive[2], accentActive[3]);

        style.setColor(ImGuiCol.FrameBg, 0.15f, 0.15f, 0.18f, 1.00f);
        style.setColor(ImGuiCol.FrameBgHovered, 0.20f, 0.20f, 0.25f, 1.00f);
        style.setColor(ImGuiCol.FrameBgActive, 0.25f, 0.25f, 0.30f, 1.00f);

        style.setColor(ImGuiCol.CheckMark, accent[0], accent[1], accent[2], accent[3]);
        style.setColor(ImGuiCol.SliderGrab, accent[0], accent[1], accent[2], accent[3]);
        style.setColor(ImGuiCol.SliderGrabActive, accentActive[0], accentActive[1], accentActive[2], accentActive[3]);

        style.setColor(ImGuiCol.Tab, 0.12f, 0.12f, 0.15f, 1.00f);
        style.setColor(ImGuiCol.TabHovered, accentHover[0], accentHover[1], accentHover[2], accentHover[3]);
        style.setColor(ImGuiCol.TabActive, accent[0], accent[1], accent[2], accent[3]);

        // Tab Unfocused - accessing current colors
        ImVec4 tabColor = style.getColor(ImGuiCol.Tab);
        style.setColor(ImGuiCol.TabUnfocused, tabColor.x, tabColor.y, tabColor.z, tabColor.w);

        ImVec4 tabActiveColor = style.getColor(ImGuiCol.TabActive);
        style.setColor(ImGuiCol.TabUnfocusedActive, tabActiveColor.x, tabActiveColor.y, tabActiveColor.z, tabActiveColor.w);

        style.setColor(ImGuiCol.TitleBg, 0.08f, 0.08f, 0.10f, 1.00f);
        style.setColor(ImGuiCol.TitleBgActive, 0.10f, 0.10f, 0.12f, 1.00f);
    }

    public static void beginImGuiRendering() {
        final Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
        if (framebuffer != null) {
            // Added null check here to prevent NPEs
            var device = RenderSystem.getDevice();
            if (device instanceof GlBackend) {
                // Simplified access
                int fbo = ((GlTexture) framebuffer.getColorAttachment()).getOrCreateFramebuffer(((GlBackend) device).getBufferManager(), null);
                GL30C.glBindFramebuffer(GL30C.GL_FRAMEBUFFER, fbo);
            }
        }
        GL11C.glViewport(0, 0, framebuffer.textureWidth, framebuffer.textureHeight);

        imGuiImplGl3.newFrame();
        imGuiImplGlfw.newFrame();
        ImGui.newFrame();
    }

    public static void endImGuiRendering() {
        ImGui.render();
        imGuiImplGl3.renderDrawData(ImGui.getDrawData());

        GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, 0);

        if (ImGui.getIO().hasConfigFlags(ImGuiConfigFlags.ViewportsEnable)) {
            final long pointer = GLFW.glfwGetCurrentContext();
            ImGui.updatePlatformWindows();
            ImGui.renderPlatformWindowsDefault();

            GLFW.glfwMakeContextCurrent(pointer);
        }
    }

    public static void dispose() {
        imGuiImplGl3.shutdown();
        imGuiImplGlfw.shutdown();

        ImPlot.destroyContext();
        ImGui.destroyContext();
    }
}
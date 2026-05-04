package dev.dv4dclient.utility.interfaces;

import imgui.ImGuiIO;

@FunctionalInterface
public interface IRenderImGui {
    void render(final ImGuiIO io);
}

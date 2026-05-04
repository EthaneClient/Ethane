package dev.dv4dclient.client.module.impl.visual;

import dev.dv4dclient.client.Client;
import dev.dv4dclient.client.module.Module;
import dev.dv4dclient.client.module.ModuleCategory;
import dev.dv4dclient.client.module.binding.type.InputType;
import dev.dv4dclient.client.screen.imgui.ImGuiScreen;
import org.lwjgl.glfw.GLFW;

public class ClickGuiModule extends Module {
    public ClickGuiModule() {
        super("Click Gui", ModuleCategory.VISUAL);

        Client.getInstance().getBindingRepository().getBindingService().register(GLFW.GLFW_KEY_RIGHT_SHIFT, this, InputType.KEYBOARD);
    }

    @Override
    protected void onEnable() {
        mc.setScreen(new ImGuiScreen());
        this.setEnabled(false);
    }
}

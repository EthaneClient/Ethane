package dev.dv4dclient.client.module.impl.visual;

import dev.dv4dclient.client.Client;
import dev.dv4dclient.client.module.Module;
import dev.dv4dclient.client.module.ModuleCategory;
import dev.dv4dclient.event.impl.render.RenderScreenEvent;
import dev.dv4dclient.event.subscriber.Subscribe;
import net.minecraft.client.option.Perspective;
import org.lwjgl.glfw.GLFW;

public class FreeLookModule extends Module {
    public FreeLookModule() {
        super("Free Look", ModuleCategory.VISUAL);
    }

    private Perspective previousPerspective;

    @Override
    protected void onEnable() {
        if (Client.getInstance().getBindingRepository().getBindingService().getKey(this).isEmpty()) {
            return;
        }

        previousPerspective = mc.options.getPerspective();
        mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
    }

    @Subscribe
    private void onRenderScreen(final RenderScreenEvent e) {
        if (Client.getInstance().getBindingRepository().getBindingService().getKey(this).isEmpty()) {
            this.toggle();
            return;
        }

        if (GLFW.glfwGetKey(mc.getWindow().getHandle(), Client.getInstance().getBindingRepository().getBindingService().getKey(this).get().first) == 0) {
            this.toggle();
        }
    }

    @Override
    protected void onDisable() {
        if (previousPerspective == null) {
            return;
        }

        mc.options.setPerspective(previousPerspective);
    }
}

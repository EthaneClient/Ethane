package dev.ethane.feature.module.defined.render.elements;

import dev.aether.builders.Rectangle;
import dev.aether.shader.MgfxContext;
import dev.ethane.Ethane;
import dev.ethane.feature.drag.DraggableComponent;
import dev.ethane.feature.module.defined.render.TargetHUDModule;
import dev.ethane.feature.module.defined.render.InterfaceModule;
import dev.ethane.utils.render.ColorUtil;
import net.minecraft.class_1309;
import net.minecraft.class_332;
import net.minecraft.class_310;
import java.awt.*;

public class TargetHUDDraggableElement extends DraggableComponent {
    private float animHealth = 0f;

    public TargetHUDDraggableElement() {
        super("Target HUD", 100.0F, 100.0F, 150.0F, 50.0F, 8.0F);
    }

    @Override
    protected void onRender(MgfxContext context, class_332 graphics, float x, float y, float w, float h) {
        TargetHUDModule module = Ethane.getInstance().getModuleRepository().getModule(TargetHUDModule.class);
        if (module == null || !module.isEnabled()) return;

        class_1309 target = module.getTarget();
        if (target == null) return;

        InterfaceModule interfaceModule = Ethane.getInstance().getModuleRepository().getModule(InterfaceModule.class);
        Color color1 = interfaceModule.primaryColorProperty.getValue();
        Color color2 = interfaceModule.secondaryColorProperty.getValue();

        // Background
        context.drawRectangle(Rectangle.builder().xywh(x, y, w, h).radius(8.0F).color(new Color(10, 10, 15, 200)));

        // Name
        String name = target.method_5477().getString();
        graphics.method_25303(class_310.method_1551().field_1772, name, (int)x + 10, (int)y + 10, -1);

        // Health Bar
        float health = target.method_6032() + target.method_1101();
        float maxHealth = target.method_6063();
        float healthPct = Math.min(health / maxHealth, 1f);

        if (animHealth == 0) animHealth = healthPct;
        animHealth += (healthPct - animHealth) * 0.1f;

        float barWidth = w - 20;
        context.drawRectangle(Rectangle.builder().xywh(x + 10, y + 25, barWidth, 8).radius(4.0F).color(new Color(30, 30, 30, 255)));
        context.drawRectangle(Rectangle.builder().xywh(x + 10, y + 25, barWidth * animHealth, 8).radius(4.0F).color(getHealthColor(animHealth)));

        // Info
        double dist = class_310.method_1551().field_1724.method_5739(target);
        String info = String.format("%.1f HP | %.1fm", health, dist);
        graphics.method_25303(class_310.method_1551().field_1772, info, (int)x + 10, (int)y + 38, Color.GRAY.getRGB());
    }

    private Color getHealthColor(float pct) {
        if (pct > 0.6) return Color.GREEN;
        if (pct > 0.3) return Color.YELLOW;
        return Color.RED;
    }

    @Override
    protected void onRenderBloom(class_332 graphics, float x, float y, float w, float h) {
    }
}

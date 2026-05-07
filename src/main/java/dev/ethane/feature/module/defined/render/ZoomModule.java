package dev.ethane.feature.module.defined.render;

import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.BooleanProperty;
import dev.ethane.feature.module.property.impl.NumberProperty;

public class ZoomModule extends Module {
    private final Property<Double> zoomFov = new NumberProperty("Zoom FOV", 30.0, 1.0, 179.0, 1.0);
    private final Property<Boolean> smoothLook = new BooleanProperty("Smooth Look", true);

    private int oldFov = 70;

    public ZoomModule() {
        super("Zoom", "Zoom in on things.", ModuleCategory.RENDER);
        this.addProperties(new Property[]{this.zoomFov, this.smoothLook});
    }

    @Override
    protected void onEnable() {
        if (mc.field_1690 != null) {
            oldFov = (Integer) mc.field_1690.method_41808().method_41753();
            mc.field_1690.method_41808().method_41748(zoomFov.getValue().intValue());
        }
        super.onEnable();
    }

    @Override
    protected void onDisable() {
        if (mc.field_1690 != null) {
            mc.field_1690.method_41808().method_41748(oldFov);
        }
        super.onDisable();
    }
}

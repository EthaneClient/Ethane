package dev.ethane.feature.module.defined.render;

import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.BooleanProperty;
import dev.ethane.feature.module.property.impl.NumberProperty;

public class ZoomModule extends Module {
    private final Property<Double> zoomFov = new NumberProperty("Zoom FOV", 30.0, 1.0, 179.0, 1.0);
    private final Property<Boolean> smoothLook = new BooleanProperty("Smooth Look", true);

    private double oldFov = 70.0;
    private boolean oldSmooth = false;

    public ZoomModule() {
        super("Zoom", "Zoom in on things.", ModuleCategory.RENDER);
        this.addProperties(new Property[]{this.zoomFov, this.smoothLook});
    }

    @Override
    protected void onEnable() {
        if (mc.field_1690 != null) {
            oldFov = mc.field_1690.method_31044().getValue();
            mc.field_1690.method_31044().setValue(zoomFov.getValue());
            // Smooth look logic would go here
        }
        super.onEnable();
    }

    @Override
    protected void onDisable() {
        if (mc.field_1690 != null) {
            mc.field_1690.method_31044().setValue(oldFov);
        }
        super.onDisable();
    }
}

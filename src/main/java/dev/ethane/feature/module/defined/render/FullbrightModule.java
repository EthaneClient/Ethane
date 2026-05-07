package dev.ethane.feature.module.defined.render;

import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.NumberProperty;

public class FullbrightModule extends Module {
    private final Property<Double> gamma = new NumberProperty("Gamma", 16.0, 1.0, 16.0, 1.0);
    private double oldGamma = 1.0;

    public FullbrightModule() {
        super("Fullbright", "Makes everything bright.", ModuleCategory.RENDER);
        this.addProperties(new Property[]{this.gamma});
    }

    @Override
    protected void onEnable() {
        if (mc.field_1690 != null) {
            oldGamma = (Double) mc.field_1690.method_42473().method_41753();
            mc.field_1690.method_42473().method_41748(gamma.getValue());
        }
        super.onEnable();
    }

    @Override
    protected void onDisable() {
        if (mc.field_1690 != null) {
            mc.field_1690.method_42473().method_41748(oldGamma);
        }
        super.onDisable();
    }
}

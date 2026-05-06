package dev.ethane.feature.module.defined.player;

import dev.ethane.feature.helper.impl.player.rotation.RotationHelper;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.NumberProperty;

public class AntiAimModule extends Module {
    public final Property<Double> yawRange = new NumberProperty("Yaw Range", 180.0, 0.0, 360.0, 10.0);
    public final Property<Double> pitchRange = new NumberProperty("Pitch Range", 90.0, 0.0, 90.0, 5.0);

    public AntiAimModule() {
        super("Anti Aim", "Confuses other players by looking around randomly.", ModuleCategory.PLAYER);
        this.addProperties(new Property[]{this.yawRange, this.pitchRange});
    }

    @Override
    protected void onEnable() {
        RotationHelper.getHandler().setRotation((float) (mc.field_1724.method_36454() + (Math.random() - 0.5) * yawRange.getValue()), (float) ((Math.random() - 0.5) * pitchRange.getValue() * 2));
    }
}

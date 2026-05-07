package dev.ethane.feature.module.defined.player;

import dev.ethane.event.defined.game.PreGameTickEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.helper.impl.player.rotation.RotationHelper;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.NumberProperty;
import net.minecraft.class_241;

public class AntiAimModule extends Module {
    public final Property<Double> yawRange = new NumberProperty("Yaw Range", 360.0, 0.0, 360.0, 10.0);
    public final Property<Double> pitchRange = new NumberProperty("Pitch Range", 180.0, 0.0, 180.0, 5.0);

    public AntiAimModule() {
        super("Anti Aim", "Confuses other players by looking around randomly.", ModuleCategory.PLAYER);
        this.addProperties(new Property[]{this.yawRange, this.pitchRange});
    }

    @Subscribe
    private void onTick(PreGameTickEvent event) {
        if (mc.field_1724 == null) return;

        float yaw = (float) (mc.field_1724.method_36454() + (Math.random() - 0.5) * yawRange.getValue());
        float pitch = (float) ((Math.random() - 0.5) * pitchRange.getValue());
        
        RotationHelper.getClientHandler().setRotation(new class_241(yaw, pitch));
    }

    @Override
    protected void onDisable() {
        RotationHelper.getClientHandler().setRotation(null);
        super.onDisable();
    }
}

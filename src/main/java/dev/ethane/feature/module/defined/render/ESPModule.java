package dev.ethane.feature.module.defined.render;

import dev.ethane.event.defined.render.Render3DEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.BooleanProperty;
import dev.ethane.feature.module.property.impl.NumberProperty;
import dev.ethane.utils.render.Render3DUtil;
import net.minecraft.class_1309;
import net.minecraft.class_1297;
import net.minecraft.class_243;
import net.minecraft.class_4587;
import dev.ethane.mixin.accessor.CameraAccessor;

import java.awt.Color;

public class ESPModule extends Module {
    private final Property<Boolean> boxes = new BooleanProperty("Boxes", true);
    private final Property<Boolean> tracers = new BooleanProperty("Tracers", false);
    private final Property<Boolean> healthBar = new BooleanProperty("Health Bar", true);
    private final Property<Double> tracerWidth = new NumberProperty("Tracer Width", 1.0, 0.1, 5.0, 0.1);

    public ESPModule() {
        super("ESP", "See entities through walls.", ModuleCategory.RENDER);
        this.addProperties(new Property[]{this.boxes, this.tracers, this.healthBar, this.tracerWidth});
    }

    @Subscribe
    private void onRender3D(Render3DEvent event) {
        if (mc.field_1687 == null) return;

        class_4587 matrices = event.getPoseStack();
        class_243 cameraPos = ((CameraAccessor) mc.field_1773.method_19418()).getPos();

        for (class_1297 entity : mc.field_1687.method_18112()) {
            if (entity instanceof class_1309 && entity != mc.field_1724) {
                renderESP(matrices, (class_1309) entity, cameraPos);
            }
        }
    }

    private void renderESP(class_4587 matrices, class_1309 entity, class_243 cameraPos) {
        double x = entity.method_23317() - cameraPos.field_1352;
        double y = entity.method_23318() - cameraPos.field_1351;
        double z = entity.method_23321() - cameraPos.field_1350;

        if (boxes.getValue()) {
            Render3DUtil.drawBox(matrices, x - entity.method_17681() / 2, y, z - entity.method_17681() / 2, x + entity.method_17681() / 2, y + entity.method_17682(), z + entity.method_17681() / 2, Color.WHITE);
        }

        if (tracers.getValue()) {
            Render3DUtil.drawLine(matrices, 0, 0, 0, x, y + entity.method_17682() / 2, z, Color.WHITE);
        }
        
        if (healthBar.getValue()) {
            float health = entity.method_6032() / entity.method_6063();
            Color healthColor = health > 0.5 ? Color.GREEN : (health > 0.25 ? Color.YELLOW : Color.RED);
            Render3DUtil.drawBox(matrices, x + entity.method_17681() / 2 + 0.1, y, z, x + entity.method_17681() / 2 + 0.15, y + (entity.method_17682() * health), z + 0.05, healthColor);
        }
    }
}

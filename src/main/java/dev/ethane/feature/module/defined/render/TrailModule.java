package dev.ethane.feature.module.defined.render;

import dev.ethane.event.defined.game.PreGameTickEvent;
import dev.ethane.event.defined.render.Render3DEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.EnumProperty;
import dev.ethane.feature.module.property.impl.NumberProperty;
import dev.ethane.utils.render.Render3DUtil;
import net.minecraft.class_4587;
import net.minecraft.class_243;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class TrailModule extends Module {
    public final Property<Mode> mode = new EnumProperty<>("Mode", Mode.LINE);
    public final Property<Double> length = new NumberProperty("Length", 20.0, 5.0, 100.0, 1.0);
    
    private final List<class_243> nodes = new ArrayList<>();

    public TrailModule() {
        super("Trail", "Leaves a trail behind you.", ModuleCategory.RENDER);
        this.addProperties(new Property[]{this.mode, this.length});
    }

    @Subscribe
    private void onTick(PreGameTickEvent event) {
        if (mc.field_1724 == null) return;
        
        nodes.add(mc.field_1724.method_33571());
        while (nodes.size() > length.getValue()) {
            nodes.remove(0);
        }
    }

    @Subscribe
    private void onRender3D(Render3DEvent event) {
        class_4587 matrices = event.getPoseStack();
        class_243 cameraPos = ((dev.ethane.mixin.accessor.CameraAccessor) mc.field_1773.method_19418()).getPos();

        if (mode.getValue() == Mode.CIRCLE) {
            renderCircle(matrices, mc.field_1724.method_33571(), cameraPos);
            return;
        }

        if (nodes.size() < 2) return;

        for (int i = 0; i < nodes.size() - 1; i++) {
            class_243 node1 = nodes.get(i);
            class_243 node2 = nodes.get(i + 1);

            Render3DUtil.drawLine(matrices, 
                node1.field_1352 - cameraPos.field_1352, 
                node1.field_1351 - cameraPos.field_1351, 
                node1.field_1350 - cameraPos.field_1350,
                node2.field_1352 - cameraPos.field_1352, 
                node2.field_1351 - cameraPos.field_1351, 
                node2.field_1350 - cameraPos.field_1350, 
                Color.CYAN);
        }
    }

    private void renderCircle(class_4587 matrices, class_243 pos, class_243 cameraPos) {
        double x = pos.field_1352 - cameraPos.field_1352;
        double y = pos.field_1351 - cameraPos.field_1351 + 0.05;
        double z = pos.field_1350 - cameraPos.field_1350;
        
        double radius = 0.5;
        int segments = 36;
        for (int i = 0; i < segments; i++) {
            double angle1 = (i * 2 * Math.PI) / segments;
            double angle2 = ((i + 1) * 2 * Math.PI) / segments;
            
            Render3DUtil.drawLine(matrices, 
                x + Math.cos(angle1) * radius, y, z + Math.sin(angle1) * radius,
                x + Math.cos(angle2) * radius, y, z + Math.sin(angle2) * radius, 
                Color.CYAN);
        }
    }

    public enum Mode {
        LINE, DOTS, CIRCLE
    }
}

package dev.ethane.feature.module.defined.render;

import dev.ethane.event.defined.render.Render3DEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.BooleanProperty;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_4587;
import net.minecraft.class_243;
import net.minecraft.class_327;
import net.minecraft.class_2561;
import dev.ethane.mixin.accessor.CameraAccessor;

import java.awt.*;

public class NametagsModule extends Module {
    public final Property<Boolean> health = new BooleanProperty("Health", true);

    public NametagsModule() {
        super("Nametags", "Draws custom nametags above players.", ModuleCategory.RENDER);
        this.addProperties(new Property[]{this.health});
    }

    @Subscribe
    private void onRender3D(Render3DEvent event) {
        if (mc.field_1687 == null || mc.field_1724 == null) return;

        class_4587 matrices = event.getPoseStack();
        class_243 cameraPos = ((CameraAccessor) mc.field_1773.method_19418()).getPos();

        for (class_1657 player : mc.field_1687.method_18456()) {
            if (player == mc.field_1724) continue;
            
            double x = player.method_23317();
            double y = player.method_23318() + player.method_17682() + 0.5;
            double z = player.method_23321();

            renderNametag(matrices, player, x, y, z, cameraPos);
        }
    }

    private void renderNametag(class_4587 matrices, class_1657 player, double x, double y, double z, class_243 cameraPos) {
        matrices.method_22903(); // push
        matrices.method_22904(x - cameraPos.field_1352, y - cameraPos.field_1351, z - cameraPos.field_1350); // translate
        
        // Rotate to face camera
        matrices.method_22907(mc.field_1773.method_19418().method_23767()); // multiply rotation
        matrices.method_22905(-0.025f, -0.025f, 0.025f); // scale

        class_327 tr = mc.field_1772;
        String text = player.method_5477().getString();
        if (health.getValue()) {
            text += " " + (int)(player.method_6032() + player.method_6067());
        }

        float width = tr.method_1727(text) / 2f;
        
        // Render background box or just text
        tr.method_1720(text, -width, 0, -1, false, matrices.method_23760().method_23761(), mc.field_1776.method_23000(), class_327.class_6415.field_33999, 0, 15728880);

        matrices.method_22909(); // pop
    }
}

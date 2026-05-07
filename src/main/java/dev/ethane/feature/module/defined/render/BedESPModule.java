package dev.ethane.feature.module.defined.render;

import dev.ethane.event.defined.render.Render3DEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.BooleanProperty;
import dev.ethane.feature.module.property.impl.ColorProperty;
import dev.ethane.utils.render.Render3DUtil;
import net.minecraft.class_124;
import net.minecraft.class_2244;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2591;
import net.minecraft.class_2680;
import net.minecraft.class_2735;
import net.minecraft.class_299;
import net.minecraft.class_746;
import net.minecraft.class_267;
import net.minecraft.class_268;
import net.minecraft.class_269;
import net.minecraft.class_2383; // HorizontalFacingBlock
import dev.ethane.mixin.accessor.CameraAccessor;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class BedESPModule extends Module {
    public final Property<Boolean> highlight = new BooleanProperty("Highlight", true);
    public final Property<Color> color = new ColorProperty("Color", new Color(255, 167, 167, 100));
    public final Property<Boolean> teamColor = new BooleanProperty("Team Color", true);

    public BedESPModule() {
        super("Bed ESP", "Highlights beds through walls.", ModuleCategory.RENDER);
        this.addProperties(new Property[]{this.highlight, this.color, this.teamColor});
    }

    @Subscribe
    private void onRender3D(Render3DEvent event) {
        if (mc.field_1687 == null || mc.field_1724 == null) return;

        int range = 20;
        class_2338 playerPos = mc.field_1724.method_24515();

        for (int x = -range; x <= range; x++) {
            for (int y = -range; y <= range; y++) {
                for (int z = -range; z <= range; z++) {
                    class_2338 pos = playerPos.method_10069(x, y, z);
                    class_2680 state = mc.field_1687.method_8320(pos);

                    if (state.method_26204() instanceof class_2244) {
                        if (!state.method_11654(class_2244.field_9967).name().equals("HEAD")) continue;

                        class_2350 facing = state.method_11654(class_2383.field_11177);
                        Color drawColor = color.getValue();

                        if (teamColor.getValue()) {
                            class_124 fmt = getBedTeamColor(pos);
                            if (fmt != null) {
                                drawColor = teamFormatToColor(fmt, 100);
                            }
                        }

                        double minX = pos.method_10263() + Math.min(facing.method_10148(), 0);
                        double minY = pos.method_10264();
                        double minZ = pos.method_10260() + Math.min(facing.method_10165(), 0);
                        
                        double maxX = 1.0 + Math.abs(facing.method_10148());
                        double maxY = 0.5625;
                        double maxZ = 1.0 + Math.abs(facing.method_10165());

                        class_243 cameraPos = ((CameraAccessor) mc.field_1773.method_19418()).getPos();
                        Render3DUtil.drawBox(event.getPoseStack(), minX - cameraPos.field_1352, minY - cameraPos.field_1351, minZ - cameraPos.field_1350, (minX + maxX) - cameraPos.field_1352, (minY + maxY) - cameraPos.field_1351, (minZ + maxZ) - cameraPos.field_1350, drawColor);
                    }
                }
            }
        }
    }

    private class_124 getBedTeamColor(class_2338 pos) {
        if (mc.field_1687 == null) return null;
        class_269 board = mc.field_1687.method_8428();
        if (board == null) return null;

        class_746 self = mc.field_1724;
        if (self != null) {
            class_268 selfTeam = board.method_1171(self.method_5477().getString());
            if (selfTeam != null) {
                double dist = Math.sqrt(pos.method_10262(self.method_23317(), self.method_23318(), self.method_23321()));
                if (dist < 20) return selfTeam.method_1143();
            }
        }

        for (class_746 p : mc.field_1687.method_18456()) {
            class_268 team = board.method_1171(p.method_5477().getString());
            if (team == null) continue;

            double dist = Math.sqrt(pos.method_10262(p.method_23317(), p.method_23318(), p.method_23321()));
            if (dist < 16) return team.method_1143();
        }
        return null;
    }

    private Color teamFormatToColor(class_124 fmt, int alpha) {
        if (fmt == null) return color.getValue();
        return switch (fmt) {
            case field_1079 -> new Color(255, 85, 85, alpha);
            case field_1075 -> new Color(85, 85, 255, alpha);
            case field_1067 -> new Color(85, 255, 85, alpha);
            case field_1054 -> new Color(255, 255, 85, alpha);
            case field_1061 -> new Color(85, 255, 255, alpha);
            case field_1078 -> new Color(255, 85, 255, alpha);
            case field_1070 -> new Color(240, 240, 240, alpha);
            case field_1068 -> new Color(170, 170, 170, alpha);
            case field_1060 -> new Color(170, 0, 0, alpha);
            case field_1076 -> new Color(0, 0, 170, alpha);
            case field_1059 -> new Color(0, 170, 0, alpha);
            case field_1065 -> new Color(0, 170, 170, alpha);
            case field_1077 -> new Color(170, 0, 170, alpha);
            case field_1073 -> new Color(255, 170, 0, alpha);
            case field_1064 -> new Color(85, 85, 85, alpha);
            default -> color.getValue();
        };
    }
}

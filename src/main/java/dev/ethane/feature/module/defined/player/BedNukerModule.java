package dev.ethane.feature.module.defined.player;

import dev.ethane.event.defined.game.PreGameTickEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.helper.impl.player.rotation.RotationHelper;
import dev.ethane.feature.helper.impl.player.rotation.model.impl.AdaptiveRotationModel;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.BooleanProperty;
import dev.ethane.feature.module.property.impl.NumberProperty;
import dev.ethane.feature.module.property.impl.mode.ModeProperty;
import dev.ethane.utils.math.MathUtil;
import net.minecraft.class_2244; // BedBlock
import net.minecraft.class_2338; // BlockPos
import net.minecraft.class_2350; // Direction
import net.minecraft.class_2680; // BlockState
import net.minecraft.class_1268; // Hand
import net.minecraft.class_243; // Vec3d
import net.minecraft.class_241; // Rotation (Vec2f)

public class BedNukerModule extends Module {
    private final ModeProperty<Mode> mode = new ModeProperty<>("Mode", this, Mode.HYPIXEL);
    private final Property<Boolean> whitelist = new BooleanProperty("Whitelist", true);
    private final Property<Boolean> noKillAura = new BooleanProperty("No KillAura", true);
    private final Property<Double> range = new NumberProperty("Range", 4.5, 1.0, 6.0, 0.1);
    private final Property<Double> delay = new NumberProperty("Delay", 0.0, 0.0, 20.0, 1.0);

    private class_2338 currentTarget = null;
    private int delayTicks = 0;

    public BedNukerModule() {
        super("BedNuker", "Breaks beds automatically.", ModuleCategory.PLAYER);
        this.addProperties(new Property[]{this.mode, this.whitelist, this.noKillAura, this.range, this.delay});
    }

    @Subscribe
    private void onTick(PreGameTickEvent event) {
        if (mc.field_1724 == null || mc.field_1687 == null) return;

        if (delayTicks > 0) {
            delayTicks--;
            return;
        }

        currentTarget = findTarget();

        if (currentTarget != null) {
            class_243 vec = new class_243(currentTarget.method_10263() + 0.5, currentTarget.method_10264() + 0.5, currentTarget.method_10260() + 0.5);
            class_241 rotation = MathUtil.getRotations(mc.field_1724.method_33571(), vec);
            RotationHelper.getHandler().rotate(rotation, new AdaptiveRotationModel());

            // Break block
            if (mc.field_1761.method_2910(currentTarget, class_2350.field_11036)) {
                mc.field_1724.method_6104(class_1268.field_5808);
                mc.field_1761.method_2902(currentTarget, class_2350.field_11036);
            }
            
            delayTicks = delay.getValue().intValue();
        }
    }

    private class_2338 findTarget() {
        class_2338 playerPos = mc.field_1724.method_24515();
        double r = range.getValue();
        int ir = (int) Math.ceil(r);

        for (int x = -ir; x <= ir; x++) {
            for (int y = -ir; y <= ir; y++) {
                for (int z = -ir; z <= ir; z++) {
                    class_2338 pos = playerPos.method_10069(x, y, z);
                    class_243 blockCenter = new class_243(pos.method_10263() + 0.5, pos.method_10264() + 0.5, pos.method_10260() + 0.5);
                    if (mc.field_1724.method_33571().method_1025(blockCenter) > r * r)
                        continue;

                    class_2680 state = mc.field_1687.method_8320(pos);
                    if (state.method_26204() instanceof class_2244) {
                        return pos;
                    }
                }
            }
        }
        return null;
    }

    public enum Mode { VANILLA, HYPIXEL }
}

package dev.ethane.feature.module.defined.movement;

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
import net.minecraft.class_1268; // Hand
import net.minecraft.class_2338; // BlockPos
import net.minecraft.class_2350; // Direction
import net.minecraft.class_241; // Rotation
import net.minecraft.class_243; // Vec3d
import net.minecraft.class_3965; // BlockHitResult
import net.minecraft.class_5498; // Perspective

public class ScaffoldModule extends Module {
    private final Property<Boolean> movingBackwards = new BooleanProperty("Moving Backwards", false);
    private final Property<Boolean> rightClickOnly = new BooleanProperty("Right Click Only", false);
    private final Property<Double> blockReach = new NumberProperty("Block Reach", 4.5, 2.0, 6.0, 0.1);
    private final ModeProperty<TowerMode> towerMode = new ModeProperty<>("Tower Mode", this, TowerMode.VANILLA);
    private final Property<Boolean> keepY = new BooleanProperty("Keep Y", true);
    private final Property<Boolean> autoF5 = new BooleanProperty("Auto F5", true);

    private class_5498 previousPerspective = null;
    private double lastY = 0;

    public ScaffoldModule() {
        super("Scaffold", "Automatically places blocks under you.", ModuleCategory.MOVEMENT);
        this.addProperties(new Property[]{
            this.movingBackwards, this.rightClickOnly,
            this.blockReach, this.towerMode, this.keepY,
            this.autoF5
        });
    }

    @Subscribe
    private void onTick(PreGameTickEvent event) {
        if (mc.field_1724 == null || mc.field_1687 == null) return;

        if (movingBackwards.getValue() && !mc.field_1690.field_1881.method_1434()) return;
        if (rightClickOnly.getValue() && !mc.field_1690.field_1886.method_1434()) return;

        if (mc.field_1724.method_24828()) { // onGround
            lastY = mc.field_1724.method_23318(); // getY
        }

        class_2338 pos = mc.field_1724.method_24515().method_10074(); // down
        if (keepY.getValue() && !mc.field_1724.method_24828()) {
            pos = new class_2338((int)Math.floor(mc.field_1724.method_23317()), (int)Math.floor(lastY) - 1, (int)Math.floor(mc.field_1724.method_23321()));
        }

        if (mc.field_1687.method_22347(pos)) { // isAir
            placeBlock(pos);
        }

        if (towerMode.getValue() != TowerMode.NONE && mc.field_1690.field_1903.method_1434()) { // jumpKey isPressed
            if (towerMode.getValue() == TowerMode.VANILLA) {
                mc.field_1724.method_18799(new class_243(0, 0.42, 0)); // setVelocity
            }
        }
    }

    private void placeBlock(class_2338 pos) {
        for (class_2350 facing : class_2350.values()) {
            class_2338 neighbor = pos.method_10093(facing);
            if (!mc.field_1687.method_22347(neighbor)) {
                class_243 vec = new class_243(neighbor.method_10263() + 0.5, neighbor.method_10264() + 0.5, neighbor.method_10260() + 0.5);
                class_241 rotation = MathUtil.getRotations(mc.field_1724.method_33571(), vec);
                RotationHelper.getHandler().rotate(rotation, new AdaptiveRotationModel());

                mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, new class_3965(vec, facing.method_10153(), neighbor, false));
                mc.field_1724.method_6104(class_1268.field_5808); // swingHand
                break;
            }
        }
    }

    @Override
    protected void onEnable() {
        if (mc.field_1724 != null) {
            lastY = mc.field_1724.method_23318();
            if (autoF5.getValue()) {
                previousPerspective = mc.field_1690.method_31044();
                mc.field_1690.method_31043(class_5498.values()[1]); // Third person back
            }
        }
        super.onEnable();
    }

    @Override
    protected void onDisable() {
        if (mc.field_1724 != null && autoF5.getValue() && previousPerspective != null) {
            mc.field_1690.method_31043(previousPerspective);
        }
        super.onDisable();
    }

    public enum TowerMode { NONE, LEGIT, VANILLA }
}

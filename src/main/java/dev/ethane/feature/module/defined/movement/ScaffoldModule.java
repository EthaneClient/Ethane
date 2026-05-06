package dev.ethane.feature.module.defined.movement;

import dev.ethane.event.defined.game.PreGameTickEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.BooleanProperty;
import dev.ethane.feature.module.property.impl.NumberProperty;
import dev.ethane.feature.module.property.impl.mode.ModeProperty;
import dev.ethane.utils.math.MathUtil;
import net.minecraft.class_1268;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_239;
import net.minecraft.class_3965;
import net.minecraft.class_243;
import net.minecraft.class_1792;
import net.minecraft.class_1747;
import net.minecraft.class_1799;

public class ScaffoldModule extends Module {
    // Conditions
    private final Property<Boolean> blocksOnly = new BooleanProperty("Blocks Only", false);
    private final Property<Boolean> movingBackwards = new BooleanProperty("Moving Backwards", false);
    private final Property<Boolean> rightClickOnly = new BooleanProperty("Right Click Only", false);
    
    // Basics
    private final Property<Double> blockReach = new NumberProperty("Block Reach", 4.5, 2.0, 6.0, 0.1);
    private final Property<Boolean> useLargestStack = new BooleanProperty("Largest Stack", false);
    
    // Tower
    private final ModeProperty<TowerMode> towerMode = new ModeProperty<>("Tower Mode", this, TowerMode.LEGIT);
    private final Property<Boolean> keepY = new BooleanProperty("Keep Y", true);
    
    // Visuals
    private final Property<Boolean> autoF5 = new BooleanProperty("Auto F5", true);
    private final Property<Boolean> showTargetBlock = new BooleanProperty("Show Target", true);

    private int previousPerspective = 0;
    private double lastY = 0;

    public ScaffoldModule() {
        super("Scaffold", "Automatically places blocks under you.", ModuleCategory.MOVEMENT);
        this.addProperties(new Property[]{
            this.blocksOnly, this.movingBackwards, this.rightClickOnly,
            this.blockReach, this.useLargestStack,
            this.towerMode, this.keepY,
            this.autoF5, this.showTargetBlock
        });
    }

    @Subscribe
    private void onTick(PreGameTickEvent event) {
        if (mc.field_1724 == null || mc.field_1687 == null) return;

        if (blocksOnly.getValue() && !(mc.field_1724.method_6047().method_7909() instanceof class_1747)) return;
        if (movingBackwards.getValue() && !mc.field_1690.field_1881.method_1434()) return;
        if (rightClickOnly.getValue() && !mc.field_1690.field_1886.method_1434()) return;

        if (mc.field_1724.method_24828()) {
            lastY = mc.field_1724.method_23318();
        }

        class_2338 pos = mc.field_1724.method_24515().method_10087(1);
        if (keepY.getValue() && !mc.field_1724.method_24828()) {
            pos = new class_2338((int)mc.field_1724.method_23317(), (int)lastY - 1, (int)mc.field_1724.method_23321());
        }

        if (mc.field_1687.method_22347(pos)) {
            placeBlock(pos);
        }

        if (towerMode.getValue() != TowerMode.NONE && mc.field_1690.field_1903.method_1434()) {
            if (towerMode.getValue() == TowerMode.VANILLA) {
                mc.field_1724.method_18799(new class_243(0, 0.42, 0));
            }
        }
    }

    private void placeBlock(class_2338 pos) {
        // Basic placement logic for now
        for (class_2350 facing : class_2350.values()) {
            class_2338 neighbor = pos.method_10093(facing);
            if (!mc.field_1687.method_22347(neighbor)) {
                mc.field_1761.method_2896(mc.field_1724, mc.field_1268.field_5808, new class_3965(new class_243(pos.method_10263(), pos.method_10264(), pos.method_10260()), facing.method_10153(), pos, false));
                mc.field_1724.method_6104(class_1268.field_5808);
                break;
            }
        }
    }

    @Override
    protected void onEnable() {
        if (mc.field_1724 != null) {
            lastY = mc.field_1724.method_23318();
            if (autoF5.getValue()) {
                previousPerspective = mc.field_1690.field_1821.method_31035();
                mc.field_1690.field_1821.method_31036(1);
            }
        }
        super.onEnable();
    }

    @Override
    protected void onDisable() {
        if (mc.field_1724 != null && autoF5.getValue()) {
            mc.field_1690.field_1821.method_31036(previousPerspective);
        }
        super.onDisable();
    }

    public enum TowerMode { NONE, LEGIT, VANILLA }
}

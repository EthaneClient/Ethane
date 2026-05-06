package dev.ethane.feature.module.defined.combat;

import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.NumberProperty;

public class ReachModule extends Module {

    private final Property<Double> attackReach = new NumberProperty("Attack Reach", 3.0, 3.0, 6.0, 0.1);
    private final Property<Double> blockReach = new NumberProperty("Block Reach", 4.5, 4.5, 10.0, 0.1);

    public ReachModule() {
        super("Reach", "Extend your arms in order to reach higher branches", ModuleCategory.COMBAT);
        this.addProperties(this.attackReach, this.blockReach);
    }

    public double getAttackReach() {
        return this.attackReach.getValue();
    }

    public double getBlockReach() {
        return this.blockReach.getValue();
    }
}

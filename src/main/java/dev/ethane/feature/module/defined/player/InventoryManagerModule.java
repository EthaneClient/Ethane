package dev.ethane.feature.module.defined.player;

import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.BooleanProperty;
import dev.ethane.feature.module.property.impl.NumberProperty;

public class InventoryManagerModule extends Module {
    private final Property<Double> ticksBeforeFirst = new NumberProperty("First Delay", 8.0, 0.0, 20.0, 1.0);
    private final Property<Double> ticksBetweenItems = new NumberProperty("Item Delay", 4.0, 0.0, 20.0, 1.0);
    private final Property<Boolean> autoClose = new BooleanProperty("Auto Close", true);
    private final Property<Boolean> throwJunk = new BooleanProperty("Throw Junk", false);

    public InventoryManagerModule() {
        super("Inventory Manager", "Sorts your inventory.", ModuleCategory.PLAYER);
        this.addProperties(new Property[]{this.ticksBeforeFirst, this.ticksBetweenItems, this.autoClose, this.throwJunk});
    }
}

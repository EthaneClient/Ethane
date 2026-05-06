package dev.ethane.feature.module.defined.player;

import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.BooleanProperty;
import dev.ethane.feature.module.property.impl.NumberProperty;
import dev.ethane.feature.module.property.impl.mode.ModeProperty;

public class ChestStealerModule extends Module {
    private final Property<Double> delay = new NumberProperty("Delay", 50.0, 0.0, 500.0, 10.0);
    private final ModeProperty<StealMode> mode = new ModeProperty<>("Mode", this, StealMode.SHIFT_CLICK);
    private final Property<Boolean> autoClose = new BooleanProperty("Auto Close", true);

    public ChestStealerModule() {
        super("ChestStealer", "Steals items from chests.", ModuleCategory.PLAYER);
        this.addProperties(new Property[]{this.delay, this.mode, this.autoClose});
    }

    public enum StealMode { SHIFT_CLICK, THROW_ALL }
}

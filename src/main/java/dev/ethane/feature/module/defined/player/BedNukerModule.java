package dev.ethane.feature.module.defined.player;

import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.BooleanProperty;
import dev.ethane.feature.module.property.impl.NumberProperty;
import dev.ethane.feature.module.property.impl.mode.ModeProperty;

public class BedNukerModule extends Module {
    private final ModeProperty<Mode> mode = new ModeProperty<>("Mode", this, Mode.HYPIXEL);
    private final Property<Boolean> whitelist = new BooleanProperty("Whitelist", true);
    private final Property<Boolean> noKillAura = new BooleanProperty("No KillAura", true);
    private final Property<Double> delay = new NumberProperty("Delay", 5.0, 0.0, 20.0, 1.0);

    public BedNukerModule() {
        super("BedNuker", "Breaks beds automatically.", ModuleCategory.PLAYER);
        this.addProperties(new Property[]{this.mode, this.whitelist, this.noKillAura, this.delay});
    }

    public enum Mode { VANILLA, HYPIXEL }
}

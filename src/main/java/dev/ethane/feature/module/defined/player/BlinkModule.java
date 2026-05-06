package dev.ethane.feature.module.defined.player;

import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.BooleanProperty;

public class BlinkModule extends Module {
    public final Property<Boolean> outgoing = new BooleanProperty("Outgoing", true);
    public final Property<Boolean> incoming = new BooleanProperty("Incoming", true);

    public BlinkModule() {
        super("Blink", "Simulates network lag.", ModuleCategory.PLAYER);
        this.addProperties(new Property[]{this.outgoing, this.incoming});
    }
}

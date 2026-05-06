package dev.ethane.feature.module.defined.render;

import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.BooleanProperty;
import dev.ethane.feature.module.property.impl.NumberProperty;

public class NoRenderModule extends Module {
    public final Property<Boolean> fire = new BooleanProperty("Fire", true);
    public final Property<Boolean> blindness = new BooleanProperty("Blindness", true);
    public final Property<Boolean> nausea = new BooleanProperty("Nausea", true);
    public final Property<Boolean> invisibles = new BooleanProperty("Invisibles", true);

    public NoRenderModule() {
        super("No Render", "Disables various rendering effects.", ModuleCategory.RENDER);
        this.addProperties(new Property[]{this.fire, this.blindness, this.nausea, this.invisibles});
    }
}

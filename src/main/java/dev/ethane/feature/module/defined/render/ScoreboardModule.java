package dev.ethane.feature.module.defined.render;

import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.BooleanProperty;

public class ScoreboardModule extends Module {
    public final Property<Boolean> hide = new BooleanProperty("Hide", false);

    public ScoreboardModule() {
        super("Scoreboard", "Modify the in-game scoreboard.", ModuleCategory.RENDER);
        this.addProperties(new Property[]{this.hide});
    }
}

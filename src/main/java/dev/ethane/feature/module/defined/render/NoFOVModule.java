package dev.ethane.feature.module.defined.render;

import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;

public class NoFOVModule extends Module {
    public NoFOVModule() {
        super("No FOV", "Disables FOV multipliers.", ModuleCategory.RENDER);
    }
}

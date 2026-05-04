package dev.dv4dclient.client.module.impl.combat;

import dev.dv4dclient.client.module.Module;
import dev.dv4dclient.client.module.ModuleCategory;
import dev.dv4dclient.client.module.property.impl.NumberProperty;
import lombok.Getter;

@Getter
public class ReachModule extends Module {
    private final NumberProperty entityInteractionRange = new NumberProperty("Entity interaction range", 3, 3, 6, 0.05),
            blockInteractionRange = new NumberProperty("Block interaction range", 4.5, 4.5, 6, 0.05);

    public ReachModule() {
        super("Reach", ModuleCategory.COMBAT);

        this.addProperties(entityInteractionRange, blockInteractionRange);
    }
}

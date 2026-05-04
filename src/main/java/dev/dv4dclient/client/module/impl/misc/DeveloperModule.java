package dev.dv4dclient.client.module.impl.misc;

import dev.dv4dclient.client.module.Module;
import dev.dv4dclient.client.module.ModuleCategory;
import dev.dv4dclient.client.module.property.impl.BooleanProperty;
import dev.dv4dclient.client.module.property.impl.NumberProperty;
import net.minecraft.text.Text;

public class DeveloperModule extends Module {
    private final BooleanProperty exampleProperty = new BooleanProperty("Example Boolean property", false);
    private final NumberProperty numberProperty = new NumberProperty("Example Number property", 4.0, 0.0, 10.0, 0.5);

    public DeveloperModule() {
        super("Developer", ModuleCategory.MISC);

        this.addProperties(exampleProperty, numberProperty);
    }

    @Override
    protected void onEnable() {
        assert mc.player != null;
        mc.player.sendMessage(Text.of(exampleProperty.getValue() + " " + numberProperty.getValue()), false);
    }
}

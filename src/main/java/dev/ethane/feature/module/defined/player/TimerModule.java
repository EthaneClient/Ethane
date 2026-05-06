package dev.ethane.feature.module.defined.player;

import dev.ethane.event.defined.game.PreGameTickEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.NumberProperty;

public class TimerModule extends Module {
    private final Property<Double> speed = new NumberProperty("Speed", 1.0, 0.1, 10.0, 0.1);

    public TimerModule() {
        super("Timer", "Changes the game speed.", ModuleCategory.PLAYER);
        this.addProperties(new Property[]{this.speed});
    }

    @Subscribe
    private void onTick(PreGameTickEvent event) {
        if (mc.field_1724 != null) {
            // Logic to set timer speed would go here, usually via mixin or direct access
        }
    }
}

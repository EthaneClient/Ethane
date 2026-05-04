package dev.dv4dclient.client.module.impl.movement.noSlowdown.impl;

import dev.dv4dclient.client.module.impl.movement.noSlowdown.NoSlowdownModule;
import dev.dv4dclient.client.module.property.impl.mode.ModuleMode;
import dev.dv4dclient.event.impl.game.SlowdownEvent;
import dev.dv4dclient.event.subscriber.Subscribe;

public final class VanillaNoSlowdown extends ModuleMode<NoSlowdownModule> {
    public VanillaNoSlowdown(final NoSlowdownModule module) {
        super(module);
    }

    @Subscribe
    public void onSlowdown(final SlowdownEvent event) {
        event.cancel();
    }

    @Override
    public Enum<?> getEnumValue() {
        return NoSlowdownModule.Mode.VANILLA;
    }
}

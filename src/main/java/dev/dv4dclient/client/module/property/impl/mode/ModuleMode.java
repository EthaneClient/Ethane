package dev.dv4dclient.client.module.property.impl.mode;

import dev.dv4dclient.client.module.Module;
import dev.dv4dclient.event.EventCaller;
import dev.dv4dclient.event.subscriber.IEventSubscriber;
import dev.dv4dclient.utility.interfaces.IMinecraft;
import lombok.Getter;

public abstract class ModuleMode<T extends Module> implements IEventSubscriber, IMinecraft {

    protected @Getter T module;

    private boolean enabled;

    protected ModuleMode(final T module) {
        this.module = module;
        EventCaller.subscribe(this);
    }

    public void onEnable() {
        if (module.getActiveMode() == this) {
            enabled = true;
        }
    }

    public void onDisable() {
        if (module.getActiveMode() == this) {
            enabled = false;
        }
    }

    @Override
    public boolean handleEvents() {
        return enabled;
    }

    public abstract Enum<?> getEnumValue();
}

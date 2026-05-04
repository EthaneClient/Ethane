package dev.dv4dclient.client.module.property.impl;

import dev.dv4dclient.client.module.property.Property;
import dev.dv4dclient.client.module.property.impl.mode.ModuleMode;

public final class BooleanProperty extends Property<Boolean> {
    public BooleanProperty(final String name, final boolean value) {
        super(name);

        this.setValue(value);
    }

    public BooleanProperty(final String name, final ModuleMode<?> parent, final boolean value) {
        super(name, parent);

        setValue(value);
    }

    public void toggle() {
        this.setValue(!this.getValue());
    }

    @Override
    public void applyValue(Object propertyValue) {
        setValue(Boolean.parseBoolean(String.valueOf(propertyValue)));
    }
}

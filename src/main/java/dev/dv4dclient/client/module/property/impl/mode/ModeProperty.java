package dev.dv4dclient.client.module.property.impl.mode;

import dev.dv4dclient.client.module.Module;
import dev.dv4dclient.client.module.property.Property;
import lombok.Getter;

public final class ModeProperty<T extends Enum<T>> extends Property<T> {

    @Getter
    private final T[] values;
    private Module module;

    public ModeProperty(final String name, final T value) {
        super(name);
        setValue(value);
        this.values = getEnumConstants();
    }

    public ModeProperty(final String name, final T value, final T[] values) {
        super(name);
        setValue(value);
        this.values = values;
    }

    public ModeProperty(final String name, final ModuleMode<?> parent, final T value) {
        super(name, parent);
        setValue(value);
        this.values = getEnumConstants();
    }

    public ModeProperty(final String name, final Module module, final T value) {
        super(name);
        setValue(value);
        this.values = getEnumConstants();
        this.module = module;
        module.setModeProperty(this);
    }

    @SuppressWarnings("unchecked")
    private T[] getEnumConstants() {
        return (T[]) getValue().getClass().getEnumConstants();
    }

    public void setValueOrdinal(final int value) {
        if (module != null && module.isEnabled()) {
            module.getModuleModeList().forEach(ModuleMode::onDisable);
        }
        setValue(values[value]);
        if (module != null) {
            for (final ModuleMode<?> mode : module.getModuleModeList()) {
                if (mode.getEnumValue().ordinal() == value && module.isEnabled()) {
                    mode.onEnable();
                    break;
                }
            }
        }
    }

    public void cycle(final boolean forwards) {
        final int currentIndex = getValue().ordinal();
        final int nextIndex = (currentIndex + (forwards ? 1 : values.length - 1)) % values.length;
        setValueOrdinal(nextIndex);
    }

    public boolean is(final T value) {
        return getValue() == value;
    }

    @Override
    public void applyValue(Object propertyValue) {
        if (propertyValue instanceof String valueString) {
            for (T possibleValue : values) {
                if (possibleValue.name().equals(valueString)) {
                    setValueOrdinal(possibleValue.ordinal());
                    break;
                }
            }
        }
    }
}

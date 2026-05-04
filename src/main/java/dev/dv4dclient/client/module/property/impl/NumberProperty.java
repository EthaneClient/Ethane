package dev.dv4dclient.client.module.property.impl;

import dev.dv4dclient.client.module.property.Property;
import dev.dv4dclient.client.module.property.impl.mode.ModuleMode;
import dev.dv4dclient.utility.misc.MathUtil;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class NumberProperty extends Property<Double> {
    private final Double minValue, maxValue, increment;
    private String suffix;

    public NumberProperty(final String name, final double defaultValue, final double minValue, final double maxValue, final double increment) {
        super(name);

        this.minValue = minValue;
        this.maxValue = maxValue;
        this.increment = increment;

        setValue(defaultValue);
    }

    public NumberProperty(final String name, final ModuleMode<?> parent, final double defaultValue, final double minValue, final double maxValue, final double increment) {
        super(name, parent);

        this.minValue = minValue;
        this.maxValue = maxValue;
        this.increment = increment;

        setValue(defaultValue);
    }

    public NumberProperty(final String name, final String suffix, final double defaultValue, final double minValue, final double maxValue, final double increment) {
        this(name, defaultValue, minValue, maxValue, increment);

        this.suffix = suffix;
    }

    public NumberProperty(final String name, final String suffix, final ModuleMode<?> parent, final double defaultValue, final double minValue, final double maxValue, final double increment) {
        this(name, parent, defaultValue, minValue, maxValue, increment);

        this.suffix = suffix;
    }

    @Override
    public void setValue(@NotNull Double value) {
        super.setValue(MathUtil.roundAndClamp(value, this.minValue, this.maxValue, this.increment).doubleValue());
    }

    @Override
    public void applyValue(Object propertyValue) {
        setValue(Double.parseDouble(String.valueOf(propertyValue)));
    }
}

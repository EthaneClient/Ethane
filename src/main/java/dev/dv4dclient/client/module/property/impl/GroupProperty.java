package dev.dv4dclient.client.module.property.impl;

import dev.dv4dclient.client.module.property.IPropertyProvider;
import dev.dv4dclient.client.module.property.Property;
import com.google.gson.internal.LinkedTreeMap;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;

public final class GroupProperty extends Property<List<Property<?>>> implements IPropertyProvider {
    public final BooleanSupplier enabledSupplier;

    public GroupProperty(final String name, final BooleanSupplier enabledSupplier, final Property<?>... children) {
        super(name);
        this.enabledSupplier = enabledSupplier;
        setValue(Arrays.stream(children).filter(Objects::nonNull).toList());
    }

    public GroupProperty(final String name, final Property<?>... children) {
        this(name, null, children);
    }

    @Override
    public List<Property<?>> getProperties() {
        return getValue();
    }

    @Override
    public void applyValue(Object propertyValue) {
        if (propertyValue instanceof List<?> groupValues) {
            for (Object jsonGroupPropObj : groupValues) {
                final LinkedTreeMap<?, ?> jsonGroupProp = (LinkedTreeMap<?, ?>) jsonGroupPropObj;
                final String groupName = (String) jsonGroupProp.get("name");
                final Object groupValue = jsonGroupProp.get("value");

                for (Property<?> clientGroupProp : getProperties()) {
                    if (groupName.equals(clientGroupProp.getName())) {
                        clientGroupProp.applyValue(groupValue);
                    }
                }
            }
        }
    }
}

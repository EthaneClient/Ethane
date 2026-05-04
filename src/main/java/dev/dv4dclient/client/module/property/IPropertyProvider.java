package dev.dv4dclient.client.module.property;

import java.util.List;

public interface IPropertyProvider {
    List<Property<?>> getProperties();
}

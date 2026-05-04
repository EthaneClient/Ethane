package dev.dv4dclient.client.module.property;

import dev.dv4dclient.client.module.Module;
import dev.dv4dclient.client.module.property.impl.mode.ModeProperty;
import dev.dv4dclient.client.module.property.impl.mode.ModuleMode;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.mojang.logging.LogUtils;
import lombok.Getter;
import lombok.Setter;

@Getter
public class Property<T> {
    private final String name;

    @Expose @SerializedName("name")
    private String id;

    @Expose @SerializedName("value")
    private @Setter T value;

    protected Property(final String name) {
        this.name = name;
        this.id = name;
    }

    protected Property(final String name, final ModuleMode<?> parent) {
        this.name = name;
        this.id = name;
        final Module module = parent.getModule();
        final ModeProperty<?> modeProperty = module.getModeProperty();
        if (modeProperty == null) {
            LogUtils.getLogger().error("{} does not have a mode property.", module.getName());
            return;
        }
        for (final Enum<?> e : modeProperty.getValues()) {
            if (e.equals(parent.getEnumValue())) {
                module.addProperties(this);
                break;
            }
        }
    }

    public void applyValue(final Object propertyValue) {
    }
}

package dev.dv4dclient.client.module;

import dev.dv4dclient.client.module.binding.IBindable;
import dev.dv4dclient.client.module.property.IPropertyProvider;
import dev.dv4dclient.client.module.property.Property;
import dev.dv4dclient.client.module.property.impl.mode.ModeProperty;
import dev.dv4dclient.client.module.property.impl.mode.ModuleMode;
import dev.dv4dclient.event.EventCaller;
import dev.dv4dclient.event.subscriber.IEventSubscriber;
import dev.dv4dclient.utility.animation.Translate;
import dev.dv4dclient.utility.interfaces.IMinecraft;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;

import java.util.*;



@Getter
public abstract class Module implements IBindable, IEventSubscriber, IMinecraft, IPropertyProvider {
    private final String name;

    @Expose @SerializedName("name")
    private final String id;

    private final ModuleCategory category;

    @Expose @SerializedName("enabled")
    private boolean enabled;

    @Expose @SerializedName("properties")
    private final List<Property<?>> propertyList = new ArrayList<>();

    private final List<ModuleMode<?>> moduleModeList = new ArrayList<>();
    private @Setter ModeProperty<?> modeProperty;

    private final Translate translate = new Translate(0, 0);

    protected Module(final String name, final ModuleCategory category) {
        this.name = name;
        this.category = category;
        this.id = name.toLowerCase().replace(' ', '_');

        EventCaller.subscribe(this);
    }

    public final ModuleMode<?> getActiveMode() {
        if (modeProperty == null) return null;
        return moduleModeList.stream()
                .filter(m -> Objects.equals(m.getEnumValue(), modeProperty.getValue()))
                .findFirst()
                .orElse(null);
    }

    public final void setEnabled(final boolean enabled) {
        if (this.enabled == enabled) return;

        this.enabled = enabled;
        if (enabled) {
            this.onEnable();
            Optional.ofNullable(getActiveMode()).ifPresent(ModuleMode::onEnable);
        } else {
            this.onDisable();
            Optional.ofNullable(getActiveMode()).ifPresent(ModuleMode::onDisable);
        }
    }

    public final void toggle() {
        this.setEnabled(!this.enabled);
    }

    protected void onEnable() {}

    protected void onDisable() {}

    public final void addProperties(Property<?>... props) {
        java.util.Arrays.stream(props)
                .filter(Objects::nonNull)
                .forEach(propertyList::add);
    }

    public String getSuffix() {
        return null;
    }

    @SafeVarargs
    public final <T extends Module> void addModuleModes(final ModeProperty<?> modeProperty, final ModuleMode<T>... modes) {
        this.modeProperty = modeProperty;
        Collections.addAll(moduleModeList, modes);
    }

    @Override
    public void onBindingInteraction() {
        this.toggle();
    }

    @Override
    public boolean handleEvents() {
        return enabled;
    }

    @Override
    public List<Property<?>> getProperties() {
        return propertyList;
    }
}

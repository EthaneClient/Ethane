package dev.ethane.feature.module.defined.render;

import dev.ethane.Ethane;
import dev.ethane.click.compact.CompactClickGUI;
import dev.ethane.click.dropdown.DropdownClickGUI;
import dev.ethane.event.defined.render.RenderBloomEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.binding.type.InputType;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.BooleanProperty;
import dev.ethane.feature.module.property.impl.EnumProperty;
import lombok.Generated;

public class ClickGUIModule extends Module {

    public final Property<ClickGUIModule.Sorting> sortingProperty = new EnumProperty<>("Sorting", ClickGUIModule.Sorting.LENGTH);
    public final Property<Boolean> lowerCaseProperty = new BooleanProperty("Lower Case", false);
    public final Property<ClickGUIModule.Style> styleProperty = new EnumProperty<>("Style", ClickGUIModule.Style.DROPDOWN);

    public DropdownClickGUI dropdownClickGUI;
    public CompactClickGUI compactClickGUI;
    public static boolean drawingBloom;

    public ClickGUIModule() {
        super("Click GUI", "Hi", ModuleCategory.RENDER);
        this.addProperties(new Property[]{this.sortingProperty, this.lowerCaseProperty, this.styleProperty});
        Ethane.getInstance().getBindRepository().getBindingService().register(344, this, InputType.KEYBOARD);
    }

    @Override
    protected void onEnable() {
        if (this.mc.field_1724 != null) {
            this.mc.execute(() -> {
                if (this.styleProperty.getValue() == Style.COMPACT) {
                    if (this.compactClickGUI == null) {
                        this.compactClickGUI = new CompactClickGUI();
                    }
                    this.mc.method_1507(this.compactClickGUI);
                } else {
                    if (this.dropdownClickGUI == null) {
                        this.dropdownClickGUI = new DropdownClickGUI();
                    }
                    this.mc.method_1507(this.dropdownClickGUI);
                }
            });
        }
    }

    @Override
    protected void onDisable() {
        if (this.styleProperty.getValue() == Style.COMPACT) {
            if (this.compactClickGUI != null) {
                if (this.mc.field_1755 == this.compactClickGUI) {
                    this.compactClickGUI.exit();
                } else {
                    this.mc.method_1507(null);
                }
            }
        } else {
            if (this.dropdownClickGUI != null) {
                if (this.mc.field_1755 == this.dropdownClickGUI) {
                    this.dropdownClickGUI.exit();
                } else {
                    this.mc.method_1507(null);
                }
            }
        }
    }

    @Subscribe
    private void onRenderBloom(RenderBloomEvent event) {
        if (this.styleProperty.getValue() == Style.COMPACT) {
            if (this.mc.field_1755 == this.compactClickGUI) {
                drawingBloom = true;
                this.compactClickGUI.method_25394(event.getGraphics(), 0, 0, event.getDelta());
                drawingBloom = false;
            }
        } else {
            if (this.mc.field_1755 == this.dropdownClickGUI) {
                drawingBloom = true;
                this.dropdownClickGUI.method_25394(event.getGraphics(), 0, 0, event.getDelta());
                drawingBloom = false;
            }
        }
    }

    public enum Sorting {
        LENGTH("Length"),
        ALPHABETICAL("Alphabetical");

        private final String name;

        @Override
        public String toString() {
            return this.name;
        }

        @Generated
        private Sorting(final String name) {
            this.name = name;
        }
    }

    public enum Style {
        DROPDOWN("Dropdown"),
        COMPACT("Compact");

        private final String name;

        @Override
        public String toString() {
            return this.name;
        }

        @Generated
        private Style(final String name) {
            this.name = name;
        }
    }
}
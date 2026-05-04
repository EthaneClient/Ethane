package dev.dv4dclient.client.screen.imgui;

import dev.dv4dclient.client.Client;
import dev.dv4dclient.client.module.Module;
import dev.dv4dclient.client.module.ModuleCategory;
import dev.dv4dclient.client.module.property.Property;
import dev.dv4dclient.client.module.property.impl.BooleanProperty;
import dev.dv4dclient.client.module.property.impl.ColorProperty;
import dev.dv4dclient.client.module.property.impl.GroupProperty;
import dev.dv4dclient.client.module.property.impl.NumberProperty;
import dev.dv4dclient.client.module.property.impl.mode.ModeProperty;
import dev.dv4dclient.utility.interfaces.IRenderImGui;
import imgui.ImGui;
import imgui.ImGuiIO;
import imgui.flag.ImGuiColorEditFlags;
import imgui.type.ImBoolean;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.awt.*;

public class ImGuiScreen extends Screen implements IRenderImGui {
    public ImGuiScreen() {
        super(Text.empty());
    }

    private ModuleCategory selectedCategory = ModuleCategory.COMBAT;

    @Override
    public void render(ImGuiIO io) {
        // Center the window on first open
        ImGui.setNextWindowSize(600, 400, imgui.flag.ImGuiCond.FirstUseEver);
        
        if (ImGui.begin("D4vd Client", imgui.flag.ImGuiWindowFlags.NoCollapse)) {
            // Left Side: Categories
            ImGui.beginChild("Categories", 150, 0, true);
            for (ModuleCategory category : ModuleCategory.values()) {
                boolean isSelected = category == selectedCategory;
                if (isSelected) ImGui.pushStyleColor(imgui.flag.ImGuiCol.Button, 0.6f, 0.4f, 1.0f, 1.0f);
                
                if (ImGui.button(category.getName(), 134, 30)) {
                    selectedCategory = category;
                }
                
                if (isSelected) ImGui.popStyleColor();
            }
            ImGui.endChild();

            ImGui.sameLine();

            // Right Side: Modules
            ImGui.beginChild("Modules", 0, 0, true);
            ImGui.textColored(0.6f, 0.4f, 1.0f, 1.0f, selectedCategory.getName().toUpperCase());
            ImGui.separator();
            ImGui.spacing();

            Client.getInstance().getModuleRepository()
                    .getModulesInCategory(selectedCategory)
                    .forEach(this::renderModuleHeader);
            
            ImGui.endChild();
        }
        ImGui.end();
    }

    private void renderModuleHeader(Module module) {
        if (ImGui.collapsingHeader(module.getName())) {
            final ImBoolean enabled = new ImBoolean(module.isEnabled());

            if (ImGui.checkbox("Enabled##" + module.getName(), enabled)) {
                module.setEnabled(enabled.get());
            }

            if (!module.getProperties().isEmpty()) {
                ImGui.separator();
                module.getProperties().forEach(property -> renderProperties(property, module.getName()));
            }
        }
    }

    private void renderProperties(final Property<?> property, String moduleName) {
        switch (property) {
            case BooleanProperty bool -> {
                final ImBoolean value = new ImBoolean(bool.getValue());
                if (ImGui.checkbox(bool.getName() + "##" + moduleName, value)) {
                    bool.setValue(value.get());
                }
            }
            case NumberProperty num -> {
                final float[] value = { num.getValue().floatValue() };
                final float step = num.getIncrement().floatValue();

                if (ImGui.sliderFloat(num.getName() + "##" + moduleName, value, num.getMinValue().floatValue(), num.getMaxValue().floatValue(), "%.2f")) {
                    num.setValue((double) (Math.round(value[0] / step) * step));
                }
            }
            case ModeProperty<?> mode -> renderModePropertyDropdown(mode, moduleName);
            case GroupProperty group -> renderGroupProperty(group, moduleName);
            case ColorProperty color -> renderColorProperty(color, moduleName);
            default -> {}
        }
    }

    private void renderColorProperty(ColorProperty colorProperty, String moduleName) {
        int colorValue = colorProperty.getValue();
        float[] colorArray = {
                ((colorValue >> 16) & 0xFF) / 255.0f,
                ((colorValue >> 8) & 0xFF) / 255.0f,
                (colorValue & 0xFF) / 255.0f,
                ((colorValue >> 24) & 0xFF) / 255.0f
        };

        if (ImGui.colorEdit4(colorProperty.getName() + "##" + moduleName, colorArray, ImGuiColorEditFlags.AlphaPreview)) {
            int newColor = ((int) (colorArray[3] * 255) << 24) |
                    ((int) (colorArray[0] * 255) << 16) |
                    ((int) (colorArray[1] * 255) << 8) |
                    ((int) (colorArray[2] * 255));

            colorProperty.setValue(newColor);

            float[] hsb = Color.RGBtoHSB((int) (colorArray[0] * 255), (int) (colorArray[1] * 255), (int) (colorArray[2] * 255), null);
            colorProperty.setHue(hsb[0]);
            colorProperty.setSaturation(hsb[1]);
            colorProperty.setBrightness(hsb[2]);
        }
    }

    private void renderGroupProperty(GroupProperty groupProperty, String moduleName) {
        if (groupProperty.enabledSupplier != null && !groupProperty.enabledSupplier.getAsBoolean()) return;

        if (ImGui.treeNode(groupProperty.getName() + "##" + moduleName)) {
            groupProperty.getProperties().forEach(prop -> renderProperties(prop, moduleName + "." + groupProperty.getName()));
            ImGui.treePop();
        }
    }

    private <T extends Enum<T>> void renderModePropertyDropdown(ModeProperty<T> modeProperty, String moduleName) {
        T[] values = modeProperty.getValues();
        String[] items = java.util.Arrays.stream(values).map(Object::toString).toArray(String[]::new);
        int currentIndex = modeProperty.getValue().ordinal();
        final imgui.type.ImInt selectedIndex = new imgui.type.ImInt(currentIndex);

        if (ImGui.combo(modeProperty.getName() + "##" + moduleName, selectedIndex, items)) {
            if (selectedIndex.get() != currentIndex) {
                modeProperty.setValueOrdinal(selectedIndex.get());
            }
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}

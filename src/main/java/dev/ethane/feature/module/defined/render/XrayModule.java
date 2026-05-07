package dev.ethane.feature.module.defined.render;

import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import net.minecraft.class_2248;
import net.minecraft.class_2246;

import java.util.HashSet;
import java.util.Set;

public class XrayModule extends Module {
    private final Set<class_2248> xrayBlocks = new HashSet<>();
    private double originalGamma = 1.0;

    public XrayModule() {
        super("X-Ray", "See through blocks to find ores.", ModuleCategory.RENDER);
        setupXrayBlocks();
    }

    private void setupXrayBlocks() {
        xrayBlocks.add(class_2246.field_10022); // diamond_ore
        xrayBlocks.add(class_2246.field_25150); // deepslate_diamond_ore
        xrayBlocks.add(class_2246.field_10411); // emerald_ore
        xrayBlocks.add(class_2246.field_27076); // deepslate_emerald_ore
        xrayBlocks.add(class_2246.field_10037); // gold_ore
        xrayBlocks.add(class_2246.field_27077); // deepslate_gold_ore
        xrayBlocks.add(class_2246.field_10257); // iron_ore
        xrayBlocks.add(class_2246.field_27078); // deepslate_iron_ore
        xrayBlocks.add(class_2246.field_10014); // coal_ore
        xrayBlocks.add(class_2246.field_27075); // deepslate_coal_ore
        xrayBlocks.add(class_2246.field_10330); // lapis_ore
        xrayBlocks.add(class_2246.field_27079); // deepslate_lapis_ore
        xrayBlocks.add(class_2246.field_10057); // redstone_ore
        xrayBlocks.add(class_2246.field_27081); // deepslate_redstone_ore
    }

    public boolean isXrayBlock(class_2248 block) {
        return xrayBlocks.contains(block);
    }

    @Override
    protected void onEnable() {
        if (mc.field_1690 != null) {
            originalGamma = (Double) mc.field_1690.method_42473().method_41753();
            mc.field_1690.method_42473().method_41748(16.0);
        }
        if (mc.field_1769 != null) {
            mc.field_1769.method_3279();
        }
    }

    @Override
    protected void onDisable() {
        if (mc.field_1690 != null) {
            mc.field_1690.method_42473().method_41748(originalGamma);
        }
        if (mc.field_1769 != null) {
            mc.field_1769.method_3279();
        }
    }
}

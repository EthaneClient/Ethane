// ─────────────────────────────────────────────────────────────────────────────
// FILE: CompactBooleanPropertyComponent.java
// Package: dev.ethane.click.compact.components.properties
// ─────────────────────────────────────────────────────────────────────────────
package dev.ethane.click.compact.components.properties;

import dev.aether.builders.Msdf;
import dev.aether.builders.Rectangle;
import dev.aether.builders.paint.MgfxPaint;
import dev.aether.font.MgfxFont;
import dev.aether.font.MgfxFontRepository;
import dev.aether.shader.MgfxContext;
import dev.ethane.Ethane;
import dev.ethane.click.framework.Component;
import dev.ethane.click.framework.Palette;
import dev.ethane.click.framework.PropertyComponent;
import dev.ethane.feature.module.defined.render.ClickGUIModule;
import dev.ethane.feature.module.defined.render.InterfaceModule;
import dev.ethane.feature.module.property.impl.BooleanProperty;
import dev.ethane.utils.misc.SoundUtil;
import dev.ethane.utils.render.ColorUtil;
import dev.ethane.utils.render.animation.Animation;
import dev.ethane.utils.render.animation.Easing;
import net.minecraft.class_11909;

/**
 * Compact boolean toggle — pill switch, same logic as DropdownClickGUI's
 * BooleanPropertyComponent but styled for the compact panel's narrower rows.
 */
public class CompactBooleanPropertyComponent extends PropertyComponent<BooleanProperty> {

    private final Animation toggleAnim = new Animation(Easing.OUT_ELASTIC, 800L);
    private final Animation colorAnim  = new Animation(Easing.SMOOTH, 400L);
    private final String name;
    private final String nameLower;
    private final MgfxFont font;

    public CompactBooleanPropertyComponent(Component parent, BooleanProperty value) {
        super(value);
        this.parent    = parent;
        this.name      = value.getName();
        this.nameLower = value.getName().toLowerCase();
        this.font      = MgfxFontRepository.fetch("product_sans_bold", 6.5F);
    }

    @Override
    public void render(MgfxContext ctx, int mouseX, int mouseY) {
        ClickGUIModule  guiMod = Ethane.getInstance().getModuleRepository().getModule(ClickGUIModule.class);
        InterfaceModule ifm    = Ethane.getInstance().getModuleRepository().getModule(InterfaceModule.class);
        int primary   = ifm.primaryColorProperty.getValue().getRGB();
        int secondary = ifm.secondaryColorProperty.getValue().getRGB();

        toggleAnim.process(getValue().getValue() ? 1.0 : 0.0);
        colorAnim.process(getValue().getValue() ? 1.0 : 0.0);

        // Row bg
        ctx.drawRectangle(Rectangle.builder()
                .xywh(x, y, width, height).radius(3.5f)
                .color(Palette.PROPERTY_BACKGROUND_COLOR));

        // Label
        ctx.drawFont(Msdf.builder()
                .font(font.getFont())
                .text(guiMod.lowerCaseProperty.getValue() ? nameLower : name)
                .xy(x + 3f, y + height / 2f - font.getFont().lineHeight(font.getSize()) / 2f)
                .size(font.getSize()).color(-1));

        // Pill
        float sw = 18f, sh = height - 5f;
        float sx = x + width - sw - 2.5f, sy = y + 2.5f;
        ctx.drawRectangle(Rectangle.builder()
                .xywh(sx, sy, sw, sh).radius(sh / 2f + 0.5f)
                .paint(MgfxPaint.builder().horizontalGradient(
                        ColorUtil.interpolate(Palette.PROPERTY_BACKGROUND_COLOR, primary,   colorAnim.getValue()),
                        ColorUtil.interpolate(Palette.PROPERTY_BACKGROUND_COLOR, secondary, colorAnim.getValue())
                )));

        // Knob
        float knobX = (float)(sx + 9.15f * toggleAnim.getValue()) + 1f;
        float knobY = y + 3f;
        ctx.drawRectangle(Rectangle.builder()
                .xywh(knobX, knobY, 6f, 6f).radius(3.5f)
                .color(ColorUtil.interpolate(Palette.PROPERTY_KNOB_DISABLED_COLOR, -1, colorAnim.getValue())));
    }

    @Override
    public void mouseClicked(class_11909 event) {
        if (isHovered(event.comp_4798(), event.comp_4799()) && event.method_74245() == 0) {
            getValue().toggle();
            SoundUtil.play(getValue().getValue() ? "enable" : "disable");
        }
    }

    @Override
    public float getTotalHeight() { return 12f; }
}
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
import dev.ethane.feature.module.property.impl.NumberProperty;
import dev.ethane.utils.math.MathUtil;
import dev.ethane.utils.render.ColorUtil;
import net.minecraft.class_11909;

import java.text.DecimalFormat;

/**
 * Compact number slider — same logic as NumberPropertyComponent, condensed height.
 */
public class CompactNumberPropertyComponent extends PropertyComponent<NumberProperty> {

    private static final DecimalFormat FMT = new DecimalFormat("0.00");

    private boolean dragging;
    private double  renderProgress;
    private final String  name;
    private final String  nameLower;
    private final MgfxFont font;

    public CompactNumberPropertyComponent(Component parent, NumberProperty value) {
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

        // Row bg
        ctx.drawRectangle(Rectangle.builder()
                .xywh(x, y, width, height).radius(3.5f)
                .color(Palette.PROPERTY_BACKGROUND_COLOR));

        // Label
        ctx.drawFont(Msdf.builder()
                .font(font.getFont())
                .text(guiMod.lowerCaseProperty.getValue() ? nameLower : name)
                .xy(x + 3f, y + 1f).size(font.getSize()).color(-1));

        // Value string
        String valStr = FMT.format(getValue().getValue());
        if (getValue().getSuffix() != null) valStr += " " + getValue().getSuffix();
        float valW = font.getFont().width(valStr, font.getSize());
        ctx.drawFont(Msdf.builder()
                .font(font.getFont()).text(valStr)
                .xy(x + width - valW - 3f, y + 1f)
                .size(font.getSize()).color(Palette.PROPERTY_TEXT_SECONDARY_COLOR));

        // Slider
        float slX = x + 3f, slY = y + 10f, slW = width - 6f, slH = 2.5f;

        double min    = getValue().getMinValue();
        double max    = getValue().getMaxValue();
        double val    = getValue().getValue();
        double range  = max - min;
        double target = (val - min) / range;

        if (dragging) {
            float prog = Math.min(1f, Math.max(0f, (mouseX - slX) / slW));
            double newVal = min + range * prog;
            getValue().setValue(MathUtil.roundAndClamp(newVal, min, max, getValue().getIncrement()).doubleValue());
        }

        renderProgress += (target - renderProgress) * 0.1f;

        // Track
        ctx.drawRectangle(Rectangle.builder()
                .xywh(slX, slY, slW, slH).radius(1.5f)
                .color(ColorUtil.applyOpacity(Palette.PROPERTY_BACKGROUND_COLOR, 2f)));

        // Fill + knob
        if (renderProgress > 0) {
            int startC = ColorUtil.getWaveColor(primary, secondary, slX);
            int endC   = ColorUtil.getWaveColor(primary, secondary, slX + (float)(slW * renderProgress));
            float fillW = (float)(slW * renderProgress);
            if (fillW > 3f) {
                ctx.drawRectangle(Rectangle.builder()
                        .xywh(slX, slY, fillW, slH).radius(1.5f)
                        .paint(MgfxPaint.builder().horizontalGradient(
                                ColorUtil.applyOpacity(startC, 0.6f),
                                ColorUtil.applyOpacity(endC, 0.6f))));
            }
            float kx = slX + 2f + (slW - 4f) * (float) renderProgress;
            float ky = slY + 1.25f;
            ctx.drawRectangle(Rectangle.builder()
                    .xywh(kx - 2f, ky - 2f, 4f, 4f).radius(2.5f)
                    .color(endC));
        }
    }

    @Override
    public void mouseClicked(class_11909 event) {
        if (event.method_74245() == 0) {
            float slX = x + 3f, slY = y + 10f, slW = width - 6f;
            if (isHovered(slX, slY - 3f, slW, 8f, event.comp_4798(), event.comp_4799())) {
                dragging = true;
            }
        }
    }

    @Override
    public void mouseReleased(class_11909 event) {
        if (event.method_74245() == 0) dragging = false;
    }

    @Override
    public float getTotalHeight() { return 15f; }
}
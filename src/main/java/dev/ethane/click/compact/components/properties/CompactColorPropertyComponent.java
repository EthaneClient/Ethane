package dev.ethane.click.compact.components.properties;

import dev.aether.builders.Msdf;
import dev.aether.builders.Rectangle;
import dev.aether.builders.paint.MgfxPaint;
import dev.aether.font.MgfxFont;
import dev.aether.font.MgfxFontRepository;
import dev.aether.shader.MgfxContext;
import dev.ethane.Ethane;
import dev.ethane.click.framework.Component;
import dev.ethane.click.framework.PropertyComponent;
import dev.ethane.feature.module.defined.render.ClickGUIModule;
import dev.ethane.feature.module.property.impl.ColorProperty;
import dev.ethane.utils.render.ColorUtil;
import net.minecraft.class_11909;

import java.awt.Color;

/**
 * Compact colour property — shows a colour swatch that expands to a full HSB picker
 * when clicked. Same drag logic as ColorPropertyComponent, adapted for compact row heights.
 */
public class CompactColorPropertyComponent extends PropertyComponent<ColorProperty> {

    private static final float SB_H   = 40f;
    private static final float HUE_H  = 5f;
    private static final float INSET  = 3f;

    private boolean draggingHue;
    private boolean draggingSB;
    private float   hue;
    private float   renderHue;
    private float   renderSat;
    private float   renderBri;
    private final float[] hsbCache = new float[3];

    private final String   name;
    private final String   nameLower;
    private final MgfxFont font;

    public CompactColorPropertyComponent(Component parent, ColorProperty value) {
        super(value);
        this.parent    = parent;
        this.name      = value.getName();
        this.nameLower = value.getName().toLowerCase();
        this.font      = MgfxFontRepository.fetch("product_sans_bold", 6.5F);

        Color c = value.getValue();
        Color.RGBtoHSB(c.getRed(), c.getGreen(), c.getBlue(), hsbCache);
        hue = renderHue = hsbCache[0];
        renderSat = hsbCache[1];
        renderBri = hsbCache[2];
    }

    @Override
    public void render(MgfxContext ctx, int mouseX, int mouseY) {
        ClickGUIModule guiMod = Ethane.getInstance().getModuleRepository().getModule(ClickGUIModule.class);

        // Collapsed row
        ctx.drawRectangle(Rectangle.builder()
                .xywh(x, y, width, 11f).radius(3.5f)
                .color(0xFF292929));

        ctx.drawFont(Msdf.builder()
                .font(font.getFont())
                .text(guiMod.lowerCaseProperty.getValue() ? nameLower : name)
                .xy(x + 3f, y + 2f).size(font.getSize()).color(-1));

        // Colour swatch
        ctx.drawRectangle(Rectangle.builder()
                .xywh(x + width - 17.5f - 2.5f, y + 1.5f, 17.5f, 8f).radius(4f)
                .color(ColorUtil.applyOpacity(getValue().getValue().getRGB(), 1f)));

        if (expanded) {
            // SB box
            float sbX = x + 2.5f, sbY = y + 15f, sbW = width - 5f;
            Color color = getValue().getValue();
            Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), hsbCache);

            float sbClickW = sbW - INSET * 2;
            float sbClickH = SB_H - INSET * 2;

            if (draggingSB) {
                float ox = Math.max(0, Math.min(sbClickW, mouseX - (sbX + INSET)));
                float oy = Math.max(0, Math.min(sbClickH, mouseY - (sbY + INSET)));
                getValue().setValue(new Color(Color.HSBtoRGB(hue, ox / sbClickW, 1f - oy / sbClickH)));
            }

            // White → hue gradient + black vertical
            ctx.drawRectangle(Rectangle.builder()
                    .xywh(sbX, sbY, sbW, SB_H).radius(6f)
                    .paint(MgfxPaint.builder().horizontalGradient(-1,
                            ColorUtil.applyOpacity(Color.HSBtoRGB(hue, 1f, 1f), 1f))));
            ctx.drawRectangle(Rectangle.builder()
                    .xywh(sbX - 0.25f, sbY - 0.25f, sbW + 0.5f, SB_H + 0.5f).radius(6f)
                    .paint(MgfxPaint.builder().verticalGradient(0x00000000, 0xFF000000)));

            // SB picker dot
            renderSat += (hsbCache[1] - renderSat) * 0.2f;
            renderBri += (hsbCache[2] - renderBri) * 0.2f;
            float pdX = sbX + INSET + renderSat * sbClickW;
            float pdY = sbY + INSET + (1f - renderBri) * sbClickH;
            ctx.drawRectangle(Rectangle.builder().xywh(pdX - 1.0f, pdY - 1.0f, 5.0f, 5.0f).radius(2.0f).color(0xFF000000));
            ctx.drawRectangle(Rectangle.builder().xywh(pdX - 0.5f, pdY - 0.5f, 4.0f, 4.0f).radius(2.0f).color(0xFFFFFFFF));
            ctx.drawRectangle(Rectangle.builder().xywh(pdX + 0.5f, pdY + 0.5f, 2.0f, 2.0f).radius(1.0f).color(getValue().getRGB()));

            // Hue bar
            float hueY = sbY + SB_H + 4f;
            float hueW = width - 5f, hueX = x + 2.5f;

            // Draw rainbow hue bar in 6 segments
            float segW = hueW / 6f;
            int[] rainbow = {0xFFFF0000, 0xFFFFFF00, 0xFF00FF00, 0xFF00FFFF, 0xFF0000FF, 0xFFFF00FF, 0xFFFF0000};
            for (int i = 0; i < 6; i++) {
                ctx.drawRectangle(Rectangle.builder()
                        .xywh(hueX + segW * i, hueY, segW + 0.5f, HUE_H)
                        .paint(MgfxPaint.builder().horizontalGradient(rainbow[i], rainbow[i + 1])));
            }

            if (draggingHue) {
                float ox = Math.max(0, Math.min(hueW, mouseX - hueX));
                hue = ox / hueW;
                getValue().setValue(new Color(Color.HSBtoRGB(hue, hsbCache[1], hsbCache[2])));
            }

            renderHue += (hue - renderHue) * 0.2f;
            float hpX = hueX + renderHue * hueW;
            ctx.drawRectangle(Rectangle.builder().xywh(hpX - 1.0f, hueY - 1.0f, 5.0f, 5.0f).radius(2.0f).color(0xFF000000));
            ctx.drawRectangle(Rectangle.builder().xywh(hpX - 0.5f, hueY - 0.5f, 4.0f, 4.0f).radius(2.0f).color(0xFFFFFFFF));
            ctx.drawRectangle(Rectangle.builder().xywh(hpX + 0.5f, hueY + 0.5f, 2.0f, 2.0f).radius(1.0f).color(getValue().getRGB()));
        }
    }

    @Override
    public void mouseClicked(class_11909 event) {
        float sbX = x + 2.5f, sbY = y + 15f, sbW = width - 5f;
        float hueY = sbY + SB_H + 4f, hueW = width - 5f, hueX = x + 2.5f;

        if (event.method_74245() == 0) {
            if (expanded) {
                if (isHovered(hueX, hueY, hueW, HUE_H, event.comp_4798(), event.comp_4799())) {
                    draggingHue = true;
                } else if (isHovered(sbX, sbY, sbW, SB_H, event.comp_4798(), event.comp_4799())) {
                    draggingSB = true;
                } else if (isHovered(x, y, width, 11.0, event.comp_4798(), event.comp_4799())) {
                    expanded = false;
                }
            } else if (isHovered(x, y, width, 11.0, event.comp_4798(), event.comp_4799())) {
                expanded = true;
            }
        }
    }

    @Override
    public void mouseReleased(class_11909 event) {
        if (event.method_74245() == 0) { draggingHue = false; draggingSB = false; }
    }

    @Override
    public float getTotalHeight() { return expanded ? 67f : 11f; }
}
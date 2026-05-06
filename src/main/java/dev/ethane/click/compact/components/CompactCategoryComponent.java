package dev.ethane.click.compact.components;

import dev.aether.builders.Msdf;
import dev.aether.builders.Rectangle;
import dev.aether.font.MgfxFont;
import dev.aether.font.MgfxFontRepository;
import dev.aether.shader.MgfxContext;
import dev.ethane.Ethane;
import dev.ethane.click.compact.CompactClickGUI;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.defined.render.InterfaceModule;
import dev.ethane.utils.misc.StringUtil;
import dev.ethane.utils.render.ColorUtil;
import dev.ethane.utils.render.animation.Animation;
import dev.ethane.utils.render.animation.DecelerateAnimation;
import dev.ethane.utils.render.animation.Direction;
import dev.ethane.utils.render.animation.SmoothStepAnimation;
import lombok.Generated;

/**
 * A single category row in the compact GUI's left sidebar.
 * Shows a coloured dot, the category name, and highlights when selected or hovered.
 */
public class CompactCategoryComponent {

    private static final float HEIGHT   = 24f;
    private static final float RADIUS   = 4f;

    private final ModuleCategory category;
    private final CompactClickGUI gui;
    private final String name;
    private final MgfxFont font;

    // Hover glow animation
    private final Animation hoverAnim = new SmoothStepAnimation(200, 1.0, Direction.BACKWARDS);
    // Selection indicator (accent bar width)
    private final Animation selectAnim = new DecelerateAnimation(300, 1.0, Direction.BACKWARDS);

    public CompactCategoryComponent(ModuleCategory category, CompactClickGUI gui) {
        this.category = category;
        this.gui      = gui;
        this.font     = MgfxFontRepository.fetch("product_sans_bold", 6.5F);
        this.name     = StringUtil.normalizeEnumName(category.name());
    }

    public void render(MgfxContext ctx, float sideX, float y, float sideW,
                       int mouseX, int mouseY) {
        boolean selected = gui.getSelectedCategory() == category;
        boolean hovered  = mouseX >= sideX && mouseX < sideX + sideW
                && mouseY >= y     && mouseY < y + HEIGHT;

        hoverAnim.setDirection((hovered || selected) ? Direction.FORWARDS : Direction.BACKWARDS);
        selectAnim.setDirection(selected ? Direction.FORWARDS : Direction.BACKWARDS);
        float hoverValue = hoverAnim.getOutput().floatValue();
        float selectValue = selectAnim.getOutput().floatValue();

        InterfaceModule ifm = Ethane.getInstance().getModuleRepository()
                .getModule(InterfaceModule.class);
        int primaryColor   = ifm.primaryColorProperty.getValue().getRGB();
        int secondaryColor = ifm.secondaryColorProperty.getValue().getRGB();

        // Row background
        if (hoverValue > 0.01F) {
            float alpha = hoverValue;
            int rowBg = selected ? 0xFF222232 : 0xFF1A1A25;
            
            ctx.drawRectangle(Rectangle.builder()
                    .xywh(sideX + 4, y, sideW - 8, HEIGHT)
                    .radius(RADIUS)
                    .color(ColorUtil.applyOpacity(rowBg, alpha)));
        }

        // Left accent bar (animated width)
        if (selectValue > 0.0F) {
            float barH  = HEIGHT - 10f;
            float barW  = 2.5f;
            int barColor = ColorUtil.getWaveColor(primaryColor, secondaryColor, y);
            int barAlpha = (int)(255 * selectValue);
            barColor     = (barColor & 0x00FFFFFF) | (barAlpha << 24);
            ctx.drawRectangle(Rectangle.builder()
                    .xywh(sideX + 4, y + 5, barW, barH)
                    .radius(1.5f)
                    .color(barColor));
        }

        // Dot
        float dotSize  = 5f;
        float dotX     = sideX + 12f;
        float dotY     = y + HEIGHT / 2f - dotSize / 2f;
        int   dotColor;
        if (selected) {
            dotColor = ColorUtil.getWaveColor(primaryColor, secondaryColor, y);
        } else if (hovered) {
            dotColor = ColorUtil.applyOpacity(
                    ColorUtil.getWaveColor(primaryColor, secondaryColor, y), 0.5f);
        } else {
            dotColor = 0xFF3A3A4E;
        }
        ctx.drawRectangle(Rectangle.builder()
                .xywh(dotX, dotY, dotSize, dotSize)
                .radius(dotSize / 2f)
                .color(dotColor));

        // Label
        int textColor = selected
                ? CompactClickGUI.TEXT_PRI
                : hovered
                ? ColorUtil.interpolate(CompactClickGUI.TEXT_MUT, CompactClickGUI.TEXT_SEC,
                hoverValue)
                : CompactClickGUI.TEXT_MUT;

        ctx.drawFont(Msdf.builder()
                .font(font.getFont())
                .text(name)
                .xy(sideX + 22f, y + HEIGHT / 2f - font.getFont().lineHeight(font.getSize()) / 2f)
                .size(font.getSize())
                .color(textColor));
    }

    public float getHeight() {
        return HEIGHT;
    }

    @Generated
    public ModuleCategory getCategory() {
        return category;
    }
}
// ─────────────────────────────────────────────────────────────────────────────
// FILE 1: CompactEnumPropertyComponent.java
// ─────────────────────────────────────────────────────────────────────────────
package dev.ethane.click.compact.components.properties;

import dev.aether.builders.Msdf;
import dev.aether.builders.Rectangle;
import dev.aether.font.MgfxFont;
import dev.aether.font.MgfxFontRepository;
import dev.aether.shader.MgfxContext;
import dev.ethane.Ethane;
import dev.ethane.click.framework.Component;
import dev.ethane.click.framework.Palette;
import dev.ethane.click.framework.PropertyComponent;
import dev.ethane.feature.module.defined.render.ClickGUIModule;
import dev.ethane.feature.module.property.impl.EnumProperty;
import dev.ethane.utils.misc.SoundUtil;
import dev.ethane.utils.render.ColorUtil;
import dev.ethane.utils.render.animation.Animation;
import dev.ethane.utils.render.animation.Easing;
import net.minecraft.class_11909;

/**
 * Compact enum cycling row — animated scroll of the current value name.
 * Left-click = next, Right-click = previous.
 */
public class CompactEnumPropertyComponent extends PropertyComponent<EnumProperty<?>> {

    private final Animation scrollAnim = new Animation(Easing.DECELERATE, 250L);
    private int click;
    private final String   name;
    private final String   nameLower;
    private final String[] enumNames;
    private final float[]  enumWidths;
    private final MgfxFont font;

    public CompactEnumPropertyComponent(Component parent, EnumProperty<?> value) {
        super(value);
        this.parent    = parent;
        this.name      = value.getName();
        this.nameLower = value.getName().toLowerCase();
        this.font      = MgfxFontRepository.fetch("product_sans_bold", 6.5F);

        Object[] vals   = value.enumValues();
        enumNames  = new String[vals.length];
        enumWidths = new float[vals.length];
        for (int i = 0; i < vals.length; i++) {
            enumNames[i]  = vals[i].toString();
            enumWidths[i] = font.getFont().width(enumNames[i], font.getSize());
        }
    }

    @Override
    public void render(MgfxContext ctx, int mouseX, int mouseY) {
        ClickGUIModule guiMod = Ethane.getInstance().getModuleRepository().getModule(ClickGUIModule.class);

        scrollAnim.process(11 * getValue().getCurrentEnumIndex());

        ctx.drawRectangle(Rectangle.builder()
                .xywh(x, y, width, height).radius(3.5f)
                .color(Palette.PROPERTY_BACKGROUND_COLOR));

        // Label
        ctx.drawFont(Msdf.builder()
                .font(font.getFont())
                .text(guiMod.lowerCaseProperty.getValue() ? nameLower : name)
                .xy(x + 3f, y + height / 2f - font.getFont().lineHeight(font.getSize()) / 2f)
                .size(font.getSize()).color(-1));

        // Scrolling enum values (scissored)
        ctx.startScissor(x + width / 2f, y, width / 2f, height);
        for (int i = 0; i < enumNames.length; i++) {
            ctx.drawFont(Msdf.builder()
                    .font(font.getFont()).text(enumNames[i])
                    .xy(x + width - enumWidths[i] - 3f,
                            (float)(y + height / 2f - font.getFont().lineHeight(font.getSize()) / 2f
                                    + i * 11 - scrollAnim.getValue()))
                    .size(font.getSize())
                    .color(Palette.PROPERTY_KNOB_DISABLED_COLOR));
        }
        ctx.endScissor();

        // ◄ ► hint
        String arrows = "◄►";
        float  aw     = font.getFont().width(arrows, font.getSize());
        ctx.drawFont(Msdf.builder()
                .font(font.getFont()).text(arrows)
                .xy(x + width - aw - 3f, y + height - font.getFont().lineHeight(font.getSize()) - 1f)
                .size(font.getSize()).color(0xFF444456));
    }

    @Override
    public void mouseClicked(class_11909 event) {
        if (isHovered(event.comp_4798(), event.comp_4799())
                && (event.method_74245() == 0 || event.method_74245() == 1)) {
            if (event.method_74245() == 0) getValue().increment();
            else                           getValue().decrement();
            SoundUtil.play(click++ % 2 == 0 ? "enable" : "disable");
        }
    }

    @Override
    public float getTotalHeight() { return 12f; }
}


// ─────────────────────────────────────────────────────────────────────────────
// FILE 2: CompactModePropertyComponent.java
// ─────────────────────────────────────────────────────────────────────────────
// (Identical structure to CompactEnumPropertyComponent but uses ModeProperty)
// Save this in a separate file in production:
// dev/ethane/click/compact/components/properties/CompactModePropertyComponent.java
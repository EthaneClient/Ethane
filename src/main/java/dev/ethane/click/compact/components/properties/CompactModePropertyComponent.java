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
import dev.ethane.feature.module.property.impl.mode.ModeProperty;
import dev.ethane.utils.misc.SoundUtil;
import dev.ethane.utils.misc.StringUtil;
import dev.ethane.utils.render.animation.Animation;
import dev.ethane.utils.render.animation.Easing;
import net.minecraft.class_11909;

/**
 * Compact mode cycling row — mirrors CompactEnumPropertyComponent but uses ModeProperty.
 */
public class CompactModePropertyComponent extends PropertyComponent<ModeProperty<?>> {

    private final Animation scrollAnim = new Animation(Easing.DECELERATE, 250L);
    private int click;
    private final String   name;
    private final String   nameLower;
    private final String[] modeNames;
    private final float[]  modeWidths;
    private final MgfxFont font;

    public CompactModePropertyComponent(Component parent, ModeProperty<?> value) {
        super(value);
        this.parent    = parent;
        this.name      = value.getName();
        this.nameLower = value.getName().toLowerCase();
        this.font      = MgfxFontRepository.fetch("product_sans_bold", 6.5F);

        Enum<?>[] vals = value.getValues();
        modeNames  = new String[vals.length];
        modeWidths = new float[vals.length];
        for (int i = 0; i < vals.length; i++) {
            modeNames[i]  = StringUtil.normalizeEnumName(vals[i].toString());
            modeWidths[i] = font.getFont().width(modeNames[i], font.getSize());
        }
    }

    @Override
    public void render(MgfxContext ctx, int mouseX, int mouseY) {
        ClickGUIModule guiMod = Ethane.getInstance().getModuleRepository().getModule(ClickGUIModule.class);

        scrollAnim.process(11 * getValue().getValue().ordinal());

        ctx.drawRectangle(Rectangle.builder()
                .xywh(x, y, width, height).radius(3.5f)
                .color(Palette.PROPERTY_BACKGROUND_COLOR));

        ctx.drawFont(Msdf.builder()
                .font(font.getFont())
                .text(guiMod.lowerCaseProperty.getValue() ? nameLower : name)
                .xy(x + 3f, y + height / 2f - font.getFont().lineHeight(font.getSize()) / 2f)
                .size(font.getSize()).color(-1));

        ctx.startScissor(x + width / 2f, y, width / 2f, height);
        for (int i = 0; i < modeNames.length; i++) {
            ctx.drawFont(Msdf.builder()
                    .font(font.getFont()).text(modeNames[i])
                    .xy(x + width - modeWidths[i] - 3f,
                            (float)(y + height / 2f - font.getFont().lineHeight(font.getSize()) / 2f
                                    + i * 11 - scrollAnim.getValue()))
                    .size(font.getSize())
                    .color(Palette.PROPERTY_KNOB_DISABLED_COLOR));
        }
        ctx.endScissor();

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
            getValue().cycle(event.method_74245() == 0);
            SoundUtil.play(click++ % 2 == 0 ? "enable" : "disable");
        }
    }

    @Override
    public float getTotalHeight() { return 12f; }
}
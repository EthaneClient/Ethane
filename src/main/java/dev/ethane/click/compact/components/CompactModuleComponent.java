// File: CompactModuleComponent.java

package dev.ethane.click.compact.components;

import dev.aether.builders.Msdf;
import dev.aether.builders.Rectangle;
import dev.aether.builders.paint.MgfxPaint;
import dev.aether.font.MgfxFont;
import dev.aether.font.MgfxFontRepository;
import dev.aether.shader.MgfxContext;
import dev.ethane.Ethane;
import dev.ethane.click.compact.CompactClickGUI;
import dev.ethane.click.compact.components.properties.*;
import dev.ethane.click.framework.Component;
import dev.ethane.click.framework.PropertyComponent;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.defined.render.ClickGUIModule;
import dev.ethane.feature.module.defined.render.InterfaceModule;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.*;
import dev.ethane.feature.module.property.impl.mode.ModeProperty;
import dev.ethane.utils.misc.SoundUtil;
import dev.ethane.utils.render.ColorUtil;
import dev.ethane.utils.render.animation.Animation;
import dev.ethane.utils.render.animation.Easing;
import lombok.Getter;
import net.minecraft.class_11909;

import java.util.ArrayList;
import java.util.List;

public class CompactModuleComponent extends Component {

    // Fixed row height — matches CompactClickGUI's expectation in setBounds()
    public static final float MOD_H = 22f;

    private final Module module;
    private final String name;
    private final String nameLower;
    private final MgfxFont font;
    private final MgfxFont fontSm;

    private final Animation toggleAnim = new Animation(Easing.SMOOTH, 400L);
    private final Animation expandAnim = new Animation(Easing.OUT_QUART, 350L);

    private final List<PropertyComponent<?>> propertyComponents = new ArrayList<>();

    public CompactModuleComponent(Module module) {
        this.module   = module;
        this.font     = MgfxFontRepository.fetch("product_sans_bold", 7.5F);
        this.fontSm   = MgfxFontRepository.fetch("product_sans_bold", 6.5F);
        this.name      = module.getName();
        this.nameLower = module.getName().toLowerCase();

        for (Property<?> p : module.getPropertyList()) {
            if      (p instanceof BooleanProperty bp)  propertyComponents.add(new CompactBooleanPropertyComponent(this, bp));
            else if (p instanceof NumberProperty  np)  propertyComponents.add(new CompactNumberPropertyComponent(this, np));
            else if (p instanceof EnumProperty<?> ep)  propertyComponents.add(new CompactEnumPropertyComponent(this, ep));
            else if (p instanceof ModeProperty<?> mp)  propertyComponents.add(new CompactModePropertyComponent(this, mp));
            else if (p instanceof ColorProperty   cp)  propertyComponents.add(new CompactColorPropertyComponent(this, cp));
        }
    }

    @Override
    public void render(MgfxContext ctx, int mouseX, int mouseY) {
        InterfaceModule ifm = Ethane.getInstance().getModuleRepository().getModule(InterfaceModule.class);
        ClickGUIModule  gui = Ethane.getInstance().getModuleRepository().getModule(ClickGUIModule.class);

        int primaryColor   = ifm.primaryColorProperty.getValue().getRGB();
        int secondaryColor = ifm.secondaryColorProperty.getValue().getRGB();

        boolean hovered = isHovered(mouseX, mouseY);
        toggleAnim.process(module.isEnabled() ? 1.0 : 0.0);
        expandAnim.process(expanded ? 1.0 : 0.0);

        boolean hasSettings = !propertyComponents.isEmpty();
        float   rowRB       = (expanded && expandAnim.getValue() > 0.01) ? 0f : 5f;

        // ── Background ────────────────────────────────────────────────────────
        int bgColor = module.isEnabled()
                ? hovered ? 0xFF2A2A3A : CompactClickGUI.BG_MOD_ON
                :  hovered ? CompactClickGUI.BG_MOD_HOV : CompactClickGUI.BG_MOD;
        
        // Add subtle border
        ctx.drawRectangle(Rectangle.builder()
                .xywh(x - 0.5f, y - 0.5f, width + 1f, height + 1f)
                .radius(5.5f, 5.5f, rowRB + 0.5f, rowRB + 0.5f)
                .color(CompactClickGUI.BORDER_COL));

        ctx.drawRectangle(Rectangle.builder()
                .xywh(x, y, width, height)
                .radius(5f, 5f, rowRB, rowRB)
                .color(bgColor));

        // ── Enabled gradient overlay ──────────────────────────────────────────
        if (toggleAnim.getValue() > 0) {
            int alpha      = (int)(50 * toggleAnim.getValue());
            int startColor = (ColorUtil.getWaveColor(primaryColor, secondaryColor, x)         & 0x00FFFFFF) | (alpha << 24);
            int endColor   = (ColorUtil.getWaveColor(primaryColor, secondaryColor, x + width) & 0x00FFFFFF) | (alpha << 24);
            ctx.drawRectangle(Rectangle.builder()
                    .xywh(x, y, width, height)
                    .radius(5f, 5f, rowRB, rowRB)
                    .paint(MgfxPaint.builder().horizontalGradient(startColor, endColor)));
        }

        // ── Left accent bar ───────────────────────────────────────────────────
        if (toggleAnim.getValue() > 0.01) {
            float barAlpha = (float)toggleAnim.getValue();
            int barColor = ColorUtil.getWaveColor(primaryColor, secondaryColor, y);
            
            // Glow behind the bar
            ctx.drawRectangle(Rectangle.builder()
                    .xywh(x + 1f, y + 4f, 2.5f, height - 8f)
                    .radius(1.5f)
                    .color(ColorUtil.applyOpacity(barColor, barAlpha * 0.4f)));

            ctx.drawRectangle(Rectangle.builder()
                    .xywh(x + 1f, y + 4f, 2.5f, height - 8f)
                    .radius(1.5f)
                    .color(ColorUtil.applyOpacity(barColor, barAlpha)));
        }

        // ── Module name ───────────────────────────────────────────────────────
        boolean lower    = gui.lowerCaseProperty.getValue();
        String  drawName = lower ? nameLower : name;
        int     nameColor = module.isEnabled()
                ? ColorUtil.interpolate(0xFF8F8FAF, 0xFFEBEBF2, toggleAnim.getValue())
                : hovered ? 0xFFBBBBBB : 0xFF969696;
        ctx.drawFont(Msdf.builder()
                .font(font.getFont())
                .text(drawName)
                .xy(x + 8f, y + height / 2f - font.getFont().lineHeight(font.getSize()) / 2f)
                .size(font.getSize())
                .color(nameColor));

        // ── Expand arrow ──────────────────────────────────────────────────────
        if (hasSettings) {
            String arrow = expanded ? "▾" : "▸";
            float  aw    = fontSm.getFont().width(arrow, fontSm.getSize());
            ctx.drawFont(Msdf.builder()
                    .font(fontSm.getFont())
                    .text(arrow)
                    .xy(x + width - aw - 4f, y + height / 2f - fontSm.getFont().lineHeight(fontSm.getSize()) / 2f)
                    .size(fontSm.getSize())
                    .color(expanded
                            ? ColorUtil.applyOpacity(primaryColor, (float) expandAnim.getValue())
                            : 0xFF5A5A6C));
        }

        // ── Settings panel ────────────────────────────────────────────────────
        double ep = expandAnim.getValue();
        if (ep > 0.01 && !propertyComponents.isEmpty()) {
            float expandProgress = (float) ep;
            float settingsY      = y + height + 1f;
            float settingsH      = getSettingsTotalHeight();

            // Panel background — draw only the animated-height portion
            int panelAlpha = (int)(245 * expandProgress);
            ctx.drawRectangle(Rectangle.builder()
                    .xywh(x, settingsY - 0.5f, width, settingsH * expandProgress + 0.5f)
                    .radius(0f, 0f, 5f, 5f)
                    .color((panelAlpha << 24) | 0x00161622));

            // Scissor to the animated height so properties clip cleanly as they open
            ctx.startScissor(x, settingsY, width, settingsH * expandProgress);

            float elemY = settingsY + 2f;
            for (PropertyComponent<?> pc : propertyComponents) {
                if (!pc.getValue().isHidden()) {
                    pc.parent = this;
                    float ph  = pc.getTotalHeight();
                    pc.setBounds(x + 2f, elemY, width - 4f, ph);
                    pc.render(ctx, mouseX, mouseY);
                    elemY += ph + 1f;
                }
            }

            ctx.endScissor();
        }
    }

    private float getSettingsTotalHeight() {
        float total = 4f;
        for (PropertyComponent<?> pc : propertyComponents) {
            if (!pc.getValue().isHidden()) total += pc.getTotalHeight() + 1f;
        }
        return total;
    }

    @Override
    public float getTotalHeight() {
        if (expandAnim.getValue() <= 0) return height;
        return height + 1f + getSettingsTotalHeight() * (float) expandAnim.getValue();
    }

    public boolean isHovered(int mouseX, int mouseY) {
        return mouseX > x && mouseX < x + width && mouseY > y && mouseY < y + height;
    }

    @Override
    public void mouseClicked(class_11909 event) {
        if (isHovered((int) event.comp_4798(), (int) event.comp_4799())) {
            switch (event.method_74245()) {
                case 0 -> {
                    module.toggle();
                    SoundUtil.play(module.isEnabled() ? "enable" : "disable");
                }
                case 1 -> {
                    if (!propertyComponents.isEmpty()) {
                        expanded = !expanded;
                        SoundUtil.play(expanded ? "disable" : "enable");
                    }
                }
            }
        } else if (expanded) {
            for (PropertyComponent<?> pc : propertyComponents) {
                if (!pc.getValue().isHidden()) pc.mouseClicked(event);
            }
        }
    }

    @Override
    public void mouseReleased(class_11909 event) {
        if (expanded) {
            for (PropertyComponent<?> pc : propertyComponents) pc.mouseReleased(event);
        }
    }

    public Module getModule() { return module; }
}
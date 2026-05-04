package dev.dv4dclient.client.module.impl.visual;

import dev.dv4dclient.client.Client;
import dev.dv4dclient.client.module.Module;
import dev.dv4dclient.client.module.ModuleCategory;
import dev.dv4dclient.client.module.property.impl.ColorProperty;
import dev.dv4dclient.client.module.property.impl.NumberProperty;
import dev.dv4dclient.event.impl.render.RenderScreenEvent;
import dev.dv4dclient.event.subscriber.Subscribe;
import dev.dv4dclient.utility.misc.ColorUtil;
import dev.dv4dclient.utility.render.nanoVG.NanoVGRenderer;
import dev.dv4dclient.utility.render.nanoVG.text.FontRepository;
import dev.dv4dclient.utility.render.nanoVG.text.NanoVGTextRenderer;
import net.minecraft.util.Formatting;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import org.lwjgl.nanovg.NanoVG;

public class OverlayModule extends Module {
    private static final NanoVGTextRenderer FONT = FontRepository.getFont("tahoma");

    private final NumberProperty scale = new NumberProperty("Scale", 1f, 0.1f, 10f, 0.1f);

    private final ColorProperty firstColor = new ColorProperty("First color", new Color(255, 255, 255, 255).getRGB()),
            secondColor = new ColorProperty("Secondary color", new Color(0, 0, 0, 255).getRGB());

    public OverlayModule() {
        super("Overlay", ModuleCategory.VISUAL);

        this.setEnabled(true);
        this.addProperties(scale, firstColor, secondColor);
    }

    @Subscribe
    public void onRenderScreen(final RenderScreenEvent event) {
        float scaleValue = scale.getValue().floatValue();
        float screenWidth = mc.getWindow().getScaledWidth();

        NanoVG.nvgSave(NanoVGRenderer.VG);
        NanoVG.nvgScale(NanoVGRenderer.VG, scaleValue, scaleValue);

        final int watermarkColor = ColorUtil.fadeBetween(firstColor.getValue(), secondColor.getValue(),
                (System.currentTimeMillis() + (-1 * 550L)) % 4500 / (4500 / 2.0F));

        NanoVGRenderer.rect(5, 5, FONT.getStringWidth("D4vd (Development)", 7.5f) + 5f, 12.5f, new Color(0, 0, 0, 120).getRGB());
        NanoVGRenderer.rect(5, 5, FONT.getStringWidth("D4vd (Development)", 7.5f) + 5f, 1, watermarkColor);
        FONT.drawStringWithShadow("D4vd " + Formatting.GRAY + "(Development)", 7.5f, 8f + 12.5f / 2f, 7.5f, -1);

        NanoVG.nvgRestore(NanoVGRenderer.VG);

        NanoVG.nvgSave(NanoVGRenderer.VG);
        NanoVG.nvgTranslate(NanoVGRenderer.VG, screenWidth, 0);
        NanoVG.nvgScale(NanoVGRenderer.VG, scaleValue, scaleValue);
        NanoVG.nvgTranslate(NanoVGRenderer.VG, -screenWidth, 0);

        List<Module> sortedModules = Client.getInstance().getModuleRepository().getModules().stream()
                .sorted((m1, m2) -> {
                    String name1 = m1.getName() + (m1.getSuffix() != null ? " " + Formatting.GRAY + m1.getSuffix() : "");
                    String name2 = m2.getName() + (m2.getSuffix() != null ? " " + Formatting.GRAY + m2.getSuffix() : "");
                    return Float.compare(FONT.getStringWidth(name2, 8f), FONT.getStringWidth(name1, 8f));
                })
                .toList();

        int index = 0;
        float y = 9.5f;
        for (final Module module : sortedModules) {
            final int color = ColorUtil.fadeBetween(firstColor.getValue(), secondColor.getValue(),
                    (System.currentTimeMillis() + (-index * 550L)) % 4500 / (4500 / 2.0F));

            String name = module.getName();
            final String suffix = module.getSuffix();
            if (suffix != null) {
                name = name + " " + Formatting.GRAY + suffix;
            }

            if (!module.isEnabled()) {
                module.getTranslate().animate(mc.getWindow().getScaledWidth() + 1f, y - 9.5f, 0.25);
            } else {
                module.getTranslate().animate(mc.getWindow().getScaledWidth() - FONT.getStringWidth(name, 8f) - 2.5f,
                        y - 9.5f, 0.25);
            }

            if (module.isEnabled() || module.getTranslate().getX() < mc.getWindow().getScaledWidth()) {
                NanoVGRenderer.rect((float) module.getTranslate().getX() - 1.5f, (float) module.getTranslate().getY(),
                        FONT.getStringWidth(name, 8f) + 4f, 9.5f, new Color(0, 0, 0, 120).getRGB());
                NanoVGRenderer.rect((float) module.getTranslate().getX() + FONT.getStringWidth(name, 8f) + 1.5f,
                        (float) module.getTranslate().getY(), 1f, 9.5f, color);
                FONT.drawStringWithShadow(name, (float) module.getTranslate().getX(),
                        (float) module.getTranslate().getY() + 7f, 8f, color);

                y += 9.5f;
                index++;
            }
        }

        NanoVG.nvgRestore(NanoVGRenderer.VG);
    }
}

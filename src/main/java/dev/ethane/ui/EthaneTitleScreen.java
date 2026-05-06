package dev.ethane.ui;

import dev.ethane.Ethane;
import dev.ethane.feature.module.defined.render.ClickGUIModule;
import dev.ethane.utils.misc.ChangelogUtil;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;

import java.awt.Color;
import java.util.List;

/**
 * Overlay screen that wraps the vanilla TitleScreen instance.
 * We keep vanilla functionality (singleplayer/multiplayer/options/etc.) by delegating input + rendering,
 * but draw Ethane branding/background + a small changelog panel on top.
 */
public final class EthaneTitleScreen extends class_437 {
    private final class_437 delegate;

    // simple "custom buttons" rendered by Ethane (no vanilla widget dependency)
    private static final int BTN_W = 110;
    private static final int BTN_H = 18;
    private static final int BTN_PAD = 6;

    private long lastChangelogLoad = 0L;
    private List<String> changelogLines = List.of();

    public EthaneTitleScreen(class_437 delegate) {
        super(class_2561.method_43473());
        this.delegate = delegate;
    }

    @Override
    protected void method_25426() {
        try {
            super.method_25426();
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void method_25394(class_332 graphics, int mouseX, int mouseY, float delta) {
        // Render vanilla first so its buttons still show & work.
        // Then render our overlay: background wash, logo text, and changelog panel.
        this.delegate.method_25394(graphics, mouseX, mouseY, delta);

        renderFragWash(graphics);
        renderEthaneLogo(graphics);
        renderChangelog(graphics);
        renderCustomButtons(graphics, mouseX, mouseY);
    }

    @Override
    public boolean method_25402(net.minecraft.class_11909 event, boolean bl) {
        // Our custom "buttons" (top-left stack)
        double mx = event.comp_4798();
        double my = event.comp_4799();
        int x = 10;
        int y = 10;

        if (hit(mx, my, x, y, BTN_W, BTN_H)) {
            openClickGui();
            return true;
        }
        y += BTN_H + BTN_PAD;
        if (hit(mx, my, x, y, BTN_W, BTN_H)) {
            // force reload on next render
            lastChangelogLoad = 0L;
            return true;
        }

        // Delegate clicks to vanilla for normal title functionality.
        return this.delegate.method_25402(event, bl);
    }

    @Override
    public boolean method_25406(net.minecraft.class_11909 event) {
        return this.delegate.method_25406(event);
    }

    @Override
    public boolean method_25421() {
        // Don't pause the game (same as vanilla title screen)
        return false;
    }

    private void openClickGui() {
        try {
            ClickGUIModule clickGUIModule = Ethane.getInstance().getModuleRepository().getModule(ClickGUIModule.class);
            if (clickGUIModule != null) {
                clickGUIModule.setEnabled(true);
            }
        } catch (Throwable ignored) {
        }
    }

    private void renderFragWash(class_332 g) {
        // Semi-transparent "frag" style wash: layered gradients + scanlines.
        int w = this.field_22789;
        int h = this.field_22790;

        // Base dark wash
        g.method_25294(0, 0, w, h, 0xA0000000);

        // Blue corner glow
        int glow1 = new Color(20, 90, 255, 70).getRGB();
        int glow2 = new Color(0, 0, 0, 0).getRGB();
        // left-top
        g.method_25294(0, 0, w / 2, h / 2, glow1);
        // right-bottom
        g.method_25294(w / 2, h / 2, w, h, glow2);

        // Scanlines
        int line = new Color(255, 255, 255, 10).getRGB();
        for (int y = 0; y < h; y += 3) {
            g.method_25294(0, y, w, y + 1, line);
        }
    }

    private void renderEthaneLogo(class_332 g) {
        String logo = "Ethane";
        int w = this.field_22789;

        int blue = new Color(40, 140, 255).getRGB();
        int shadow = new Color(0, 0, 0, 140).getRGB();

        int x = w / 2 - this.field_22787.field_1772.method_1727(logo) / 2;
        int y = 18;

        // fake outline/shadow
        g.method_25303(this.field_22787.field_1772, logo, x + 2, y + 2, shadow);
        g.method_25303(this.field_22787.field_1772, logo, x, y, blue);
    }

    private void renderChangelog(class_332 g) {
        long now = System.currentTimeMillis();
        if (now - lastChangelogLoad > 1000L) {
            lastChangelogLoad = now;
            changelogLines = ChangelogUtil.loadChangelogLines(class_310.method_1551(), 8);
        }

        int w = this.field_22789;
        int h = this.field_22790;

        int boxW = 310;
        int boxH = 12 + (changelogLines.size() * 10) + 12;
        int x = w - boxW - 10;
        int y = 10;

        int bg = new Color(8, 10, 18, 180).getRGB();
        int border = new Color(60, 160, 255, 160).getRGB();
        int title = new Color(180, 220, 255).getRGB();
        int text = new Color(220, 230, 245).getRGB();

        g.method_25294(x, y, x + boxW, y + boxH, bg);
        // border
        g.method_25294(x, y, x + boxW, y + 1, border);
        g.method_25294(x, y + boxH - 1, x + boxW, y + boxH, border);
        g.method_25294(x, y, x + 1, y + boxH, border);
        g.method_25294(x + boxW - 1, y, x + boxW, y + boxH, border);

        g.method_25303(this.field_22787.field_1772, "Changelog", x + 10, y + 8, title);

        int yy = y + 22;
        for (String line : changelogLines) {
            g.method_25303(this.field_22787.field_1772, line, x + 10, yy, text);
            yy += 10;
        }

        g.method_25303(this.field_22787.field_1772, "Edit: assets/dv4d-client/changelog.txt", x + 10, y + boxH - 12, new Color(160, 170, 190).getRGB());
    }

    private void renderCustomButtons(class_332 g, int mouseX, int mouseY) {
        int x = 10;
        int y = 10;
        drawButton(g, x, y, BTN_W, BTN_H, "Click GUI", mouseX, mouseY);
        y += BTN_H + BTN_PAD;
        drawButton(g, x, y, BTN_W, BTN_H, "Reload log", mouseX, mouseY);
    }

    private void drawButton(class_332 g, int x, int y, int w, int h, String text, int mx, int my) {
        boolean hover = hit(mx, my, x, y, w, h);
        int bg = (hover ? new Color(25, 85, 170, 200) : new Color(10, 20, 35, 190)).getRGB();
        int border = new Color(70, 170, 255, hover ? 220 : 150).getRGB();
        int fg = new Color(230, 240, 255).getRGB();

        g.method_25294(x, y, x + w, y + h, bg);
        g.method_25294(x, y, x + w, y + 1, border);
        g.method_25294(x, y + h - 1, x + w, y + h, border);
        g.method_25294(x, y, x + 1, y + h, border);
        g.method_25294(x + w - 1, y, x + w, y + h, border);

        // Center the button label using the string-width method.
        int tx = x + (w / 2) - (this.field_22787.field_1772.method_1727(text) / 2);
        int ty = y + (h / 2) - 4;
        g.method_25303(this.field_22787.field_1772, text, tx, ty, fg);
    }

    private static boolean hit(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}


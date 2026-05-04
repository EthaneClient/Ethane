package dev.dv4dclient.utility.misc;

import lombok.experimental.UtilityClass;

@UtilityClass
public final class ColorUtil {
    public int rgbaToHex(final int red, final int green, final int blue, final int alpha) {
        return (alpha << 24) | (red << 16) | (green << 8) | blue;
    }

    public int[] hexToRGBA(final int hex) {
        final int red = (hex >> 16) & 0xFF;
        final int green = (hex >> 8) & 0xFF;
        final int blue = hex & 0xFF;
        final int alpha = (hex >> 24) & 0xFF;

        return new int[]{red, green, blue, alpha};
    }

    public int[] hexToRGB(final int hex) {
        final int red = (hex >> 16) & 0xFF;
        final int green = (hex >> 8) & 0xFF;
        final int blue = hex & 0xFF;

        return new int[]{red, green, blue};
    }

    public int applyOpacity(final int color, float opacityFactor) {
        opacityFactor = Math.min(1, Math.max(0, opacityFactor));
        final int[] colorRGBA = hexToRGBA(color);
        return rgbaToHex(colorRGBA[0], colorRGBA[1], colorRGBA[2], (int) (opacityFactor * 255.F));
    }

    public int applyOpacity(final int color, int opacity) {
        opacity = Math.min(255, Math.max(0, opacity));
        final int[] colorRGBA = hexToRGBA(color);
        return rgbaToHex(colorRGBA[0], colorRGBA[1], colorRGBA[2], opacity);
    }

    public int fadeBetween(int startColor, int endColor, float progress) {
        if (progress > 1)
            progress = 1 - progress % 1;

        return fadeTo(startColor, endColor, progress);
    }

    public int fadeBetween(int startColor, int endColor) {
        return fadeBetween(startColor, endColor, (System.currentTimeMillis() % 2000) / 1000.0F);
    }

    public int fadeTo(int startColor, int endColor, float progress) {
        float invert = 1.0F - progress;
        int r = (int) ((startColor >> 16 & 0xFF) * invert +
                (endColor >> 16 & 0xFF) * progress);
        int g = (int) ((startColor >> 8 & 0xFF) * invert +
                (endColor >> 8 & 0xFF) * progress);
        int b = (int) ((startColor & 0xFF) * invert +
                (endColor & 0xFF) * progress);
        int a = (int) ((startColor >> 24 & 0xFF) * invert +
                (endColor >> 24 & 0xFF) * progress);
        return ((a & 0xFF) << 24) |
                ((r & 0xFF) << 16) |
                ((g & 0xFF) << 8) |
                (b & 0xFF);
    }

    public int getShadowColor(final int color) {
        return (color & 0xFCFCFC) >> 2 | color & 0xFF000000;
    }
}

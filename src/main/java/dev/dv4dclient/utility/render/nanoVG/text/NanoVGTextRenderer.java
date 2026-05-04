package dev.dv4dclient.utility.render.nanoVG.text;

import dev.dv4dclient.utility.misc.ColorUtil;
import dev.dv4dclient.utility.misc.IOUtil;
import dev.dv4dclient.utility.render.nanoVG.NanoVGRenderer;

import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;

import static dev.dv4dclient.utility.render.nanoVG.NanoVGRenderer.VG;
import static org.lwjgl.nanovg.NanoVG.*;

public class NanoVGTextRenderer {
    private static final int DEFAULT_ALIGNMENT = NVG_ALIGN_CENTER | NVG_ALIGN_LEFT;
    public static boolean blockTextRendering;

    private final String name;
    private final ByteBuffer fontData;

    public NanoVGTextRenderer(final String name, final InputStream inputStream) {
        this.name = name;
        this.fontData = IOUtil.ioResourceToByteBuffer(inputStream, 512 * 1024);
        if (this.fontData != null) {
            nvgCreateFontMem(VG, this.name, this.fontData, false);
        }
    }

    public float getStringWidth(final String text, final float size) {
        nvgFontFace(VG, name);
        nvgFontSize(VG, size);

        StringBuilder currentSegment = new StringBuilder();
        float width = 0.0F;
        final int length = text.length();

        for (int i = 0; i < length; i++) {
            final char character = text.charAt(i);
            if (character == COLOR_INVOKER && i < length - 1) {
                i++;
            } else {
                currentSegment.append(character);
            }

            if ((character == COLOR_INVOKER && i < length - 1) || i == length - 1) {
                if (!currentSegment.isEmpty()) {
                    width += nvgTextBounds(VG, 0, 0, currentSegment.toString(), (FloatBuffer) null);
                    currentSegment.setLength(0);
                }
            }
        }

        return width;
    }

    public float drawStringWithShadow(final String text, final float x, final float y, final float size, final int color) {
        drawString(text, x + 0.5F, y + 0.5F, size, color, true, DEFAULT_ALIGNMENT);
        return drawString(text, x, y, size, color, false, DEFAULT_ALIGNMENT);
    }

    public float drawString(final String text, final float x, final float y, final float size, final int color) {
        return drawString(text, x, y, size, color, false, DEFAULT_ALIGNMENT);
    }

    private int getColorCodeCharacter(char lowerCase) {
        return lowerCase < 128 ? CHAR_TO_INDEX[lowerCase] : -1;
    }

    public float drawString(final String text, float x, final float y, final float size, final int color, final boolean shadow, final int alignment) {
        if (blockTextRendering) {
            return x;
        }

        nvgBeginPath(VG);
        nvgFontFace(VG, this.name);
        nvgFontSize(VG, size);
        nvgTextAlign(VG, alignment);

        boolean underline = false;
        boolean strikethrough = false;

        NanoVGRenderer.applyColor(shadow ? ColorUtil.getShadowColor(color) : color, NanoVGRenderer.NVG_COLOR_1);
        nvgFillColor(VG, NanoVGRenderer.NVG_COLOR_1);

        StringBuilder currentSegment = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            final char character = text.charAt(i);
            if (character == COLOR_INVOKER && text.length() > i + 1) {
                if (!currentSegment.isEmpty()) {
                    drawStringSegment(currentSegment.toString(), x, y, size, underline, strikethrough);
                    x += nvgTextBounds(VG, 0, 0, currentSegment.toString(), (FloatBuffer) null);
                    currentSegment.setLength(0);
                }

                int index = getColorCodeCharacter(Character.toLowerCase(text.charAt(i + 1)));
                if (index >= 0) {
                    if (index < 16) {
                        nvgFontFace(VG, name);
                        underline = strikethrough = false;
                        int colorCode = COLOR_CODES[index];
                        if (shadow) {
                            colorCode = ColorUtil.getShadowColor(colorCode);
                        }
                        NanoVGRenderer.applyColor(ColorUtil.applyOpacity(colorCode, color >> 24 & 0xFF), NanoVGRenderer.NVG_COLOR_2);
                        nvgFillColor(VG, NanoVGRenderer.NVG_COLOR_2);
                    } else {
                        switch (index) {
                            case 17 -> { // bold
                            }
                            case 18 -> strikethrough = true;
                            case 19 -> underline = true;
                            case 20 -> { // italic
                            }
                            default -> {
                                underline = strikethrough = false;
                                nvgFillColor(VG, NanoVGRenderer.NVG_COLOR_1);
                            }
                        }
                    }
                }
                i++;
            } else {
                currentSegment.append(character);
            }
        }

        if (!currentSegment.isEmpty()) {
            drawStringSegment(currentSegment.toString(), x, y, size, underline, strikethrough);
            x += nvgTextBounds(VG, 0, 0, currentSegment.toString(), (FloatBuffer) null);
        }

        nvgClosePath(VG);
        return x;
    }

    private void drawStringSegment(String segment, float x, float y, float size, boolean underline, boolean strikethrough) {
        nvgText(VG, x, y, segment);

        final float width = nvgTextBounds(VG, 0, 0, segment, (FloatBuffer) null);

        if (strikethrough) {
            final float strikeY = y - (size * 0.25F);
            nvgBeginPath(VG);
            nvgMoveTo(VG, x, strikeY);
            nvgLineTo(VG, x + width, strikeY + 0.5F);
            nvgFill(VG);
            nvgClosePath(VG);
        }

        if (underline) {
            nvgBeginPath(VG);
            nvgMoveTo(VG, x, y);
            nvgLineTo(VG, x + width, y + 0.5F);
            nvgFill(VG);
            nvgClosePath(VG);
        }

    }

    private static final int[] COLOR_CODES = new int[32];
    private static final char COLOR_INVOKER = '\247';
    private static final byte[] CHAR_TO_INDEX = new byte[128];

    static {
        for (int i = 0; i < 32; ++i) {
            final int amplifier = (i >> 3 & 1) * 85;
            int red = (i >> 2 & 1) * 170 + amplifier;
            int green = (i >> 1 & 1) * 170 + amplifier;
            int blue = (i & 1) * 170 + amplifier;
            if (i == 6) {
                red += 85;
            }
            if (i >= 16) {
                red /= 4;
                green /= 4;
                blue /= 4;
            }
            COLOR_CODES[i] = (red & 255) << 16 | (green & 255) << 8 | blue & 255;
        }

        final String colorCodeCharacters = "0123456789abcdefklmnor";

        for (int i = 0; i < 128; i++) CHAR_TO_INDEX[i] = -1;
        for (int i = 0; i < colorCodeCharacters.length(); i++) {
            char c = colorCodeCharacters.charAt(i);
            CHAR_TO_INDEX[c] = (byte) i;
            CHAR_TO_INDEX[Character.toLowerCase(c)] = (byte) i;
        }
    }
}

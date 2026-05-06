package dev.ethane.utils.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.class_4587;

import java.awt.Color;
import org.lwjgl.opengl.GL11;

/**
 * Lightweight 3D line/box helpers used by visual modules (ESP/Trail/BedESP).
 *
 * Note: In this project/mappings, some newer Blaze3D vertex helper classes are not present,
 * so we draw using LWJGL immediate-mode to keep compilation working.
 */
public final class Render3DUtil {
    private Render3DUtil() {}

    public static void drawLine(class_4587 matrices,
                                double x1, double y1, double z1,
                                double x2, double y2, double z2,
                                Color color) {
        if (color == null) return;

        float r = color.getRed() / 255.0f;
        float g = color.getGreen() / 255.0f;
        float b = color.getBlue() / 255.0f;
        float a = color.getAlpha() / 255.0f;

        GL11.glColor4f(r, g, b, a);
        GL11.glBegin(GL11.GL_LINES);
        GL11.glVertex3d(x1, y1, z1);
        GL11.glVertex3d(x2, y2, z2);
        GL11.glEnd();
    }

    /**
     * Draws an axis-aligned box using the passed min/max coordinates.
     * Coordinates are expected to be camera-relative (callers already subtract camera position).
     */
    public static void drawBox(class_4587 matrices,
                               double minX, double minY, double minZ,
                               double maxX, double maxY, double maxZ,
                               Color color) {
        if (color == null) return;

        float r = color.getRed() / 255.0f;
        float g = color.getGreen() / 255.0f;
        float b = color.getBlue() / 255.0f;
        float a = color.getAlpha() / 255.0f;

        GL11.glColor4f(r, g, b, a);
        GL11.glBegin(GL11.GL_LINES);

        // bottom
        v(minX, minY, minZ, maxX, minY, minZ);
        v(maxX, minY, minZ, maxX, minY, maxZ);
        v(maxX, minY, maxZ, minX, minY, maxZ);
        v(minX, minY, maxZ, minX, minY, minZ);

        // top
        v(minX, maxY, minZ, maxX, maxY, minZ);
        v(maxX, maxY, minZ, maxX, maxY, maxZ);
        v(maxX, maxY, maxZ, minX, maxY, maxZ);
        v(minX, maxY, maxZ, minX, maxY, minZ);

        // vertical edges
        v(minX, minY, minZ, minX, maxY, minZ);
        v(maxX, minY, minZ, maxX, maxY, minZ);
        v(maxX, minY, maxZ, maxX, maxY, maxZ);
        v(minX, minY, maxZ, minX, maxY, maxZ);

        GL11.glEnd();
    }

    private static void v(double x1, double y1, double z1, double x2, double y2, double z2) {
        GL11.glVertex3d(x1, y1, z1);
        GL11.glVertex3d(x2, y2, z2);
    }
}


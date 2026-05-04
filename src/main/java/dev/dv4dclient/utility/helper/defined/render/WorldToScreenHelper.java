package dev.dv4dclient.utility.helper.defined.render;

import dev.dv4dclient.utility.interfaces.IMinecraft;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;

@Slf4j
public class WorldToScreenHelper implements IMinecraft {
    public static final Matrix4f matrix = new Matrix4f(),
                 projectionMatrix = new Matrix4f();

    public static Vector4f calculateEntityScreenBounds(final Entity entity) {
        if (entity == null) return null;

        Vector4f screenBounds = null;
        final Vec3d[] screenPositions = getEntityCorners(entity);

        for (Vec3d worldPos : screenPositions) {
            Vec3d screenPos = projectToScreen(worldPos);

            if (screenPos.z > 0.0 && screenPos.z < 1.0) {
                if (screenBounds == null) {
                    screenBounds = new Vector4f((float) screenPos.x, (float) screenPos.y, (float) screenPos.x, (float) screenPos.y);
                } else {
                    screenBounds.x = (float) Math.min(screenBounds.x, screenPos.x);
                    screenBounds.y = (float) Math.min(screenBounds.y, screenPos.y);
                    screenBounds.z = (float) Math.max(screenBounds.z, screenPos.x);
                    screenBounds.w = (float) Math.max(screenBounds.w, screenPos.y);
                }
            }
        }

        return screenBounds;
    }

    public static Vec3d projectToScreen(final Vec3d position) {
        final int[] viewport = new int[4];
        GL11.glGetIntegerv(GL11.GL_VIEWPORT, viewport);

        final Vector4f transformed = new Vector4f(
                (float) position.x,
                (float) position.y,
                (float) position.z,
                1.0f
        ).mul(projectionMatrix);

        final Matrix4f modelViewProjection = new Matrix4f(matrix);
        final Vector3f screenCoord = new Vector3f();

        modelViewProjection.transform(transformed);

        if (transformed.w != 0) {
            transformed.x /= transformed.w;
            transformed.y /= transformed.w;
            transformed.z /= transformed.w;
        }

        screenCoord.x = (transformed.x + 1.0f) * 0.5f * viewport[2] + viewport[0];
        screenCoord.y = (1.0f - transformed.y) * 0.5f * viewport[3] + viewport[1];
        screenCoord.z = (1.0f + transformed.z) * 0.5f;

        final double scaleFactor = MinecraftClient.getInstance().getWindow().getScaleFactor();

        return new Vec3d(
                screenCoord.x / scaleFactor,
                screenCoord.y / scaleFactor,
                screenCoord.z
        );
    }

    public static Vec3d getCameraRelativePosition(final Entity entity) {
        final float tickProgress = mc.getRenderTickCounter().getTickProgress(false);
        final Vec3d cameraPos = mc.gameRenderer.getCamera().getPos();

        return new Vec3d(
                MathHelper.lerp(tickProgress, entity.lastX, entity.getX()) - cameraPos.x,
                MathHelper.lerp(tickProgress, entity.lastY, entity.getY()) - cameraPos.y,
                MathHelper.lerp(tickProgress, entity.lastZ, entity.getZ()) - cameraPos.z
        );
    }

    public static Vec3d[] getEntityCorners(final Entity entity) {
        final Vec3d relativePos = getCameraRelativePosition(entity);
        final double x = relativePos.x;
        final double y = relativePos.y;
        final double z = relativePos.z;

        final double height = entity.getHeight();
        final double width = entity.getWidth() / 2.0;

        final Box box = new Box(
                x - width, y, z - width,
                x + width, y + height, z + width
        );

        return new Vec3d[] {
                new Vec3d(box.minX, box.minY, box.minZ),
                new Vec3d(box.minX, box.maxY, box.minZ),
                new Vec3d(box.maxX, box.minY, box.minZ),
                new Vec3d(box.maxX, box.maxY, box.minZ),
                new Vec3d(box.minX, box.minY, box.maxZ),
                new Vec3d(box.minX, box.maxY, box.maxZ),
                new Vec3d(box.maxX, box.minY, box.maxZ),
                new Vec3d(box.maxX, box.maxY, box.maxZ)
        };
    }
}